package store_management.view;

import store_management.domain.Product;
import store_management.domain.StockLog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StockLogPan extends JPanel {
    JComboBox<Product> comboProduct = new JComboBox<Product>();
    String[] typeStr = {"입고", "폐기"};
    JComboBox<String> comboType = new JComboBox<String>(typeStr);
    JTextField fieldQuantity = new JTextField(5);
    JButton btnAdd = new JButton("등록");

    String[] tableHeader = {"내역번호", "처리일자", "상품명", "구분", "수량"};
    DefaultTableModel model;
    JTable table;

    public StockLogPan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panN = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panN.add(new JLabel("상품: "));
        panN.add(comboProduct);
        panN.add(new JLabel("  구분: "));
        panN.add(comboType);
        panN.add(new JLabel("  수량: "));
        panN.add(fieldQuantity);
        panN.add(btnAdd);
        add("North", panN);

        model = new DefaultTableModel(tableHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        add("Center", new JScrollPane(table));
    }

    public void setProducts(ArrayList<Product> productList) {
        comboProduct.removeAllItems();
        for (Product product : productList) {
            comboProduct.addItem(product);
        }
    }

    public void showList(ArrayList<StockLog> logList) {
        model.setRowCount(0);
        for (StockLog log : logList) {
            Object[] row = {
                    log.getLogId(),
                    log.getLogDate(),
                    log.getProductName(),
                    log.getLogType(),
                    log.getQuantity()
            };
            model.addRow(row);
        }
    }

    public Product getSelectedProduct() {
        return (Product) comboProduct.getSelectedItem();
    }

    public String getLogType() {
        return (String) comboType.getSelectedItem();
    }

    public JTextField getFieldQuantity() {
        return fieldQuantity;
    }

    public JButton getBtnAdd() {
        return btnAdd;
    }
}
