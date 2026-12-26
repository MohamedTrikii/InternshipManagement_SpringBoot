@echo off
rem Arrete l'application, puis MySQL seulement si start.bat l'avait lance
setlocal
cd /d "%~dp0"
set "XAMPP=C:\xampp"
set "MARQUE=%TEMP%\gestion-stages-mysql.txt"
set "CODE=0"

powershell -NoProfile -Command "$c = Get-NetTCPConnection -State Listen -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -First 1; if (-not $c) { 'Application : deja arretee'; exit 0 }; $p = Get-CimInstance Win32_Process -Filter ('ProcessId=' + $c.OwningProcess); if ($p.CommandLine -notmatch 'GestionStagesApplication|gestion-stages.*\.jar') { 'Le port 8080 est utilise par un autre programme (' + $p.Name + ') : rien n''est arrete.'; exit 1 }; Stop-Process -Id $p.ProcessId -Force -ErrorAction Stop; 'Application : arretee'"
if errorlevel 1 set "CODE=1"

if not exist "%MARQUE%" (
    echo MySQL  : non lance par start.bat, laisse tel quel
    goto :fin
)
"%XAMPP%\mysql\bin\mysqladmin.exe" -u root shutdown
if errorlevel 1 (
    echo MySQL  : arret impossible, utiliser le panneau XAMPP
    set "CODE=1"
) else (
    echo MySQL  : arrete
)
del "%MARQUE%"

:fin
if /i not "%~1"=="/q" pause
exit /b %CODE%
