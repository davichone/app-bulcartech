[CmdletBinding()]
param(
    [switch]$SoloEstructura,
    [string]$PgBin = 'C:\Program Files\PostgreSQL\17\bin'
)

$ErrorActionPreference = 'Stop'
$projectRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$passwordFile = Join-Path $projectRoot '.credenciales-locales/postgres-password.txt'
$dumpCommand = Join-Path $PgBin 'pg_dump.exe'
$psqlCommand = Join-Path $PgBin 'psql.exe'
foreach ($required in @($passwordFile, $dumpCommand, $psqlCommand)) {
    if (-not (Test-Path -LiteralPath $required -PathType Leaf)) { throw "Falta el archivo requerido: $required" }
}

# La exportacion solo lee la base local. No conecta ni escribe en Neon.
$schemas = @('comercial','extraccion','finanzas','general','inventario','maquinaria','produccion','reportes','rrhh','seguridad','terceros')
$directory = Join-Path $projectRoot '.datos-locales/neon'
[System.IO.Directory]::CreateDirectory($directory) | Out-Null
$kind = if ($SoloEstructura) { 'estructura' } else { 'completo' }
$suffix = [DateTimeOffset]::UtcNow.ToString('yyyyMMdd-HHmmss') + '-' + [guid]::NewGuid().ToString('N').Substring(0,8)
$outputFile = Join-Path $directory "bulcartech-neon-$kind-$suffix.sql"
$schemaDump = Join-Path $directory "$suffix-export.tmp"
$seedDump = Join-Path $directory "$suffix-catalogos.tmp"
$utf8 = New-Object System.Text.UTF8Encoding($false)
$previousPassword = [Environment]::GetEnvironmentVariable('PGPASSWORD','Process')

function ConvertTo-NeonSql([string]$path) {
    # El SQL Editor no interpreta los metacomandos de psql de los dumps recientes.
    $lines = [System.IO.File]::ReadAllLines($path, [System.Text.Encoding]::UTF8)
    ($lines | Where-Object {
        $_ -notmatch '^\\(?:un)?restrict(?:\s|$)' -and
        $_ -notmatch '^SET transaction_timeout\s*='
    }) -join "`n"
}

try {
    $env:PGPASSWORD = [System.IO.File]::ReadAllText($passwordFile).Trim()
    $connection = @('--host=localhost','--port=5432','--username=postgres','--dbname=bulcartech','--no-password')
    $dumpOptions = $connection + @('--format=plain','--encoding=UTF8','--no-owner','--no-privileges',
        '--no-tablespaces','--no-publications','--no-subscriptions','--no-security-labels','--no-comments','--no-blobs',
        '--column-inserts','--exclude-table-data=seguridad.login_attempts')
    foreach ($schema in $schemas) { $dumpOptions += "--schema=$schema" }
    if ($SoloEstructura) { $dumpOptions += '--schema-only' }
    & $dumpCommand @dumpOptions "--file=$schemaDump"
    if ($LASTEXITCODE -ne 0) { throw 'pg_dump no pudo exportar la base local.' }

    $schemaNames = ($schemas | ForEach-Object { "'$_'" }) -join ','
    $header = @"
-- Bulcartech para Neon. Exportacion: $kind.
-- Ejecutar TODO este archivo en una base vacia, PostgreSQL 17 o posterior.
-- Contiene hashes de acceso; mantener este archivo privado.
-- Los usuarios de la aplicacion conservan sus claves locales. La clave de Neon es independiente.
BEGIN;
DO `$bulcartech`$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_catalog.pg_namespace WHERE nspname IN ($schemaNames)) THEN
        RAISE EXCEPTION 'Ya existen esquemas de Bulcartech. Usa una base vacia; no se reemplazaron datos.';
    END IF;
END
`$bulcartech`$;
"@
    $sql = $header + "`n" + (ConvertTo-NeonSql $schemaDump)
    if ($SoloEstructura) {
        $catalogs = @('seguridad.roles','general.unidades_medida','inventario.categorias_producto',
            'inventario.tipos_movimiento_inventario','finanzas.categorias_gasto')
        $seedOptions = $connection + @('--data-only','--column-inserts','--encoding=UTF8','--no-owner','--no-privileges')
        foreach ($table in $catalogs) { $seedOptions += "--table=$table" }
        & $dumpCommand @seedOptions "--file=$seedDump"
        if ($LASTEXITCODE -ne 0) { throw 'No se pudieron exportar los catalogos iniciales.' }
        $sql += "`n" + (ConvertTo-NeonSql $seedDump)
        $adminQuery = @'
SELECT format('INSERT INTO seguridad.usuarios (username,password_hash,role_id,activo) SELECT %L,%L,id,true FROM seguridad.roles WHERE nombre=%L;', u.username,u.password_hash,r.nombre)
FROM seguridad.usuarios u JOIN seguridad.roles r ON r.id=u.role_id
WHERE u.username='admin' AND u.activo=true AND r.nombre IN ('ADMIN','DEVELOPER');
'@
        $adminSql = & $psqlCommand @connection '-X' '-A' '-t' '--command' $adminQuery
        if ($LASTEXITCODE -ne 0 -or -not $adminSql) { throw 'Falta una cuenta admin activa en la base local.' }
        $sql += "`n" + ($adminSql -join "`n")
    }
    $sql += "`nCOMMIT;`n"
    [System.IO.File]::WriteAllText($outputFile, $sql, $utf8)
    Write-Output "SQL generado: $outputFile"
    Write-Output "Modo: $kind. La base local no se modifico. No se ha ejecutado en Neon."
} finally {
    [Environment]::SetEnvironmentVariable('PGPASSWORD', $previousPassword, 'Process')
    # Solo archivos temporales propios, sin borrados recursivos.
    foreach ($temporary in @($schemaDump, $seedDump)) {
        if (Test-Path -LiteralPath $temporary -PathType Leaf) { Remove-Item -LiteralPath $temporary }
    }
}
