#!/bin/bash
set -e

echo "=== Starting EMS All-in-One Container ==="

mkdir -p /var/run/mysqld
chown mysql:mysql /var/run/mysqld

if [ ! -d /var/lib/mysql/mysql ]; then
    echo "Initializing MySQL data directory..."
    chown -R mysql:mysql /var/lib/mysql
    mysqld --initialize-insecure --user=mysql --datadir=/var/lib/mysql
fi

echo "[1/5] Starting MySQL..."
mysqld --user=mysql --datadir=/var/lib/mysql &

echo "[2/5] Waiting for MySQL to be ready..."
for i in $(seq 1 60); do
    if mysqladmin ping -h 127.0.0.1 --silent 2>/dev/null; then
        echo "MySQL is ready!"
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "ERROR: MySQL failed to start!"
        exit 1
    fi
    sleep 2
done

echo "[3/5] Initializing database..."
mysql -u root -h 127.0.0.1 -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY 'root'; FLUSH PRIVILEGES;" 2>/dev/null || true
mysql -u root -proot -h 127.0.0.1 -e "CREATE DATABASE IF NOT EXISTS ems_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>/dev/null || true
mysql -u root -proot -h 127.0.0.1 ems_db < /app/db/init.sql 2>/dev/null || true

echo "[4/5] Starting backend..."
cd /app/backend
export SPRING_DATASOURCE_URL="jdbc:mysql://127.0.0.1:3306/ems_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=root
java -jar target/*.jar &

echo "Waiting for backend to start..."
for i in $(seq 1 60); do
    if curl -s -o /dev/null http://127.0.0.1:8080 2>/dev/null; then
        echo "Backend is ready!"
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "WARNING: Backend may still be starting..."
    fi
    sleep 3
done

echo "[5/5] Starting Nginx..."
nginx -g 'daemon off;' &

echo ""
echo "=== All services started ==="
echo "MySQL:    0.0.0.0:3306"
echo "Backend:  0.0.0.0:8080"
echo "Frontend: 0.0.0.0:80"
echo "=============================="

wait -n
