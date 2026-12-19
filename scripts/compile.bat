@echo off
rem Compile seluruh sumber Kotlin menjadi fat jar out\ular-tangga.jar
rem Pakai kotlinc PATH, atau set KOTLINC ke bin kotlinc.
cd /d %~dp0..
if not exist out mkdir out
if defined KOTLINC (set "KC=%KOTLINC%") else (set "KC=kotlinc")
dir /s /b src\main\kotlin\*.kt src\test\kotlin\*.kt > sources.txt
"%KC%" -include-runtime -d out\ular-tangga.jar @sources.txt
del sources.txt
echo Compile selesai: out\ular-tangga.jar
