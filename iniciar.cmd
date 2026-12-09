@echo off
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  if exist "%JAVA_HOME%\bin\javac.exe" set "PATH=%JAVA_HOME%\bin;%PATH%"
)
where javac >nul 2>nul
if errorlevel 1 (
  echo O JDK nao foi encontrado. Instale o JDK 17 ou superior e confira o PATH ou JAVA_HOME.
  pause
  exit /b 1
)
if not exist build\web-classes mkdir build\web-classes
javac -encoding UTF-8 -d build\web-classes src\orcamentador\*.java
if errorlevel 1 (
  pause
  exit /b 1
)
echo Abra http://127.0.0.1:8083 no navegador. Mantenha esta janela aberta.
java -cp build\web-classes orcamentador.OrcamentoWeb 8083
pause
