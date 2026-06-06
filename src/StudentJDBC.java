import java.sql.*;
import java.util.Scanner;

/**
 * WEEK 8 – JDBC-Based Student Database Management System
 * Connects to a MySQL database and manages student records.
 *
 * Features:
 *   1. Add a new student
 *   2. View all students
 *   3. Search student by ID
 *   4. Delete a student
 *   5. Exit
 */
public class StudentJDBC {

    // ── Database connection details ──────────────────────────────────────────
    static final String URL  = "jdbc:mysql://localhost:3306/college";
    static final String USER = "root";
    static final String PASS = "password";   // ← change to your MySQL password

    // ── ANSI colour helpers (work in most terminals) ─────────────────────────
    static final String RESET  = "\u001B[0m";
    static final String CYAN   = "\u001B[36m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String RED    = "\u001B[31m";
    static final String BOLD   = "\u001B[1m";

    // ────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        System.out.println(CYAN + BOLD);
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   WEEK 8 – Student Database (JDBC)       ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println(RESET);

        // Load MySQL JDBC driver (explicit for older JDKs)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(RED + "MySQL Driver not found. Place mysql-connector-j-*.jar in lib/ and classpath." + RESET);
            return;
        }

        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc   = new Scanner(System.in)) {

            System.out.println(GREEN + "✔  Connected to database: college" + RESET);
            ensureTableExists(con);

            boolean running = true;
            while (running) {
                printMenu();
                System.out.print("Your choice: ");
                int choice;
                try {
                    choice = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println(RED + "Please enter a valid number." + RESET);
                    continue;
                }

                switch (choice) {
                    case 1 -> addStudent(con, sc);
                    case 2 -> viewStudents(con);
                    case 3 -> searchStudent(con, sc);
                    case 4 -> deleteStudent(con, sc);
                    case 5 -> {
                        running = false;
                        System.out.println(YELLOW + "\nGoodbye! Connection closed." + RESET);
                    }
                    default -> System.out.println(RED + "Invalid option. Try 1-5." + RESET);
                }
            }

        } catch (SQLException e) {
            System.out.println(RED + "Database error: " + e.getMessage() + RESET);
            System.out.println("Check URL / USER / PASS in StudentJDBC.java and ensure MySQL is running.");
        }
    }

    // ── Menu ─────────────────────────────────────────────────────────────────
    static void printMenu() {
        System.out.println(CYAN + "\n┌─────────────────────────┐");
        System.out.println("│  1. Add Student          │");
        System.out.println("│  2. View All Students    │");
        System.out.println("│  3. Search by ID         │");
        System.out.println("│  4. Delete Student       │");
        System.out.println("│  5. Exit                 │");
        System.out.println("└─────────────────────────┘" + RESET);
    }

    // ── 1. Add student ───────────────────────────────────────────────────────
    static void addStudent(Connection con, Scanner sc) throws SQLException {
        System.out.println(BOLD + "\n── Add New Student ──" + RESET);

        int id;
        while (true) {
            System.out.print("Student ID (integer): ");
            try {
                id = Integer.parseInt(sc.nextLine().trim());
                break;
            } catch (NumberFormatException e) {
                System.out.println(RED + "ID must be a whole number. Try again." + RESET);
            }
        }

        System.out.print("Name      : ");
        String name = sc.nextLine().trim();
        System.out.print("Course    : ");
        String course = sc.nextLine().trim();

        String sql = "INSERT INTO student (id, name, course) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, course);
            ps.executeUpdate();
            System.out.println(GREEN + "✔  Student added successfully!" + RESET);
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(RED + "✘  ID " + id + " already exists. Use a different ID." + RESET);
        }
    }

    // ── 2. View all students ─────────────────────────────────────────────────
    static void viewStudents(Connection con) throws SQLException {
        System.out.println(BOLD + "\n── All Students ──" + RESET);

        String sql = "SELECT * FROM student ORDER BY id";
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.printf("%-6s %-25s %-20s%n", "ID", "Name", "Course");
            System.out.println("─".repeat(55));

            int count = 0;
            while (rs.next()) {
                System.out.printf("%-6d %-25s %-20s%n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("course"));
                count++;
            }

            if (count == 0) {
                System.out.println("No student records found.");
            } else {
                System.out.println("─".repeat(55));
                System.out.println("Total records: " + count);
            }
        }
    }

    // ── 3. Search by ID ──────────────────────────────────────────────────────
    static void searchStudent(Connection con, Scanner sc) throws SQLException {
        System.out.print("\nEnter Student ID to search: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(RED + "Invalid ID." + RESET);
            return;
        }

        String sql = "SELECT * FROM student WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println(GREEN);
                    System.out.println("  ID     : " + rs.getInt("id"));
                    System.out.println("  Name   : " + rs.getString("name"));
                    System.out.println("  Course : " + rs.getString("course"));
                    System.out.print(RESET);
                } else {
                    System.out.println(RED + "No student found with ID " + id + RESET);
                }
            }
        }
    }

    // ── 4. Delete student ────────────────────────────────────────────────────
    static void deleteStudent(Connection con, Scanner sc) throws SQLException {
        System.out.print("\nEnter Student ID to delete: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println(RED + "Invalid ID." + RESET);
            return;
        }

        String sql = "DELETE FROM student WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(GREEN + "✔  Student with ID " + id + " deleted." + RESET);
            } else {
                System.out.println(RED + "No student found with ID " + id + RESET);
            }
        }
    }

    // ── Auto-create table if it doesn't exist ────────────────────────────────
    static void ensureTableExists(Connection con) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS student (
                id     INT PRIMARY KEY,
                name   VARCHAR(50)  NOT NULL,
                course VARCHAR(50)  NOT NULL
            )
            """;
        try (Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }
}
