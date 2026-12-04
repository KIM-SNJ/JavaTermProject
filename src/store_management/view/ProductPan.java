package store_management.view;

import store_management.domain.Category;
import store_management.domain.Product;
import store_management.domain.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ProductPan extends JPanel {
    JTextField fieldSearch = new JTextField(20);
    String[] comboStr = {"상품명", "분류명", "거래처명"};
    JComboBox<String> comboSearch = new JComboBox<String>(comboStr);
    JButton btnSearch = new JButton("검색");

    String[] tableHeader = {"상품코드", "상품명", "분류", "거래처", "판매가", "재고수량", "적정재고"};
    DefaultTableModel model;
    JTable table;

    JTextField fieldId = new JTextField();
    JTextField fieldName = new JTextField();
    JTextField fieldPrice = new JTextField();
    JTextField fieldMinStock = new JTextField();
    JComboBox<Category> comboCategory = new JComboBox<Category>();
    JComboBox<Supplier> comboSupplier = new JComboBox<Supplier>();

    JButton btnInsert = new JButton("등록");
    JButton btnUpdate = new JButton("수정");
    JButton btnDelete = new JButton("삭제");
    JButton btnClear = new JButton("초기화");

    ArrayList<Product> productList = new ArrayList<Product>();

    public ProductPan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panN = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panN.add(new JLabel("검색어: "));
        panN.add(fieldSearch);
        panN.add(comboSearch);
        panN.add(btnSearch);
        add("North", panN);

        model = new DefaultTableModel(tableHeader, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add("Center", new JScrollPane(table));

        JPanel panForm = new JPanel(new GridLayout(2, 6, 8, 6));
        panForm.add(new JLabel("상품코드"));
        panForm.add(fieldId);
        panForm.add(new JLabel("상품명"));
        panForm.add(fieldName);
        panForm.add(new JLabel("판매가"));
        panForm.add(fieldPrice);
        panForm.add(new JLabel("적정재고"));
        panForm.add(fieldMinStock);
        panForm.add(new JLabel("분류"));
        panForm.add(comboCategory);
        panForm.add(new JLabel("거래처"));
        panForm.add(comboSupplier);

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

    public void showList(ArrayList<Product> productList) {
        this.productList = productList;
        model.setRowCount(0);
        for (Product product : productList) {
            Object[] row = {
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategoryName(),
                    product.getSupplierName(),
                    String.format("%,d", product.getPrice()),
                    product.getStock(),
                    product.getMinStock()
            };
            model.addRow(row);
        }
    }

    public void setCategories(ArrayList<Category> categoryList) {
        comboCategory.removeAllItems();
        for (Category category : categoryList) {
            comboCategory.addItem(category);
        }
    }

    public void setSuppliers(ArrayList<Supplier> supplierList) {
        comboSupplier.removeAllItems();
        for (Supplier supplier : supplierList) {
            comboSupplier.addItem(supplier);
        }
    }

    public Product getSelectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= productList.size()) {
            return null;
        }
        return productList.get(row);
    }

    public void setInput(Product product) {
        fieldId.setText(product.getProductId());
        fieldName.setText(product.getProductName());
        fieldPrice.setText(product.getPrice() + "");
        fieldMinStock.setText(product.getMinStock() + "");
        for (int i = 0; i < comboCategory.getItemCount(); i++) {
            if (comboCategory.getItemAt(i).getCategoryId().equals(product.getCategoryId())) {
                comboCategory.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < comboSupplier.getItemCount(); i++) {
            if (comboSupplier.getItemAt(i).getSupplierId().equals(product.getSupplierId())) {
                comboSupplier.setSelectedIndex(i);
            }
        }
    }

    public void clearInput() {
        fieldId.setText("");
        fieldName.setText("");
        fieldPrice.setText("");
        fieldMinStock.setText("");
        table.clearSelection();
    }

    public String getSearchWord() {
        return fieldSearch.getText().trim();
    }

    public int getSearchIndex() {
        return comboSearch.getSelectedIndex();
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

    public JTextField getFieldPrice() {
        return fieldPrice;
    }

    public JTextField getFieldMinStock() {
        return fieldMinStock;
    }

    public Category getSelectedCategory() {
        return (Category) comboCategory.getSelectedItem();
    }

    public Supplier getSelectedSupplier() {
        return (Supplier) comboSupplier.getSelectedItem();
    }

    public JButton getBtnSearch() {
        return btnSearch;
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
