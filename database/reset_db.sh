#!/usr/bin/env bash
# reset_db.sh – wipes and recreates the alumni_portal schema from scratch.
# Usage: bash database/reset_db.sh
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo -n "MySQL root password: "
read -s DB_PASS
echo
export MYSQL_PWD="$DB_PASS"

MYSQL="mysql -u root"

echo "==> Creating database..."
$MYSQL < "$SCRIPT_DIR/00_create_database.sql"

echo "==> Dropping existing tables..."
$MYSQL alumni_portal < "$SCRIPT_DIR/drop_tables.sql"

echo "==> Creating tables..."
$MYSQL alumni_portal < "$SCRIPT_DIR/create_tables.sql"

echo "==> Applying alterations..."
$MYSQL alumni_portal < "$SCRIPT_DIR/alter_tables.sql"

echo "==> Inserting seed data..."
$MYSQL alumni_portal < "$SCRIPT_DIR/insert_data.sql"

echo "Done. Database alumni_portal has been reset."
