import java.sql.*;

public class ProfessorDAO {
    public Professor findByUserId(int userId) {
        String sql = "SELECT professor_id, user_id, name, department FROM professors WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Professor(rs.getInt("professor_id"), rs.getInt("user_id"),
                                     rs.getString("name"), rs.getString("department"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
