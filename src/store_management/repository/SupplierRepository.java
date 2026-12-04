package store_management.repository;

import store_management.domain.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class SupplierRepository {
    public ArrayList<Supplier> selectAll() {
        ArrayList<Supplier> supplierList = new ArrayList<Supplier>();
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select supplier_id, supplier_name, manager, phone from supplier order by supplier_id";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            rs = pstmt.executeQuery();
            Supplier supplier = null;
            while (rs.next()) {
                supplier = new Supplier();
                supplier.setSupplierId(rs.getString("supplier_id"));
                supplier.setSupplierName(rs.getString("supplier_name"));
                supplier.setManager(rs.getString("manager"));
                supplier.setPhone(rs.getString("phone"));
                supplierList.add(supplier);
            }
        } catch (SQLException e) {
            System.out.println("거래처 조회 실패: " + e.getMessage());
        } finally {
            JDBCConnector.close(con, pstmt, rs);
        }

        return supplierList;
    }

    public boolean insert(Supplier supplier) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "insert into supplier(supplier_id, supplier_name, manager, phone) values(?, ?, ?, ?)";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, supplier.getSupplierId());
            pstmt.setString(2, supplier.getSupplierName());
            pstmt.setString(3, supplier.getManager());
            pstmt.setString(4, supplier.getPhone());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("거래처 등록 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }

    public boolean update(Supplier supplier) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "update supplier set supplier_name = ?, manager = ?, phone = ? where supplier_id = ?";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, supplier.getSupplierName());
            pstmt.setString(2, supplier.getManager());
            pstmt.setString(3, supplier.getPhone());
            pstmt.setString(4, supplier.getSupplierId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("거래처 수정 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }

    public boolean delete(String supplierId) {
        Connection con = null;
        PreparedStatement pstmt = null;

        String sql = "delete from supplier where supplier_id = ?";
        try {
            con = JDBCConnector.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, supplierId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("거래처 삭제 실패: " + e.getMessage());
            return false;
        } finally {
            JDBCConnector.close(con, pstmt, null);
        }
    }
}
