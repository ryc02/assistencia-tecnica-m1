@echo off
setlocal
title Console do Banco de Dados H2
color 0A
cd /d "%~dp0"

set "H2_VER=2.2.224"
set "H2_JAR=%USERPROFILE%\.m2\repository\com\h2database\h2\%H2_VER%\h2-%H2_VER%.jar"

where java >nul 2>nul
if errorlevel 1 (
    echo [ERRO] Java nao encontrado. Instale o JDK 17 e tente de novo.
    pause
    exit /b 1
)

:: 1) Jar no repositorio local do Maven
if exist "%H2_JAR%" goto abrir

:: 2) Jar ja copiado antes para target\h2
set "H2_JAR=%~dp0target\h2\h2-%H2_VER%.jar"
if exist "%H2_JAR%" goto abrir

:: 3) Baixa o jar com o Maven do projeto
echo Baixando o driver do H2 pela primeira vez...
call "%~dp0mvnw.cmd" -q dependency:copy -Dartifact=com.h2database:h2:%H2_VER% -DoutputDirectory="%~dp0target\h2"
if not exist "%H2_JAR%" (
    echo [ERRO] Nao foi possivel obter o h2-%H2_VER%.jar. Verifique a internet.
    pause
    exit /b 1
)

:abrir
echo ===================================================
echo     Assistencia Tecnica - Acesso ao Banco
echo ===================================================
echo.
echo O navegador abrira automaticamente.
echo.
echo Copie esta URL e cole no campo "JDBC URL" do site:
echo jdbc:h2:file:%~dp0data\assistenciadb;MODE=MySQL;AUTO_SERVER=TRUE
echo.
echo Usuario: sa
echo Senha: (deixe em branco)
echo ===================================================

java -cp "%H2_JAR%" org.h2.tools.Server -web -browser -tcp -tcpAllowOthers -webAllowOthers

pause