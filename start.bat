@echo off
rem Lance MySQL (XAMPP) si besoin, puis l'application sur http://localhost:8080
setlocal
cd /d "%~dp0"
set "XAMPP=C:\xampp"
set "URL=http://localhost:8080"
set "MARQUE=%TEMP%\gestion-stages-mysql.txt"

rem --- Le port 8080 doit etre libre ---
call :port 8080
if not errorlevel 1 (
    echo Le port 8080 est deja utilise : l'application est peut-etre deja lancee.
    echo Ouvrir %URL% ou lancer stop.bat.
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

rem --- Application ---
:application
echo Application : demarrage, patienter (journal : app.log)...
type nul > app.log
powershell -NoProfile -Command "Start-Process cmd.exe -ArgumentList '/c .\mvnw.cmd spring-boot:run > app.log 2>&1' -WindowStyle Hidden"
set /a n=0
:attente_app
curl.exe -s -f -o nul %URL%/
if not errorlevel 1 goto :pret
findstr /c:"BUILD FAILURE" /c:"Application run failed" app.log >nul
if not errorlevel 1 goto :echec_app
set /a n+=1
if %n% geq 180 (
    echo Demarrage trop long : voir app.log
    goto :erreur
)
call :pause1s
goto :attente_app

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

:pret
echo Application prete : %URL%
if /i not "%~1"=="/q" start "" %URL%
exit /b 0

:erreur
if /i not "%~1"=="/q" pause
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
