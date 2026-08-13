@echo off
setlocal
chcp 65001 >nul

set "CLIENT_ROOT=%~dp0"
set "CLIENT_ROOT=%CLIENT_ROOT:~0,-1%"
set "PACKAGED_JAVA=%CLIENT_ROOT%\runtime\bin\java.exe"
set "TOOL_JAVA=%PACKAGED_JAVA%"
set "TOOLS_DIR=%CLIENT_ROOT%\tools"

if not exist "%TOOL_JAVA%" (
    set "TOOL_JAVA="
    for /f "delims=" %%J in ('where java.exe 2^>nul') do if not defined TOOL_JAVA set "TOOL_JAVA=%%J"
)
if not defined TOOL_JAVA (
    echo [VQSV] Khong tim thay java.exe (ca ban dong goi va tren PATH).
    pause
    exit /b 1
)
if not exist "%TOOLS_DIR%\AddCurrency.class" (
    echo [VQSV] Thieu %TOOLS_DIR%\AddCurrency.class
    pause
    exit /b 1
)

echo [VQSV] Dang cong tien / huy hieu vao save...
echo [VQSV] Java runner: %TOOL_JAVA%
"%TOOL_JAVA%" -cp "%TOOLS_DIR%" AddCurrency %*
set "EXIT_CODE=%ERRORLEVEL%"
echo [VQSV] Ket thuc voi ma loi %EXIT_CODE%
pause
exit /b %EXIT_CODE%
