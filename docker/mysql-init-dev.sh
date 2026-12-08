#!/bin/sh
set -eu

if [ "${APP_ENV:-production}" = "development" ]; then
    echo "APP_ENV=development detected — loading LearnSphere demo seed data..."
    mysql -u root -p"${MYSQL_ROOT_PASSWORD}" "${MYSQL_DATABASE}" < /opt/learnsphere/seed.sql
else
    echo "APP_ENV=${APP_ENV:-production} — skipping demo seed accounts."
fi
