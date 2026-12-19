@echo off
rem Uji otomatis mesin game: 2 dan 4 pemain sampai ada pemenang + cek chat.
cd /d %~dp0..
java -cp out\ular-tangga.jar ular.test.AutomatedTest
