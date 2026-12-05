# Academic ERP – Alumni Details Update

Mini-project for the Enterprise Software Development course (IIIT Bangalore).

Alumni log in with Google, then view and update their contact details, education records, and work history. An ADMIN role manages the organisation master list and searches all alumni.

---

## Prerequisites

| Tool   | Version  |
|--------|----------|
| JDK    | 17+      |
| Node   | >= 20    |
| MySQL  | 8        |
| Maven  | wrapper (`mvnw`) included |

---

## 1. Database setup

```bash
# From the project root – run once to create and seed the database
bash database/reset_db.sh
```

The script prompts for the MySQL root password, creates the `alumni_portal` database, then runs:
`drop_tables.sql` → `create_tables.sql` → `alter_tables.sql` → `insert_data.sql`.

---

## 2. Backend

### Environment file

Create `backend/.env` (never committed):

```
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
GOOGLE_CLIENT_ID=your_google_oauth2_client_id
```

`spring.config.import=optional:file:.env[.properties]` loads this automatically.

### Run

```bash
cd backend
./mvnw spring-boot:run
```

Or without a `.env` file, pass values inline:

```bash
DB_PASSWORD=yourpassword GOOGLE_CLIENT_ID=xxx ./mvnw spring-boot:run
```

The server starts on **http://localhost:8080**.

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/api/health

### Run tests

```bash
cd backend
DB_PASSWORD=yourpassword ./mvnw test
```

Tests run against the seeded MySQL database and roll back after each test (`@Transactional`).

---

## 3. Frontend

### Environment file

Create `frontend/.env` (never committed):

```
VITE_API_BASE_URL=http://localhost:8080
VITE_GOOGLE_CLIENT_ID=your_google_oauth2_client_id
```

### Run

```bash
cd frontend
npm install
npm run dev
```

The dev server starts on **http://localhost:5173**.

### Production build

```bash
npm run build
```

---

## Roles

| Role    | What they can do |
|---------|-----------------|
| `ALUMNI` | Log in with Google, view/edit their own contact info, education records, and work history. |
| `ADMIN`  | Search all alumni, view any alumni's full profile, manage the organisation master list. |

Role assignment is determined by the signed-in Google account's email address being present in the `alumni` or `admin_users` table.

---

## Project layout

```
alumni-portal/
  backend/      Spring Boot 3.3.5 (Maven, Java 17)
  frontend/     React 19 + Vite 7
  database/     SQL scripts (create/alter/insert/drop + reset_db.sh)
  README.md
```
