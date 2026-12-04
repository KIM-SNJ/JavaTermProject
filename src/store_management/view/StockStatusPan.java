package store_management.view;

import store_management.domain.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StockStatusPan extends JPanel {
    JCheckBox checkLow = new JCheckBox("부족 재고만 보기");
    JButton btnRefresh = new JButton("새로고침");

    String[] tableHeader = {"상품코드", "상품명", "분류", "재고수량", "적정재고", "상태"};
    DefaultTableModel model;
    JTable table;

    public StockStatusPan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panN = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panN.add(checkLow);
        panN.add(btnRefresh);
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

    public void showList(ArrayList<Product> productList) {
        model.setRowCount(0);
        for (Product product : productList) {
            String status = "정상";
            if (product.isLowStock()) {
                status = "부족";
            }
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategoryName(),
                    product.getStock(),
                    product.getMinStock(),
                    status
            };
            model.addRow(row);
        }
    }

    public boolean isLowOnly() {
        return checkLow.isSelected();
    }

    public JCheckBox getCheckLow() {
        return checkLow;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }
}
