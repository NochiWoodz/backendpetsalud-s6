@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist evidencia mkdir evidencia
echo ================================================================
echo  PetSalud S6 - mvnw clean verify (pruebas + JaCoCo)
echo  Inicio: %date% %time%
echo ================================================================
java -version 2>&1 | powershell -NoProfile -Command "$input | Tee-Object -FilePath evidencia\java_version.txt"
powershell -NoProfile -Command "& .\mvnw.cmd clean verify 2>&1 | Tee-Object -FilePath evidencia\mvn_verify.log"
echo.
echo ================================================================
echo  Fin: %date% %time%
echo ================================================================
if exist target\site\jacoco\jacoco.csv copy /y target\site\jacoco\jacoco.csv evidencia\jacoco.csv >nul
if exist target\site\jacoco\index.html start "" "target\site\jacoco\index.html"
echo.
echo Listo. Los registros quedaron en la carpeta "evidencia". Puedes cerrar esta ventana.
pause
