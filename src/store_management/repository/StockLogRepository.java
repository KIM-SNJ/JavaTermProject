package store_management.repository;

import store_management.domain.StockLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StockLogRepository {
    public ArrayList<StockLog> selectAll() {
        ArrayList<StockLog> logList = new ArrayList<StockLog>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select log_id, l.product_id, product_name, log_type, quantity, log_date " +
                "from stock_log l, product p " +
                "where l.product_id = p.product_id " +
                "order by log_id desc";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            StockLog log = null;
            while (rs.next()) {
                log = new StockLog();
                log.setLogId(rs.getInt("log_id"));
                log.setProductId(rs.getString("product_id"));
                log.setProductName(rs.getString("product_name"));
                log.setLogType(rs.getString("log_type"));
                log.setQuantity(rs.getInt("quantity"));
                log.setLogDate(rs.getDate("log_date"));
                logList.add(log);
            }
        } catch (SQLException e) {
            System.out.println("입출고 내역 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return logList;
    }

    public boolean insert(StockLog log) {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = JDBCConnector.getConnection();

            pstmt = con.prepareStatement("select max(log_id) from stock_log");
            rs = pstmt.executeQuery();
            int logId = 1;
            if (rs.next()) {
                logId = rs.getInt(1) + 1;
            }
            rs.close();
            pstmt.close();

            pstmt = con.prepareStatement("insert into stock_log(log_id, product_id, log_type, quantity, log_date) values(?, ?, ?, ?, ?)");
            pstmt.setInt(1, logId);
            pstmt.setString(2, log.getProductId());
            pstmt.setString(3, log.getLogType());
            pstmt.setInt(4, log.getQuantity());
            pstmt.setDate(5, log.getLogDate());
            pstmt.executeUpdate();
            pstmt.close();

            int change = log.getQuantity();
            if (log.getLogType().equals("폐기")) {
                change = -change;
            }
            pstmt = con.prepareStatement("update product set stock = stock + ? where product_id = ?");
            pstmt.setInt(1, change);
            pstmt.setString(2, log.getProductId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("입출고 등록 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }
    }
}
