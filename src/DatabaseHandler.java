import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    private static final String DB_URL = "jdbc:sqlite:C:/Users/DEVANSH RAGHUWANSHI/.gemini/antigravity/scratch/cognetix_projects/level2/project1_student/students.db";

    public DatabaseHandler() {
        // Initialize and setup the database tables
        connect();
    }

    public Connection connect() {
        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(DB_URL);
            createTable(conn);
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
        return conn;
    }

    private void createTable(Connection conn) {
        String sql = "CREATE TABLE IF NOT EXISTS students (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "roll_no TEXT UNIQUE NOT NULL," +
                     "name TEXT NOT NULL," +
                     "course TEXT NOT NULL," +
                     "marks INTEGER NOT NULL" +
                     ");";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Table creation failed: " + e.getMessage());
        }
    }

    public boolean insertStudent(Student s) {
        String sql = "INSERT INTO students (roll_no, name, course, marks) VALUES (?, ?, ?, ?)";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, s.getRollNo());
            pstmt.setString(2, s.getName());
            pstmt.setString(3, s.getCourse());
            pstmt.setInt(4, s.getMarks());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Insert failed: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStudent(Student s) {
        String sql = "UPDATE students SET roll_no = ?, name = ?, course = ?, marks = ? WHERE id = ?";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, s.getRollNo());
            pstmt.setString(2, s.getName());
            pstmt.setString(3, s.getCourse());
            pstmt.setInt(4, s.getMarks());
            pstmt.setInt(5, s.getId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Delete failed: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, roll_no, name, course, marks FROM students";
        try (Connection conn = this.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("id"),
                    rs.getString("roll_no"),
                    rs.getString("name"),
                    rs.getString("course"),
                    rs.getInt("marks")
                );
                list.add(s);
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch students: " + e.getMessage());
        }
        return list;
    }

    public boolean checkDuplicateRollNo(String rollNo, int excludeId) {
        String sql = "SELECT COUNT(*) FROM students WHERE roll_no = ? AND id != ?";
        try (Connection conn = this.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, rollNo);
            pstmt.setInt(2, excludeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Duplicate check failed: " + e.getMessage());
        }
        return false;
    }
}
