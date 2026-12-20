# CampusCare — Step-by-Step Installation Guide (Beginner-Friendly)

## Prerequisites
Your Mac already has:
- **Java 21** (OpenJDK Temurin)
- **Apache Maven 3.10+**
- **MySQL 8+/9+/26+**
- Optional: **MySQL Workbench**, **IntelliJ IDEA**, **Postman**

---

## Step 1: Start MySQL & Import the Database
1. Start MySQL (if not already running):
   ```bash
   brew services start mysql
   ```
2. Import the 25-table schema and sample data:
   ```bash
   cd /Users/apple/Downloads/CAMPUSCARE
   mysql -u root -p < database/schema.sql
   mysql -u root -p < database/sample_data.sql
   ```
   *(Or open both files in **MySQL Workbench** → click ⚡ Execute, `schema.sql` first, then `sample_data.sql`.)*

---

## Step 2: Configure Your MySQL Password
Set your MySQL password as an environment variable (keeps secrets out of Git!):
```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password_here
```
*(Or edit `backend/src/main/resources/application.properties` locally before running.)*

---

## Step 3: Run the Spring Boot Backend (+ Frontend Automatically!)
```bash
cd /Users/apple/Downloads/CAMPUSCARE/backend
mvn spring-boot:run
```
Wait until you see `Started CampusCareApplication` in the terminal.

---

## Step 4: Open CampusCare in Your Browser
Go to: **http://localhost:8080/**

Spring Boot automatically serves the entire `frontend/` folder at `http://localhost:8080/`, so all API calls work seamlessly on the same origin!

### Seeded Test Accounts
| Role | Email | Password | Portal |
|---|---|---|---|
| **Student** | `aarav.mehta@campuscare.edu` | `Student@123` | `/student/dashboard.html` |
| **Teacher** | `dr.sharma@campuscare.edu` | `Teacher@123` | `/teacher/dashboard.html` |
| **Admin** | `admin@campuscare.edu` | `Admin@123` | `/admin/dashboard.html` |

---

## Step 5: Test APIs in Postman
Import `CampusCare-Postman-Collection.json` into Postman, run **Auth → Login**, copy the `token`, and paste it into the collection's **Bearer Token** variable.

---

## Troubleshooting
| Issue | Fix |
|---|---|
| `Access denied for user 'root'` | Set the correct `DB_PASSWORD` env var or update `application.properties`. |
| `Schema-validation: missing table` | Re-run `database/schema.sql` against `campuscare`. |
| `Port 8080 already in use` | Run with `PORT=8081 mvn spring-boot:run`. |
| Maven download error | Ensure internet access is active for the first `mvn spring-boot:run` so Maven downloads Spring Boot & OpenPDF dependencies. |
