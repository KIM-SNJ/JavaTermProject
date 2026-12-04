package store_management.repository;

import store_management.domain.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProductRepository {
    private static final String SELECT_SQL =
            "select product_id, product_name, price, stock, min_stock, " +
            "p.category_id, category_name, p.supplier_id, supplier_name " +
            "from product p, category c, supplier s " +
            "where p.category_id = c.category_id and p.supplier_id = s.supplier_id ";

    public ArrayList<Product> select(String searchWord, int selectedIndex) {
        ArrayList<Product> productList = new ArrayList<Product>();
        String[] columnName = {"product_name", "category_name", "supplier_name"};
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = SELECT_SQL + "and " + columnName[selectedIndex] + " like ? order by product_id";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, "%" + searchWord + "%");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                productList.add(makeProduct(rs));
            }
        } catch (SQLException e) {
            System.out.println("상품 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return productList;
    }

    public ArrayList<Product> selectAll() {
        return select("", 0);
    }

    public ArrayList<Product> selectLowStock() {
        ArrayList<Product> productList = new ArrayList<Product>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = SELECT_SQL + "and stock <= min_stock order by product_id";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                productList.add(makeProduct(rs));
            }
        } catch (SQLException e) {
            System.out.println("부족 재고 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return productList;
    }

    public int selectStock(String productId) {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int stock = -1;

        String sql = "select stock from product where product_id = ?";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, productId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stock = rs.getInt("stock");
            }
        } catch (SQLException e) {
            System.out.println("재고 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return stock;
    }

    public boolean insert(Product product) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "insert into product(product_id, product_name, price, stock, min_stock, category_id, supplier_id) " +
                "values(?, ?, ?, 0, ?, ?, ?)";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, product.getProductId());
            pstmt.setString(2, product.getProductName());
            pstmt.setInt(3, product.getPrice());
            pstmt.setInt(4, product.getMinStock());
            pstmt.setString(5, product.getCategoryId());
            pstmt.setString(6, product.getSupplierId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("상품 등록 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }

    public boolean update(Product product) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "update product set product_name = ?, price = ?, min_stock = ?, category_id = ?, supplier_id = ? " +
                "where product_id = ?";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, product.getProductName());
            pstmt.setInt(2, product.getPrice());
            pstmt.setInt(3, product.getMinStock());
            pstmt.setString(4, product.getCategoryId());
            pstmt.setString(5, product.getSupplierId());
            pstmt.setString(6, product.getProductId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("상품 수정 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }

    public boolean delete(String productId) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "delete from product where product_id = ?";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, productId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("상품 삭제 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }

    private Product makeProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getString("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setPrice(rs.getInt("price"));
        product.setStock(rs.getInt("stock"));
        product.setMinStock(rs.getInt("min_stock"));
        product.setCategoryId(rs.getString("category_id"));
        product.setCategoryName(rs.getString("category_name"));
        product.setSupplierId(rs.getString("supplier_id"));
        product.setSupplierName(rs.getString("supplier_name"));
        return product;
    }
}
