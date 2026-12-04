package store_management.view;

import store_management.domain.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SupplierPan extends JPanel {
    String[] tableHeader = {"거래처코드", "거래처명", "담당자", "전화번호"};
    DefaultTableModel model;
    JTable table;

    JTextField fieldId = new JTextField();
    JTextField fieldName = new JTextField();
    JTextField fieldManager = new JTextField();
    JTextField fieldPhone = new JTextField();

    JButton btnInsert = new JButton("등록");
    JButton btnUpdate = new JButton("수정");
    JButton btnDelete = new JButton("삭제");
    JButton btnClear = new JButton("초기화");

    ArrayList<Supplier> supplierList = new ArrayList<Supplier>();

    public SupplierPan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(tableHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add("Center", new JScrollPane(table));

        JPanel panForm = new JPanel(new GridLayout(2, 4, 8, 6));
        panForm.add(new JLabel("거래처코드"));
        panForm.add(fieldId);
        panForm.add(new JLabel("거래처명"));
        panForm.add(fieldName);
        panForm.add(new JLabel("담당자"));
        panForm.add(fieldManager);
        panForm.add(new JLabel("전화번호"));
        panForm.add(fieldPhone);

        JPanel panBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panBtn.add(btnInsert);
        panBtn.add(btnUpdate);
        panBtn.add(btnDelete);
        panBtn.add(btnClear);

        JPanel panS = new JPanel(new BorderLayout(0, 6));
        panS.add("Center", panForm);
        panS.add("South", panBtn);
        add("South", panS);
    }

    public void showList(ArrayList<Supplier> supplierList) {
        this.supplierList = supplierList;
        model.setRowCount(0);
        for (Supplier supplier : supplierList) {
            Object[] row = {
                    supplier.getSupplierId(),
                    supplier.getSupplierName(),
                    supplier.getManager(),
                    supplier.getPhone()
            };
            model.addRow(row);
        }
    }

    public Supplier getSelectedSupplier() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= supplierList.size()) {
            return null;
        }
        return supplierList.get(row);
    }

    public void setInput(Supplier supplier) {
        fieldId.setText(supplier.getSupplierId());
        fieldName.setText(supplier.getSupplierName());
        fieldManager.setText(supplier.getManager());
        fieldPhone.setText(supplier.getPhone());
    }

    public void clearInput() {
        fieldId.setText("");
        fieldName.setText("");
        fieldManager.setText("");
        fieldPhone.setText("");
        table.clearSelection();
    }

    public JTable getTable() {
        return table;
    }

    public JTextField getFieldId() {
        return fieldId;
    }

    public JTextField getFieldName() {
        return fieldName;
    }

    public JTextField getFieldManager() {
        return fieldManager;
    }

    public JTextField getFieldPhone() {
        return fieldPhone;
    }

    public JButton getBtnInsert() {
        return btnInsert;
    }

    public JButton getBtnUpdate() {
        return btnUpdate;
    }

    public JButton getBtnDelete() {
        return btnDelete;
    }

    public JButton getBtnClear() {
        return btnClear;
    }
}
