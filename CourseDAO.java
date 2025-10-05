import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.course_id, c.code, c.title, c.units, p.professor_id, p.name, p.department " +
                     "FROM courses c LEFT JOIN professors p ON c.professor_id = p.professor_id";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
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

    public void addCourse(String code, String title, int units, Integer professorId) throws SQLException {
        String sql = "INSERT INTO courses (code, title, units, professor_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, title);
            ps.setInt(3, units);
            if (professorId == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, professorId);
            ps.executeUpdate();
        }
    }

    public void updateCourse(int courseId, String code, String title, int units, Integer professorId) throws SQLException {
        String sql = "UPDATE courses SET code=?, title=?, units=?, professor_id=? WHERE course_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, title);
            ps.setInt(3, units);
            if (professorId == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, professorId);
            ps.setInt(5, courseId);
            ps.executeUpdate();
        }
    }

    public void deleteCourse(int courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.executeUpdate();
        }
    }

    public List<Course> getCoursesByProfessor(int professorId) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT course_id, code, title, units FROM courses WHERE professor_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, professorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Course c = new Course(rs.getInt("course_id"), rs.getString("code"), rs.getString("title"),
                                      rs.getInt("units"), null);
                list.add(c);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}

