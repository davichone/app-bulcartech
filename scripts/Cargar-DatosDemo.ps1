param(
    [switch]$Aplicar,
    [string]$JavaHome = $env:JAVA_HOME
)

$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
if (-not $JavaHome -and (Test-Path -LiteralPath 'C:\Program Files\Java\jdk-26.0.1')) {
    $JavaHome = 'C:\Program Files\Java\jdk-26.0.1'
}
$java = if ($JavaHome) { Join-Path $JavaHome 'bin/java.exe' } else { 'java' }
$previousJavaHome = $env:JAVA_HOME
Push-Location $projectRoot
try {
    if ($JavaHome) { $env:JAVA_HOME = $JavaHome }
    $version = & $java -version 2>&1
    if ($LASTEXITCODE -ne 0 -or ($version -join ' ') -notmatch 'version "26[.\"]') {
        throw 'Se necesita JDK 26. Indica su carpeta con -JavaHome.'
    }
    # No cambia la conexion configurada: el cargador solo acepta localhost:5432/bulcartech.
    # Las credenciales se toman de la configuracion Spring y sus variables de entorno.
    if ($env:SPRING_DATASOURCE_URL -notmatch '^jdbc:postgresql://(localhost|127\.0\.0\.1):5432/bulcartech(\?.*)?$') {
        throw 'Define SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bulcartech y las credenciales locales antes de ejecutar.'
    }
    $output = Join-Path $projectRoot 'target/demo-loader'
    [IO.Directory]::CreateDirectory($output) | Out-Null
    $classpathFile = Join-Path $output 'classpath.txt'
    & (Join-Path $projectRoot 'mvnw.cmd') '-q' '-DskipTests' 'compile' 'dependency:build-classpath' "-Dmdep.outputFile=$classpathFile"
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo compilar o resolver las dependencias Maven.' }
    $dependencies = (Get-Content -LiteralPath $classpathFile -Raw).Trim()
    $classpath = (Join-Path $projectRoot 'target/classes') + [IO.Path]::PathSeparator + $dependencies
    $loaderArguments = @('--class-path', $classpath, (Join-Path $PSScriptRoot 'CargarOperaciones.java'))
    if ($Aplicar) { $loaderArguments += '--aplicar' }
    & $java @loaderArguments
    if ($LASTEXITCODE -ne 0) { throw 'La carga fallo. Revisa el error del cargador; la transaccion de operaciones se revierte ante errores.' }
} finally {
    $env:JAVA_HOME = $previousJavaHome
    Pop-Location
}
