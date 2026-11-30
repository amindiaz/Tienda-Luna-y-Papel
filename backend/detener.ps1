# Apaga los microservicios y la base de datos. Los datos se conservan.
# Uso:  .\detener.ps1
#       .\detener.ps1 -BorrarDatos   (elimina tambien la base de datos)
param([switch]$BorrarDatos)

Set-Location $PSScriptRoot

if (Test-Path "logs\pids.txt") {
    foreach ($id in Get-Content "logs\pids.txt") {
        $proceso = Get-Process -Id $id -ErrorAction SilentlyContinue
        if ($proceso -and $proceso.ProcessName -eq "java") {
            Stop-Process -Id $id -Force
        }
    }
    Remove-Item "logs\pids.txt"
}

if ($BorrarDatos) {
    docker compose down -v
} else {
    docker compose stop
}
Write-Host "Detenido."
