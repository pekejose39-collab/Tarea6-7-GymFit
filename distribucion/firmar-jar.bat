@echo off
REM ============================================================
REM  Firma del JAR de GymFit Manager con jarsigner
REM  Ejecútalo desde la carpeta "distribucion" del proyecto:
REM      cd distribucion
REM      firmar-jar.bat
REM  Te pedirá la contraseña del keystore: NO la escribas aquí.
REM ============================================================

set KEYSTORE=%USERPROFILE%\gymfit-keystore.jks
set ALIAS=gymfit

REM 1) Crear el keystore (solo la primera vez)
if not exist "%KEYSTORE%" (
    keytool -genkeypair -alias %ALIAS% -keyalg RSA -keysize 2048 -validity 365 ^
        -keystore "%KEYSTORE%" ^
        -dname "CN=Jose Soto Mantegazza, OU=2DAM, O=GymFit, C=ES"
)

REM 2) Copiar el JAR generado por Maven a la carpeta de salida
copy /Y ..\target\GymFitManager.jar salida\GymFitManager.jar

REM 3) Firmar
jarsigner -keystore "%KEYSTORE%" salida\GymFitManager.jar %ALIAS%

REM 4) Verificar la firma
jarsigner -verify -verbose -certs salida\GymFitManager.jar | findstr /C:"jar verified" /C:"jar verificado"

pause
