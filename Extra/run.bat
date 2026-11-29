@echo off
setlocal EnableExtensions EnableDelayedExpansion

set "ROOT=%~dp0"
set "JAVAC="
set "JAVA="

if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)

if not defined JAVAC (
    for /d %%D in ("%ProgramFiles%\Java\latest\jdk-*") do (
        if exist "%%~fD\bin\javac.exe" (
            set "JAVAC=%%~fD\bin\javac.exe"
            set "JAVA=%%~fD\bin\java.exe"
        )
    )
)

if not defined JAVAC (
    where javac.exe >nul 2>nul
    if not errorlevel 1 (
        set "JAVAC=javac.exe"
        set "JAVA=java.exe"
    )
)

if not defined JAVAC (
    echo A JDK was not found. Set JAVA_HOME to a JDK installation or add javac to PATH.
    exit /b 1
)

set "SOURCES="
for /r "%ROOT%" %%F in (*.java) do set "SOURCES=!SOURCES! "%%~fF""

if not exist "%ROOT%out" mkdir "%ROOT%out"
pushd "%ROOT%"
"%JAVAC%" -encoding UTF-8 -d "%ROOT%out" !SOURCES!
if errorlevel 1 (
    popd
    exit /b 1
)

"%JAVA%" -cp "%ROOT%out" Main
set "APP_EXIT=%ERRORLEVEL%"
popd
exit /b %APP_EXIT%
