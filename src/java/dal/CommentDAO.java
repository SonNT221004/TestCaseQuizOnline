package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CommentDAO extends DBContext {

    public int getCommentCountBySubjectId(int subject_id) {
        String sql = "SELECT COUNT(*) FROM Comment WHERE subject_id = ?";
        int count = 0;
        try {
            PreparedStatement st = connection.prepareStatement(sql);
            st.setInt(1, subject_id);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException ex) {
            System.out.println(ex);
        }
        return count;
    }
}
