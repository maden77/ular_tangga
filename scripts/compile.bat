@echo off
rem Compile seluruh sumber Java ke folder out/
rem Bila JAVA_HOME diset, javac diambil dari sana; bila tidak, pakai javac PATH.
cd /d %~dp0..
if not exist out mkdir out
if defined JAVA_HOME (set "JC=%JAVA_HOME%\bin\javac.exe") else (set "JC=javac")
dir /s /b src\*.java > sources.txt
"%JC%" -encoding UTF-8 -d out @sources.txt
del sources.txt
echo Compile selesai. File kelas ada di folder out\
