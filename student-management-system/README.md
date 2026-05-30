# Student Record Management System
**JavaFX + JDBC + PostgreSQL CRUD Application**

---

## Project Structure
```
student-management-system/
├── pom.xml                          ← Maven build file
├── setup.sql                        ← PostgreSQL database setup script
└── src/
    └── main/
        ├── java/
        │   └── com/student/
        │       ├── YearLevel.java   ← Enum for year level ChoiceBox
        │       ├── Student.java     ← Model class with JavaFX properties
        │       ├── DBConnection.java← JDBC connection utility
        │       ├── Controller.java  ← FXML controller with CRUD logic
        │       └── MainApp.java     ← Application entry point
        └── resources/
            └── main.fxml            ← GUI layout (SceneBuilder compatible)
```

---

## Prerequisites
| Tool            | Version       |
|-----------------|---------------|
| JDK             | 17 or higher  |
| Maven           | 3.8+          |
| PostgreSQL      | 13+           |
| IntelliJ / Eclipse / VS Code | any |

---

## Step 1 – Database Setup

Open **pgAdmin** or a **psql** terminal and run:

```sql
-- Create database
CREATE DATABASE studentdb;

-- Connect to it
\c studentdb

-- Create students table
CREATE TABLE IF NOT EXISTS students (
    id         SERIAL       PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    course     VARCHAR(50)  NOT NULL,
    year_level VARCHAR(20)  NOT NULL
);
```

Or simply run the provided script:
```bash
psql -U postgres -f setup.sql
```

---

## Step 2 – Configure the Database Password

Open `src/main/java/com/student/DBConnection.java` and update:

```java
private static final String PASSWORD = "your_password"; // ← change this
```

Replace `your_password` with your actual PostgreSQL password.

---

## Step 3 – Run the Application

Using Maven from the project root:

```bash
mvn javafx:run
```

Or in IntelliJ IDEA:
1. Open the project as a Maven project.
2. Let IntelliJ download dependencies automatically.
3. Right-click `MainApp.java` → **Run 'MainApp.main()'**

---

## Features
| Feature | Description |
|---------|-------------|
| **Add** | Inserts a new student record into the database |
| **Update** | Updates the selected record |
| **Delete** | Deletes the selected record (with confirmation dialog) |
| **Clear** | Resets all input fields |
| **Auto-load** | All records are loaded into the TableView on startup |
| **Row click** | Clicking a row auto-fills the input fields |
| **Validation** | Empty-field validation on Add and Update |

---

## Notes on `year_level` Column Type

The document's Part 1 defines `year_level INT`, but the application code stores
the enum's human-readable string values (e.g., `"1st Year"`).  
This project uses `year_level VARCHAR(20)` to match the actual application behaviour.

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `Connection refused` | Ensure PostgreSQL is running on port 5432 |
| `password authentication failed` | Check the password in `DBConnection.java` |
| `relation "students" does not exist` | Run `setup.sql` first |
| JavaFX not found | Ensure you're using `mvn javafx:run`, not `java MainApp` |
