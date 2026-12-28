@echo off
rem Arrete l'application en mode local (et MySQL si lance par start.bat) ou Docker (docker compose down)
setlocal
cd /d "%~dp0"
set "XAMPP=C:\xampp"
set "MARQUE=%TEMP%\gestion-stages-mysql.txt"
set "CODE=0"
set "QUIET="
set "MODE="

for %%a in (%*) do (
    if /i "%%~a"=="/q" set "QUIET=1"
    if /i "%%~a"=="docker" set "MODE=docker"
    if /i "%%~a"=="/docker" set "MODE=docker"
    if /i "%%~a"=="local" set "MODE=local"
    if /i "%%~a"=="/local" set "MODE=local"
)

if defined MODE goto :mode_choisi
set "MODE=local"
if defined QUIET goto :mode_choisi
rem Hors parentheses : dans un bloc, %CHOIX% serait lu avant la saisie
echo Choisir le mode d'arret :
echo   [1] Local (arreter l'application et MySQL) [defaut]
echo   [2] Docker (docker compose down)
set "CHOIX="
set /p "CHOIX=Votre choix (1 ou 2) : "
if "%CHOIX%"=="2" set "MODE=docker"
:mode_choisi

if /i "%MODE%"=="docker" goto :docker_stop

powershell -NoProfile -Command "$c = Get-NetTCPConnection -State Listen -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -First 1; if (-not $c) { 'Application : deja arretee'; exit 0 }; $p = Get-CimInstance Win32_Process -Filter ('ProcessId=' + $c.OwningProcess); if ($p.CommandLine -notmatch 'GestionStagesApplication|gestion-stages.*\.jar') { 'Le port 8080 est utilise par un autre programme (' + $p.Name + ') : rien n''est arrete.'; exit 1 }; Stop-Process -Id $p.ProcessId -Force -ErrorAction Stop; 'Application : arretee'"
if errorlevel 1 set "CODE=1"

powershell -NoProfile -Command "$c = Get-NetTCPConnection -State Listen -LocalPort 8081 -ErrorAction SilentlyContinue | Select-Object -First 1; if (-not $c) { 'CSR    : deja arrete'; exit 0 }; $p = Get-CimInstance Win32_Process -Filter ('ProcessId=' + $c.OwningProcess); if ($p.CommandLine -notmatch 'php.*localhost:8081.*csr') { 'Le port 8081 est utilise par un autre programme (' + $p.Name + ') : rien n''est arrete.'; exit 1 }; Stop-Process -Id $p.ProcessId -Force -ErrorAction Stop; 'CSR    : arrete'"
if errorlevel 1 set "CODE=1"

if not exist "%MARQUE%" (
    echo MySQL  : non lance par start.bat, laisse tel quel
    goto :fin
)
rem Demander l'arret, attendre la fin du processus (15 s), le forcer s'il reste bloque
set "ATTENTE=15000"
powershell -NoProfile -Command "$c = Get-NetTCPConnection -State Listen -LocalPort 3306 -ErrorAction SilentlyContinue | Select-Object -First 1; if (-not $c) { exit 0 }; $p = Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue; if (-not $p) { exit 0 }; if ($p.ProcessName -ne 'mysqld') { exit 1 }; $null = $p.Handle; & '%XAMPP%\mysql\bin\mysqladmin.exe' -u root shutdown; if ($LASTEXITCODE -ne 0) { exit 1 }; if (-not $p.WaitForExit(%ATTENTE%)) { 'MySQL  : processus bloque, arret force'; Stop-Process -Id $p.Id -Force -ErrorAction SilentlyContinue; if (-not $p.WaitForExit(5000)) { exit 1 } }; exit 0"
if errorlevel 1 (
    echo MySQL  : arret impossible, utiliser le panneau XAMPP
    set "CODE=1"
) else (
    echo MySQL  : arrete
)
del "%MARQUE%"
goto :fin

:docker_stop
where docker >nul 2>&1
if errorlevel 1 (
    echo Docker est introuvable dans le PATH.
    set "CODE=1"
    goto :fin
)
echo Docker : arret des conteneurs...
docker compose down
if errorlevel 1 (
    echo Docker : echec de docker compose down.
    set "CODE=1"
) else (
    echo Docker : conteneurs arretes
)

:fin
if not defined QUIET pause
exit /b %CODE%
