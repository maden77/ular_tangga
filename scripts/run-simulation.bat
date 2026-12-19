@echo off
rem Simulasi otomatis: server + 4 bot sampai ada pemenang, lalu cek chat.
cd /d %~dp0..
if "%~1"=="" (set PORT=8899) else (set PORT=%~1)
java -cp out ular.test.SimulateGame %PORT%
