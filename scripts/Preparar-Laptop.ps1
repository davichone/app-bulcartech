param()

$ErrorActionPreference = 'Stop'
$projectRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$configFile = Join-Path $projectRoot '.env.local'
if (-not (Test-Path -LiteralPath $configFile -PathType Leaf)) {
    throw 'Falta .env.local. No se puede transferir la conexion de esta computadora.'
}

Push-Location $projectRoot
try {
    $sourceCommit = & git rev-parse HEAD
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo identificar el commit de origen.' }
    $sourceBranch = & git branch --show-current
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo identificar la rama de origen.' }
    $pending = & git status --porcelain --untracked-files=normal
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo verificar el estado de Git.' }
    if ($pending) {
        throw 'Hay cambios sin guardar en Git. Confirma los archivos del proyecto antes de preparar la laptop.'
    }

    $outputDirectory = Join-Path $projectRoot '.datos-locales'
    [System.IO.Directory]::CreateDirectory($outputDirectory) | Out-Null
    $archivePath = Join-Path $outputDirectory ('configuracion-laptop-' + [guid]::NewGuid().ToString('N') + '.zip')
    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [System.IO.Compression.ZipFile]::Open($archivePath, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $configFile, '.env.local') | Out-Null
        $accountsFile = Join-Path $projectRoot '.credenciales-locales/cuentas.tsv'
        if (Test-Path -LiteralPath $accountsFile -PathType Leaf) {
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $accountsFile, '.credenciales-locales/cuentas.tsv') | Out-Null
        }
        $entry = $archive.CreateEntry('VERSION-ORIGEN.txt')
        $writer = New-Object System.IO.StreamWriter($entry.Open())
        try {
            $writer.WriteLine('Rama: ' + $sourceBranch)
            $writer.WriteLine('Commit: ' + $sourceCommit)
            $writer.WriteLine('Configuracion privada. No publicar. Requiere internet y acceso a la misma base Neon.')
        } finally { $writer.Dispose() }
    } finally { $archive.Dispose() }
    Write-Output ('ZIP privado preparado: ' + $archivePath)
    Write-Output 'Transfiere este ZIP solo a tu laptop y extraelo junto a pom.xml. No contiene un respaldo de PostgreSQL.'
} finally { Pop-Location }
