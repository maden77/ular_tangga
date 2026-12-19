@echo off
rem Mainkan versi console lokal (2-4 pemain bergiliran, ada chat lokal).
cd /d %~dp0..
java -cp out\ular-tangga.jar ular.cli.ConsoleGame
