@echo off
rem Compile seluruh sumber Java ke folder out/
cd /d %~dp0..
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
echo Compile selesai. File kelas ada di folder out\
