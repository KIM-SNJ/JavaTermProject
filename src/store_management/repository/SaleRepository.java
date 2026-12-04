package store_management.repository;

import store_management.domain.Sale;
import store_management.domain.SaleDetail;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SaleRepository {
    public boolean insert(Sale sale, ArrayList<SaleDetail> detailList) {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = JDBCConnector.getConnection();

            pstmt = con.prepareStatement("select max(sale_id) from sale");
            rs = pstmt.executeQuery();
            int saleId = 1;
            if (rs.next()) {
                saleId = rs.getInt(1) + 1;
            }
            rs.close();
            pstmt.close();

            pstmt = con.prepareStatement("insert into sale(sale_id, sale_date, pay_type, total_price) values(?, ?, ?, ?)");
            pstmt.setInt(1, saleId);
            pstmt.setDate(2, sale.getSaleDate());
            pstmt.setString(3, sale.getPayType());
            pstmt.setInt(4, sale.getTotalPrice());
            pstmt.executeUpdate();
            pstmt.close();

            for (SaleDetail detail : detailList) {
                pstmt = con.prepareStatement("insert into sale_detail(sale_id, product_id, quantity, sale_price) values(?, ?, ?, ?)");
                pstmt.setInt(1, saleId);
                pstmt.setString(2, detail.getProductId());
                pstmt.setInt(3, detail.getQuantity());
                pstmt.setInt(4, detail.getSalePrice());
                pstmt.executeUpdate();
                pstmt.close();

                pstmt = con.prepareStatement("update product set stock = stock - ? where product_id = ?");
                pstmt.setInt(1, detail.getQuantity());
                pstmt.setString(2, detail.getProductId());
                pstmt.executeUpdate();
                pstmt.close();
            }
            return true;
        } catch (SQLException e) {
            System.out.println("판매 등록 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }
    }

    public ArrayList<Object[]> selectDailySales() {
        ArrayList<Object[]> rowList = new ArrayList<Object[]>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select sale_date, count(*) sale_count, sum(total_price) total " +
                "from sale " +
                "group by sale_date " +
                "order by sale_date";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {rs.getDate("sale_date"), rs.getInt("sale_count"), rs.getInt("total")};
                rowList.add(row);
            }
        } catch (SQLException e) {
            System.out.println("일자별 매출 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return rowList;
    }

    public ArrayList<Object[]> selectProductSales() {
        ArrayList<Object[]> rowList = new ArrayList<Object[]>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select product_name, sum(quantity) total_quantity, sum(quantity * sale_price) total " +
                "from sale_detail d, product p " +
                "where d.product_id = p.product_id " +
                "group by product_name " +
                "order by total desc";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Object[] row = {rs.getString("product_name"), rs.getInt("total_quantity"), rs.getInt("total")};
                rowList.add(row);
            }
        } catch (SQLException e) {
            System.out.println("상품별 매출 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return rowList;
    }
}
