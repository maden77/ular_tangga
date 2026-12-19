@echo off
rem Simulasi otomatis: server + bot (2-4 pemain) sampai ada pemenang, lalu cek chat.
rem Pemakaian: run-simulation.bat [port] [jumlah-pemain]   (default 8899, 4)
cd /d %~dp0..
if "%~1"=="" (set PORT=8899) else (set PORT=%~1)
if "%~2"=="" (set COUNT=4) else (set COUNT=%~2)
if defined JAVA_HOME (set "JAVA=%JAVA_HOME%\bin\java.exe") else (set "JAVA=java")
"%JAVA%" -cp out ular.test.SimulateGame %PORT% %COUNT%
