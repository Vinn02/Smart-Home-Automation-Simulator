@echo off
setlocal
if not exist bin mkdir bin
echo Mengompilasi Smart Home Automation Simulator (D02)...
javac -encoding UTF-8 -d bin ^
  src\main\java\smarthome\model\*.java ^
  src\main\java\smarthome\service\*.java ^
  src\main\java\smarthome\ui\*.java ^
  src\main\java\smarthome\*.java
if errorlevel 1 (
    echo Kompilasi gagal! Pastikan JDK 17 atau lebih baru sudah terpasang.
    pause
    exit /b 1
)
echo Kompilasi berhasil! Menjalankan aplikasi...
java -cp bin smarthome.Main
endlocal
