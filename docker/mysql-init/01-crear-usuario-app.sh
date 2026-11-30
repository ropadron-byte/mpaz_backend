#!/bin/bash
# Crea el usuario de aplicación con permisos mínimos (sin DDL) sobre la base mpaz.
# El usuario de migración (mpaz_migrator) lo crea la imagen oficial de MySQL.
set -e

mysql -uroot -p"$MYSQL_ROOT_PASSWORD" <<EOF
CREATE USER IF NOT EXISTS 'mpaz_app'@'%' IDENTIFIED BY '${APP_DB_PASSWORD}';
GRANT SELECT, INSERT, UPDATE, DELETE ON mpaz.* TO 'mpaz_app'@'%';
FLUSH PRIVILEGES;
EOF
