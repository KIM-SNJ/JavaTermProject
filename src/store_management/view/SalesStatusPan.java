package store_management.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SalesStatusPan extends JPanel {
    String[] modeStr = {"일자별", "상품별"};
    JComboBox<String> comboMode = new JComboBox<String>(modeStr);
    JButton btnSearch = new JButton("조회");

    String[] dailyHeader = {"판매일자", "판매건수", "매출합계"};
    String[] productHeader = {"상품명", "판매수량", "매출합계"};
    DefaultTableModel model;
    JTable table;

    JLabel lblTotal = new JLabel("전체 매출 합계: 0원");

    public SalesStatusPan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panN = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panN.add(new JLabel("보기 방식: "));
        panN.add(comboMode);
        panN.add(btnSearch);
        add("North", panN);

        model = new DefaultTableModel(dailyHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        add("Center", new JScrollPane(table));

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        add("South", lblTotal);
    }

    public void showList(ArrayList<Object[]> rowList) {
        if (isDailyMode()) {
            model.setColumnIdentifiers(dailyHeader);
        } else {
            model.setColumnIdentifiers(productHeader);
        }
        model.setRowCount(0);
        int total = 0;
        for (Object[] data : rowList) {
            int sales = (Integer) data[2];
            total += sales;
            Object[] row = {data[0], data[1], String.format("%,d", sales)};
            model.addRow(row);
        }
        lblTotal.setText("전체 매출 합계: " + String.format("%,d", total) + "원");
    }

    public boolean isDailyMode() {
        return comboMode.getSelectedIndex() == 0;
    }

    public JComboBox<String> getComboMode() {
        return comboMode;
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }
}
