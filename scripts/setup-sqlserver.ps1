# =====================================================================
# Configuración de SQL Server Express (instancia SQLEXPRESS) para Prode
# EJECUTAR COMO ADMINISTRADOR, UNA SOLA VEZ.
#
# Qué hace:
#   1. Habilita el protocolo TCP/IP (el driver JDBC solo conecta por TCP).
#   2. Fija el puerto estático 1433.
#   3. Activa el modo de autenticación mixto (SQL + Windows).
#   4. Reinicia el servicio para aplicar los cambios.
#   5. Crea el login SQL 'prode_user' con permisos sobre la base 'prode'.
#
# Es idempotente: se puede correr más de una vez sin romper nada.
# =====================================================================

#Requires -RunAsAdministrator
$ErrorActionPreference = 'Stop'

# Ruta de registro de la instancia (SQL Server 2022 = MSSQL16).
$instanceKey = 'HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\MSSQL16.SQLEXPRESS\MSSQLServer'
$tcpKey      = "$instanceKey\SuperSocketNetLib\Tcp"
$ipAllKey    = "$tcpKey\IPAll"

if (-not (Test-Path $instanceKey)) {
    throw "No se encontró la instancia SQLEXPRESS en el registro ($instanceKey)."
}

Write-Host '1/5  Habilitando TCP/IP...' -ForegroundColor Cyan
Set-ItemProperty -Path $tcpKey   -Name 'Enabled'         -Value 1

Write-Host '2/5  Fijando puerto estático 1433...' -ForegroundColor Cyan
Set-ItemProperty -Path $ipAllKey -Name 'TcpPort'         -Value '1433'
Set-ItemProperty -Path $ipAllKey -Name 'TcpDynamicPorts' -Value ''

Write-Host '3/5  Activando modo de autenticación mixto...' -ForegroundColor Cyan
Set-ItemProperty -Path $instanceKey -Name 'LoginMode' -Value 2

Write-Host '4/5  Reiniciando el servicio MSSQL$SQLEXPRESS...' -ForegroundColor Cyan
Restart-Service -Name 'MSSQL$SQLEXPRESS' -Force

Write-Host '5/5  Creando login prode_user y asignando db_owner sobre prode...' -ForegroundColor Cyan
$sqlScript = @'
IF SUSER_ID('prode_user') IS NULL
    CREATE LOGIN prode_user WITH PASSWORD = 'Prode_2026!', CHECK_POLICY = OFF;
GO
USE prode;
GO
IF USER_ID('prode_user') IS NULL
    CREATE USER prode_user FOR LOGIN prode_user;
GO
ALTER ROLE db_owner ADD MEMBER prode_user;
GO
'@
$tmp = Join-Path $env:TEMP 'prode_setup.sql'
Set-Content -Path $tmp -Value $sqlScript -Encoding ASCII
sqlcmd -S 'localhost\SQLEXPRESS' -E -b -i $tmp
Remove-Item $tmp -Force

Write-Host ''
Write-Host 'LISTO.' -ForegroundColor Green
Write-Host '  - TCP/IP habilitado en localhost:1433'
Write-Host '  - Login SQL: prode_user  /  Password: Prode_2026!'
Write-Host '  - Permisos db_owner sobre la base prode'
