@echo off
rem Lance l'application et le client CSR en mode local (XAMPP MySQL + Maven + PHP) ou Docker (docker compose)
setlocal
cd /d "%~dp0"
set "XAMPP=C:\xampp"
set "URL=http://localhost:8080"
set "URL_CSR=http://localhost:8081"
set "MARQUE=%TEMP%\gestion-stages-mysql.txt"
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
echo Choisir le mode de demarrage :
echo   [1] Local (XAMPP MySQL + Maven) [defaut]
echo   [2] Docker (docker compose up -d --build)
set "CHOIX="
set /p "CHOIX=Votre choix (1 ou 2) : "
if "%CHOIX%"=="2" set "MODE=docker"
:mode_choisi

rem --- Le port 8080 doit etre libre ---
call :port 8080
if not errorlevel 1 (
    echo Le port 8080 est deja utilise : l'application est peut-etre deja lancee.
    echo Ouvrir %URL% ou lancer stop.bat.
    goto :erreur
)

rem --- Le port 8081 (serveur CSR) doit etre libre ---
call :port 8081
if not errorlevel 1 (
    echo Le port 8081 du serveur CSR est deja utilise : lancer stop.bat ou liberer le port.
    goto :erreur
)

rem --- Choix du JDK : 21 ou 17, sinon JAVA_HOME ---
set "JDK="
for /d %%d in ("%ProgramFiles%\Java\jdk-17*" "%ProgramFiles%\Eclipse Adoptium\jdk-17*" "%ProgramFiles%\Java\jdk-21*" "%ProgramFiles%\Eclipse Adoptium\jdk-21*") do if exist "%%~d\bin\javac.exe" set "JDK=%%~d"
if defined JDK set "JAVA_HOME=%JDK%"
if not defined JAVA_HOME (
    echo JDK 17 ou 21 introuvable : installer un JDK ou definir JAVA_HOME.
    goto :erreur
)
echo JDK    : %JAVA_HOME%

if /i "%MODE%"=="docker" goto :docker_start

rem --- MySQL ---
call :port 3306
if not errorlevel 1 (
    echo MySQL  : deja lance
    goto :application
)
if not exist "%XAMPP%\mysql\bin\mysqld.exe" (
    echo MySQL n'est pas lance et XAMPP est introuvable dans %XAMPP%.
    echo Demarrer MySQL puis relancer start.bat.
    goto :erreur
)
set "RELANCE="
:demarrer_mysql
echo MySQL  : demarrage...
call :mysql
set /a n=0
:attente_mysql
rem Attendre une vraie reponse : le port peut s'ouvrir juste avant un plantage de MySQL
"%XAMPP%\mysql\bin\mysqladmin.exe" -u root --connect-timeout=2 ping >nul 2>&1
if not errorlevel 1 (
    echo lance par start.bat> "%MARQUE%"
    goto :application
)
set /a n+=1
rem Nouvel essai si MySQL s'est arrete tout seul
tasklist /fi "imagename eq mysqld.exe" | "%SystemRoot%\System32\find.exe" /i "mysqld.exe" >nul
if errorlevel 1 call :mysql
if %n% geq 30 (
    echo MySQL ne demarre pas : voir %XAMPP%\mysql\data\mysql_error.log
    goto :erreur
)
call :pause1s
goto :attente_mysql

rem --- Application (local) ---
:application
echo Application : demarrage, patienter (journal : app.log)...
type nul > app.log
powershell -NoProfile -Command "Start-Process cmd.exe -ArgumentList '/c .\mvnw.cmd spring-boot:run > app.log 2>&1' -WindowStyle Hidden"
set /a n=0
:attente_app
curl.exe -s -f -o nul %URL%/
if not errorlevel 1 goto :csr
findstr /c:"BUILD FAILURE" /c:"Application run failed" app.log >nul
if not errorlevel 1 goto :echec_app
set /a n+=1
if %n% geq 180 (
    echo Demarrage trop long : voir app.log
    goto :erreur
)
call :pause1s
goto :attente_app

rem --- Serveur CSR (local) : serveur web de PHP, fourni avec XAMPP ---
:csr
set "PHP=%XAMPP%\php\php.exe"
if not exist "%PHP%" for %%p in (php.exe) do set "PHP=%%~$PATH:p"
if not defined PHP (
    echo PHP introuvable : le client CSR n'est pas lance. Servir le dossier csr sur le port 8081.
    goto :pret
)
powershell -NoProfile -Command "Start-Process '%PHP%' -ArgumentList '-S','localhost:8081','-t','csr' -WindowStyle Hidden"
set /a n=0
:attente_csr
curl.exe -s -f -o nul %URL_CSR%/config.js
if not errorlevel 1 goto :pret
set /a n+=1
if %n% geq 15 (
    echo Le serveur CSR ne demarre pas sur le port 8081.
    goto :erreur
)
call :pause1s
goto :attente_csr

:echec_app
rem Si MySQL lance par ce script a plante entre-temps, recommencer une fois
if not exist "%MARQUE%" goto :afficher_erreurs
if defined RELANCE goto :afficher_erreurs
"%XAMPP%\mysql\bin\mysqladmin.exe" -u root --connect-timeout=2 ping >nul 2>&1
if not errorlevel 1 goto :afficher_erreurs
echo MySQL s'est arrete tout seul : nouvel essai
set "RELANCE=1"
goto :demarrer_mysql
:afficher_erreurs
echo L'application n'a pas demarre. Erreurs :
findstr /c:"ERROR" app.log
goto :erreur

rem --- Application (Docker) ---
:docker_start
where docker >nul 2>&1
if errorlevel 1 (
    echo Docker est introuvable dans le PATH. Installer Docker Desktop puis reessayer.
    goto :erreur
)
rem Demarrer Docker Desktop si le moteur ne repond pas
docker info >nul 2>&1
if not errorlevel 1 goto :docker_pret
set "DOCKER_DESKTOP="
for %%d in (docker.exe) do set "DOCKER_DESKTOP=%%~dp$PATH:d..\..\Docker Desktop.exe"
if not exist "%DOCKER_DESKTOP%" (
    echo Docker ne repond pas et Docker Desktop est introuvable : le demarrer puis reessayer.
    goto :erreur
)
echo Docker Desktop : demarrage, patienter...
start "" "%DOCKER_DESKTOP%"
set /a n=0
:attente_moteur
docker info >nul 2>&1
if not errorlevel 1 goto :docker_pret
set /a n+=1
if %n% geq 120 (
    echo Docker Desktop ne demarre pas : l'ouvrir pour voir l'erreur.
    goto :erreur
)
call :pause1s
goto :attente_moteur
:docker_pret
rem Toujours reconstruire : un ancien JAR lancerait une ancienne version du code
echo Construction du JAR...
call .\mvnw.cmd -q package -DskipTests
if errorlevel 1 (
    echo Echec de la construction du JAR.
    goto :erreur
)
echo Docker : demarrage de mysql, de l'application et du client CSR...
docker compose up -d --build
if errorlevel 1 (
    echo Echec de docker compose up : voir l'erreur ci-dessus.
    echo Si le port 3306 est occupe, arreter le MySQL de XAMPP.
    goto :erreur
)
echo Application Docker : attente de disponibilite...
set /a n=0
:attente_docker
curl.exe -s -f -o nul %URL%/
if not errorlevel 1 goto :pret
set /a n+=1
if %n% geq 120 (
    echo Demarrage Docker trop long : verifier avec "docker compose logs"
    goto :erreur
)
call :pause1s
goto :attente_docker

:pret
echo Application prete : %URL%
echo Client CSR        : %URL_CSR%
if not defined QUIET start "" %URL%
exit /b 0

:erreur
if not defined QUIET pause
exit /b 1

rem Retourne 0 si le port est ecoute
:port
powershell -NoProfile -Command "if (Get-NetTCPConnection -State Listen -LocalPort %1 -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }"
exit /b %errorlevel%

:mysql
powershell -NoProfile -Command "Start-Process '%XAMPP%\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=mysql\bin\my.ini','--standalone' -WorkingDirectory '%XAMPP%' -WindowStyle Hidden"
exit /b 0

:pause1s
ping -n 2 127.0.0.1 >nul
exit /b 0
