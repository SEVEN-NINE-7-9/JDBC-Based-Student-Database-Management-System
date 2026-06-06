# Week 8 – JDBC-Based Student Database Management System

To build a Java application that connects to a database and performs:

Insert student records

View student records

Introduces JDBC, SQL integration, and persistence.

## Project Structure

```
StudentJDBC/
├── src/
│   └── StudentJDBC.java       ← Main Java source file
├── sql/
│   └── setup.sql              ← MySQL database & table creation script
├── lib/
│   └── (place mysql-connector-j-*.jar here)
├── out/                       ← Compiled .class files (auto-created)
└── README.md
```

---

## Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 8 or higher | https://www.oracle.com/java/technologies/downloads/ |
| MySQL Server | 5.7 or 8.x | https://dev.mysql.com/downloads/mysql/ |
| MySQL Connector/J | 8.x | https://dev.mysql.com/downloads/connector/j/ |

---

## Step-by-Step Setup

### Step 1 – Download MySQL Connector/J
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select **Platform Independent → ZIP Archive**
3. Extract and copy `mysql-connector-j-x.x.x.jar` into the **`lib/`** folder of this project.

### Step 2 – Set Up the Database
Open a terminal / MySQL Workbench and run:

```bash
mysql -u root -p < sql/setup.sql
```

Or paste the contents of `sql/setup.sql` into MySQL Workbench and execute.

This creates:
- Database: `college`
- Table: `student (id INT PK, name VARCHAR(50), course VARCHAR(50))`
- 5 sample rows (optional seed data)

### Step 3 – Configure Credentials
Open `src/StudentJDBC.java` and update lines 20-22:

```java
static final String URL  = "jdbc:mysql://localhost:3306/college";
static final String USER = "root";        // ← your MySQL username
static final String PASS = "password";    // ← your MySQL password
```

### Step 4 – Compile & Run

**Manual (any OS):**
```bash
# Compile
javac -cp lib/mysql-connector-j-*.jar -d out src/StudentJDBC.java

# Run (Windows)
java -cp "out;lib/mysql-connector-j-*.jar" StudentJDBC

# Run (Linux/macOS)
java -cp "out:lib/mysql-connector-j-*.jar" StudentJDBC
```

---

## Features

| Option | Description |
|--------|-------------|
| 1 | Add a new student (ID, Name, Course) |
| 2 | View all students in a formatted table |
| 3 | Search for a student by ID |
| 4 | Delete a student by ID |
| 5 | Exit the application |

---

## Sample Output

```
╔══════════════════════════════════════════╗
║   WEEK 8 – Student Database (JDBC)       ║
╚══════════════════════════════════════════╝

✔  Connected to database: college

┌─────────────────────────┐
│  1. Add Student          │
│  2. View All Students    │
│  3. Search by ID         │
│  4. Delete Student       │
│  5. Exit                 │
└─────────────────────────┘
Your choice: 2

── All Students ──
ID     Name                      Course              
───────────────────────────────────────────────────────
101    Aarav Sharma              Computer Science    
102    Priya Patel               Information Technology
103    Rohit Mehta               Electronics         
Total records: 3
```

---

## JDBC Concepts Demonstrated

- `DriverManager.getConnection()` – Establishing a DB connection
- `PreparedStatement` – Safe parameterized INSERT / DELETE queries
- `Statement` + `ResultSet` – Fetching and iterating query results
- `SQLException` handling – Graceful error messages
- Auto-create table with `CREATE TABLE IF NOT EXISTS`
- try-with-resources for automatic connection/statement closing

---

## Troubleshooting

| Error | Fix |
|-------|-----|
| `Driver not found` | Ensure the `.jar` is in `lib/` and on the classpath |
| `Connection refused` | Start MySQL service; check port 3306 |
| `Access denied` | Verify username/password in `StudentJDBC.java` |
| `Unknown database` | Run `sql/setup.sql` first |
| `Duplicate entry` | Each student ID must be unique |
