@echo off
rem Jalankan server Ular Tangga. Pemakaian: run-server.bat [port]  (default 8888)
cd /d %~dp0..
if "%~1"=="" (set PORT=8888) else (set PORT=%~1)
if defined JAVA_HOME (set "JAVA=%JAVA_HOME%\bin\java.exe") else (set "JAVA=java")
"%JAVA%" -cp out ular.server.SnakeLadderServer %PORT%
