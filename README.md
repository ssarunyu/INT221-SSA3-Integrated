# ITBKK Task Board (INT221-SSA3-Integrated)

This is an archived third-year KMUTT university project, modernized to run fully self-contained on a local environment without depending on any external KMUTT infrastructure.

## Technology Stack
- **Backend:** Java 17, Spring Boot 3, Spring Data JPA, Spring Security, JWT, Spring Boot Actuator
- **Frontend:** Vue.js, TailwindCSS & DaisyUI (with custom Outfit-font Ocean Breeze redesign)
- **Proxy:** Nginx
- **Database:** MySQL 8 (dual-schema initialization setup)
- **SMTP Testing:** Mailpit

---

## Getting Started

### 1. Prerequisites
- [Docker](https://www.docker.com/) and Docker Compose installed.
- [Maven](https://maven.apache.org/) (for compiling the backend JAR locally).

### 2. Configuration Setup
1. Duplicate the `.env.example` file in the root folder and name it `.env` (this file is excluded from Git to prevent exposing credentials):
   ```bash
   cp .env.example .env
   ```
2. Review the settings in `.env`. By default, it contains functional local development credentials, database settings, and JWT configurations.

### 3. Build & Package Backend
Before running Docker Compose, you must build the backend JAR:
```bash
cd Backend
mvn clean package -DskipTests
cd ..
```

### 4. Boot the Containers
Run Docker Compose to build the containers and launch the services:
```bash
docker compose up --build -d
```

---

## Service Endpoints

Once the stack is running, you can access the following services from your host machine:

- **Web Application (Nginx Proxy):** [http://localhost](http://localhost) (accessible on standard port 80)
- **Mailpit Web UI (SMTP catcher):** [http://localhost:8025](http://localhost:8025) (accessible only on `127.0.0.1` for security)
- **MySQL Database Port:** Local port `3307` mapped to MySQL `3306` (`127.0.0.1:3307`).

---

## Test Credentials

We have pre-seeded three test identities inside the database schemas. All users share the same password:

- **Username:** `owner1` (Student / Board Owner)
- **Username:** `collab1` (Staff / Board Collaborator with WRITE access)
- **Username:** `lecturer1` (Lecturer / General User)
- **Password:** `password1`

---

## ⚠️ Important Database Note
The MySQL schema initialization script (`Database/script.sql`) runs **only during the first container startup on a clean, empty database volume**.

If you make modifications to the SQL schema, seed data, or want to trigger a clean database reset, you **must delete the existing MySQL volumes**:
```bash
docker compose down -v
```
Running `docker compose down -v` deletes the local database volume, ensuring the init scripts re-execute on the next `docker compose up`.
