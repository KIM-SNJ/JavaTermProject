package store_management.repository;

import store_management.domain.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CategoryRepository {
    public ArrayList<Category> selectAll() {
        ArrayList<Category> categoryList = new ArrayList<Category>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select category_id, category_name from category order by category_id";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            Category category = null;
            while (rs.next()) {
                category = new Category();
                category.setCategoryId(rs.getString("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                categoryList.add(category);
            }
        } catch (SQLException e) {
            System.out.println("분류 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return categoryList;
    }
}
