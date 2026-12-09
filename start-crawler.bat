@echo off
chcp 65001 >nul
rem ============================================================
rem  Web Crawler - запуск вузла
rem  Параметри можна змінити нижче (або задати змінними середовища)
rem ============================================================
cd /d "%~dp0"

if "%PORT%"=="" set PORT=8080
if "%NODE_ID%"=="" set NODE_ID=node-A
if "%P2P_TOKEN%"=="" set P2P_TOKEN=kpi-crawler-net
if "%CRAWL_DELAY_MS%"=="" set CRAWL_DELAY_MS=300
rem Адреса вузла для автоматичного приєднання до мережі (необов'язково):
rem set P2P_SEED=http://192.168.0.10:8080

set JAR=web-crawler.jar
if not exist "%JAR%" if exist "target\web-crawler.jar" set JAR=target\web-crawler.jar
if not exist "%JAR%" if exist "target\web-crawler-1.0.0.jar" set JAR=target\web-crawler-1.0.0.jar
if not exist "%JAR%" (
    echo Не знайдено файл web-crawler.jar поруч із цим файлом запуску.
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Не знайдено Java. Встановіть Java 17 або новішу: https://adoptium.net/
    pause
    exit /b 1
)

echo Запуск Web Crawler (вузол %NODE_ID%, порт %PORT%)...
echo Після рядка "Started WebCrawlerApplication" відкрийте http://localhost:%PORT%
echo Щоб зупинити систему, закрийте це вікно.
echo.
start "" /b cmd /c "timeout /t 10 /nobreak >nul & start http://localhost:%PORT%"
java -jar "%JAR%"
pause
