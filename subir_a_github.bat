@echo off
chcp 65001 >nul
cd /d "%~dp0"
set REPO=https://github.com/NochiWoodz/backendpetsalud-s6.git
echo ================================================================
echo  Subiendo PetSalud S6 a %REPO%
echo  (El repositorio debe existir y estar vacio en GitHub.)
echo ================================================================
git --version >nul 2>&1 || ( echo ERROR: git no esta instalado. Instala Git para Windows y vuelve a intentar. & pause & exit /b 1 )
if not exist .git git init -b main
for /f "delims=" %%a in ('git config user.name') do set GN=%%a
if "%GN%"=="" git config user.name "NochiWoodz"
for /f "delims=" %%a in ('git config user.email') do set GE=%%a
if "%GE%"=="" git config user.email "NochiWoodz@users.noreply.github.com"
git add .
git commit -m "Semana 6: autenticacion, autorizacion por rol y pruebas unitarias (JUnit, Mockito, JaCoCo)"
git branch -M main
git remote remove origin >nul 2>&1
git remote add origin %REPO%
echo.
echo Se abrira la ventana de inicio de sesion de GitHub si hace falta. Inicia sesion tu mismo.
git push -u origin main
echo.
echo ================================================================
echo  Si no hubo errores, el proyecto esta en:
echo  https://github.com/NochiWoodz/backendpetsalud-s6
echo ================================================================
pause
