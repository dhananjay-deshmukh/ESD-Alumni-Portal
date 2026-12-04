# Academic ERP – Alumni Details Update

Mini-project for the Enterprise Software Development course (IIIT Bangalore).

## Prerequisites

| Tool | Version |
|------|---------|
| JDK | 17 |
| Node | >= 20 |
| MySQL | 8 (running in WSL) |

---

## 1. Database setup

```bash
# From the project root – run once to create and seed the database
bash database/reset_db.sh
```

The script prompts for the MySQL root password, creates the `alumni_portal`
database, then runs the SQL scripts in order:
`drop_tables.sql` → `create_tables.sql` → `alter_tables.sql` → `insert_data.sql`.

---

## 2. Backend

```bash
cd backend

# First run: set DB_PASSWORD to your MySQL root (or app-user) password
DB_PASSWORD=yourpassword ./mvnw spring-boot:run

# If your MySQL user has no password
./mvnw spring-boot:run
```

The server starts on **http://localhost:8080**.

Swagger UI: **http://localhost:8080/swagger-ui.html**

Health check: **http://localhost:8080/api/health**

---

## 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

The dev server starts on **http://localhost:5173**.

Copy `.env.example` to `.env` and fill in your values before adding the Google
OAuth2 client ID in a later module.

---

## Project layout

```
alumni-portal/
  backend/      Spring Boot 3.3.5 (Maven, Java 17)
  frontend/     React 19 + Vite 7
  database/     SQL scripts (00_create_database, create/alter/insert/drop)
  README.md
  .gitignore
```
