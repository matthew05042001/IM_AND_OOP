import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDAO {
    public boolean registerStudent(int studentId, int courseId) {
        // prevent duplicate registration
        String check = "SELECT 1 FROM registrations WHERE student_id=? AND course_id=?";
        String insert = "INSERT INTO registrations (student_id, course_id, reg_date) VALUES (?, ?, CURDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(check)) {
            psCheck.setInt(1, studentId);
            psCheck.setInt(2, courseId);
            ResultSet rs = psCheck.executeQuery();
            if (rs.next()) return false; // already registered

            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                ps.executeUpdate();
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean dropStudent(int studentId, int courseId) {
        String sql = "DELETE FROM registrations WHERE student_id=? AND course_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<Course> getCoursesByStudent(int studentId) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.course_id, c.code, c.title, c.units, p.professor_id, p.name, p.department " +
                     "FROM registrations r JOIN courses c ON r.course_id=c.course_id " +
                     "LEFT JOIN professors p ON c.professor_id=p.professor_id " +
                     "WHERE r.student_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Professor prof = null;
                if (rs.getInt("professor_id") != 0) {
                    prof = new Professor(rs.getInt("professor_id"), 0, rs.getString("name"), rs.getString("department"));
                }
                Course c = new Course(rs.getInt("course_id"), rs.getString("code"),
                                      rs.getString("title"), rs.getInt("units"), prof);
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Student> getStudentsByCourse(int courseId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.user_id, s.name, s.year_level FROM registrations r JOIN students s ON r.student_id=s.student_id WHERE r.course_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Student(rs.getInt("student_id"), rs.getInt("user_id"),
                                     rs.getString("name"), rs.getInt("year_level")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
