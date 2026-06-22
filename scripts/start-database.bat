@echo off
echo Starting MariaDB server...
start "" /B "C:\Program Files\MariaDB 12.3\bin\mysqld.exe" --defaults-file="C:\Program Files\MariaDB 12.3\data\my.ini"
timeout /t 3 /nobreak >nul
echo MariaDB should be listening on port 3306.
