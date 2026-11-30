# Levanta la base de datos (Docker) y los 5 microservicios.
# Uso:  .\iniciar.ps1            compila y arranca
#       .\iniciar.ps1 -SinCompilar
param([switch]$SinCompilar)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Get-VersionJava($carpeta) {
    $release = Join-Path $carpeta "release"
    if (-not (Test-Path $release)) { return 0 }
    $linea = Get-Content $release | Where-Object { $_ -like 'JAVA_VERSION=*' } | Select-Object -First 1
    if ($linea -match 'JAVA_VERSION="(\d+)') { return [int]$Matches[1] }
    return 0
}

# Spring Boot 3.5 funciona con Java 17 a 25. Se prefiere el 21.
function Find-Jdk {
    $candidatos = @()
    if ($env:JAVA_HOME) { $candidatos += $env:JAVA_HOME }
    foreach ($base in "$env:USERPROFILE\.jdks", "C:\Program Files\Java", "C:\Program Files\Eclipse Adoptium", "C:\Program Files\Microsoft") {
        if (Test-Path $base) { $candidatos += (Get-ChildItem $base -Directory).FullName }
    }
    $validos = $candidatos | Where-Object { (Test-Path (Join-Path $_ "bin\javac.exe")) }
    $elegido = $validos | Where-Object { (Get-VersionJava $_) -eq 21 } | Select-Object -First 1
    if (-not $elegido) {
        $elegido = $validos | Where-Object { $v = Get-VersionJava $_; $v -ge 21 -and $v -le 25 } | Select-Object -First 1
    }
    if (-not $elegido) { throw "No se encontro un JDK 21 a 25. Instala el JDK 21 o define JAVA_HOME." }
    return $elegido
}

if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
    Write-Host "Se creo .env a partir de .env.example"
}

$env:JAVA_HOME = Find-Jdk
Write-Host "Java: $env:JAVA_HOME"

$puertos = [ordered]@{ "auth" = 8081; "productos" = 8082; "inventario" = 8083; "pedidos" = 8084; "contacto" = 8085 }
$ocupados = $puertos.Values | Where-Object { Get-NetTCPConnection -State Listen -LocalPort $_ -ErrorAction SilentlyContinue }
if ($ocupados) { throw "Puertos ocupados: $($ocupados -join ', '). Ejecuta .\detener.ps1 primero." }

Write-Host "Iniciando PostgreSQL en Docker..."
docker compose up -d --wait
if ($LASTEXITCODE -ne 0) { throw "No se pudo iniciar la base de datos. Esta abierto Docker Desktop?" }

if (-not $SinCompilar) {
    Write-Host "Compilando (la primera vez descarga dependencias)..."
    & .\mvnw.cmd -B -q -ntp -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw "Fallo la compilacion" }
}

New-Item -ItemType Directory -Force "logs" | Out-Null
$java = Join-Path $env:JAVA_HOME "bin\java.exe"
$pids = @()
foreach ($nombre in $puertos.Keys) {
    $jar = "$nombre-service\target\$nombre-service.jar"
    if (-not (Test-Path $jar)) { throw "Falta $jar. Ejecuta sin -SinCompilar." }
    $proceso = Start-Process $java -ArgumentList "-Dfile.encoding=UTF-8", "-Xmx256m", "-jar", $jar `
        -WorkingDirectory $PSScriptRoot -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput "logs\$nombre.log" -RedirectStandardError "logs\$nombre.error.log"
    $pids += $proceso.Id
    $pids | Set-Content "logs\pids.txt"
}

Write-Host "Esperando que respondan los microservicios..."
foreach ($nombre in $puertos.Keys) {
    $puerto = $puertos[$nombre]
    $listo = $false
    for ($i = 0; $i -lt 60 -and -not $listo; $i++) {
        try {
            Invoke-WebRequest "http://127.0.0.1:$puerto/v3/api-docs" -UseBasicParsing -TimeoutSec 3 | Out-Null
            $listo = $true
        } catch { Start-Sleep -Seconds 2 }
    }
    if (-not $listo) { throw "$nombre-service no respondio. Revisa logs\$nombre.log" }
    Write-Host ("  {0,-20} http://localhost:{1}/swagger-ui.html" -f "$nombre-service", $puerto)
}
Write-Host "Todo listo. Para apagar: .\detener.ps1"
