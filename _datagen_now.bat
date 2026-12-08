@echo off
rem Nuclear Science datagen check. Usage: _datagen_now.bat
rem Same constraints as _build_now.bat: absolute gradlew path, no --offline,
rem separate err file because javac/MC logs are German and native stderr aborts PS.
cd /d "C:\Users\Bruker\Desktop\Modding 1.21\Nuclear-Science"
call "C:\Users\Bruker\Desktop\Modding 1.21\Nuclear-Science\gradlew.bat" runClientData --console=plain > datagen_out.txt 2> datagen_err.txt
echo EXITCODE=%ERRORLEVEL%>> datagen_out.txt