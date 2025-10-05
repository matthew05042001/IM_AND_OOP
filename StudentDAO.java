import java.sql.*;

public class StudentDAO {
    public Student findByUserId(int userId) {
        String sql = "SELECT student_id, user_id, name, year_level FROM students WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Student(rs.getInt("student_id"), rs.getInt("user_id"),
                                   rs.getString("name"), rs.getInt("year_level"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
