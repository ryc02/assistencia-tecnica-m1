@echo off
setlocal
rem Gera diagramas\m1 e diagramas\m2: projeto Astah (.asta) + PNG de cada diagrama.
rem Uso: gerar-diagramas.bat                  (procura o Astah UML instalado)
rem      gerar-diagramas.bat "C:\caminho\do\astah"

set "ASTAH=%~1"
if "%ASTAH%"=="" for %%D in ("F:\astah-UML" "C:\Program Files\astah-professional" "C:\Program Files\astah-UML") do if exist "%%~D\jre\bin\java.exe" set "ASTAH=%%~D"
if "%ASTAH%"=="" if exist "C:\Program Files\astah-UML\astah-uml.jar" set "ASTAH=C:\Program Files\astah-UML"
if "%ASTAH%"=="" (
    echo Nao encontrei o Astah. Informe a pasta: gerar-diagramas.bat "C:\caminho\do\astah"
    exit /b 1
)
set "CP=%ASTAH%\*;%ASTAH%\lib\*"
set "JAVA=%ASTAH%\jre\bin\java.exe"
if not exist "%JAVA%" set "JAVA=java"

cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 --release 11 -nowarn -cp "%CP%" -d out GeradorAstah.java M1.java M2.java
if errorlevel 1 exit /b 1

for %%V in (m1 m2) do call :gerar %%V
exit /b 0

:gerar
set "V=%1"
if not exist "..\%V%" mkdir "..\%V%"
if exist "..\%V%\assistencia-tecnica-%V%.asta" del "..\%V%\assistencia-tecnica-%V%.asta"
"%JAVA%" -Djava.awt.headless=true -cp "out;%CP%" GeradorAstah %V% "..\%V%\assistencia-tecnica-%V%.asta"
if errorlevel 1 exit /b 1
if exist "%TEMP%\astah-png-%V%" rmdir /s /q "%TEMP%\astah-png-%V%"
"%JAVA%" -cp "%CP%" com.change_vision.jude.cmdline.JudeCommandRunner -image all -resized -f "..\%V%\assistencia-tecnica-%V%.asta" -t png -o "%TEMP%\astah-png-%V%"
powershell -NoProfile -Command "$n=@{}; Get-Content -Encoding UTF8 '..\%V%\assistencia-tecnica-%V%.asta.nomes' | %% { $p=$_ -split '\|'; $n[$p[0]]=$p[1] }; $d='..\%V%\png'; if(Test-Path $d){ Remove-Item $d -Recurse -Force }; New-Item -ItemType Directory $d | Out-Null; Get-ChildItem '%TEMP%\astah-png-%V%' -Recurse -Filter *.png | %% { Copy-Item $_.FullName (Join-Path $d ($n[$_.BaseName] + '.png')) }; Get-ChildItem $d | %% { '  png  ' + $_.Name }"
del "..\%V%\assistencia-tecnica-%V%.asta.nomes"
exit /b 0
