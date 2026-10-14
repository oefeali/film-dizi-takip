@echo off
chcp 65001 >nul
title Seans - film ve dizi gunlugu
cd /d "%~dp0"

echo ============================================================
echo    Seans - film ve dizi gunlugu
echo ============================================================
echo.

rem --- Java kurulu mu? ---
where java >nul 2>nul
if errorlevel 1 (
  echo [HATA] Java bulunamadi. JDK 17 ya da ustu kurulu olmalidir.
  echo.
  pause
  exit /b 1
)

rem --- Uygulama dosyasi var mi? Yoksa derle. ---
set "JAR="
for %%F in (target\film-dizi-takip-*.jar) do set "JAR=%%F"
if not defined JAR (
  echo Uygulama dosyasi yok; derleniyor. Ilk seferde birkac dakika surebilir...
  call mvnw.cmd -B -q clean package -DskipTests
  if errorlevel 1 (
    echo [HATA] Derleme basarisiz oldu.
    pause
    exit /b 1
  )
  for %%F in (target\film-dizi-takip-*.jar) do set "JAR=%%F"
)

if not defined PORT set "PORT=8080"

echo Uygulama baslatiliyor, lutfen bekleyin...
echo Tarayici birkac saniye icinde otomatik acilacak.
echo.
echo    Seans        : http://127.0.0.1:%PORT%/
echo    API belgesi  : http://127.0.0.1:%PORT%/swagger-ui.html
echo    Veriler      : data\ klasoru
echo.
echo (Durdurmak icin bu pencereyi kapatin.)
echo ------------------------------------------------------------
echo.

rem --- 8 saniye sonra tarayiciyi otomatik ac (uygulama acilirken) ---
start "" cmd /c "timeout /t 8 >nul & start """" http://127.0.0.1:%PORT%/"

rem --- Uygulamayi calistir (bu pencere acik kaldikca calisir) ---
java -jar "%JAR%"

echo.
echo Uygulama durduruldu.
pause
