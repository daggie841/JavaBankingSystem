
@echo off
echo Configuring Java 21 for VS Code...

set "JDK=C:\Users\dougl\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
set "BIN=%JDK%\bin"

if not exist "%BIN%\java.exe" (
    echo Java installation not found!
    pause
    exit /b 1
)

setx JAVA_HOME "%JDK%"

powershell -NoProfile -Command "$p=[Environment]::GetEnvironmentVariable('Path','User'); $b='%BIN%'; if (($p -split ';') -notcontains $b) { [Environment]::SetEnvironmentVariable('Path', (($p.TrimEnd(';')+';'+$b).TrimStart(';')), 'User') }"

echo.
echo Java configuration completed!
echo Restart VS Code.
pause
