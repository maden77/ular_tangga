@echo off
rem Jalankan satu klien pemain.
rem Pemakaian: run-client.bat [host] [port] [nama]
cd /d %~dp0..
if "%~1"=="" (set HOST=localhost) else (set HOST=%~1)
if "%~2"=="" (set PORT=8888) else (set PORT=%~2)
if "%~3"=="" (
  java -cp out ular.client.SnakeLadderClient %HOST% %PORT%
) else (
  java -cp out ular.client.SnakeLadderClient %HOST% %PORT% %~3
)
