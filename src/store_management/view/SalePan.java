package store_management.view;

import store_management.domain.Product;
import store_management.domain.SaleDetail;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SalePan extends JPanel {
    JComboBox<Product> comboProduct = new JComboBox<Product>();
    JTextField fieldQuantity = new JTextField(5);
    JButton btnAdd = new JButton("담기");

    String[] tableHeader = {"상품코드", "상품명", "판매단가", "수량", "금액"};
    DefaultTableModel model;
    JTable table;

    JLabel lblTotal = new JLabel("총금액: 0원");
    String[] payStr = {"카드", "현금"};
    JComboBox<String> comboPay = new JComboBox<String>(payStr);
    JButton btnRemove = new JButton("선택 빼기");
    JButton btnSell = new JButton("판매 완료");

    ArrayList<SaleDetail> cartList = new ArrayList<SaleDetail>();

    public SalePan() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panN = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panN.add(new JLabel("상품: "));
        panN.add(comboProduct);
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add("Center", new JScrollPane(table));

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));

        JPanel panBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panBtn.add(new JLabel("결제수단: "));
        panBtn.add(comboPay);
        panBtn.add(btnRemove);
        panBtn.add(btnSell);

        JPanel panS = new JPanel(new BorderLayout());
        panS.add("West", lblTotal);
        panS.add("East", panBtn);
        add("South", panS);
    }

    public void setProducts(ArrayList<Product> productList) {
        comboProduct.removeAllItems();
        for (Product product : productList) {
            comboProduct.addItem(product);
        }
    }

    public void addItem(Product product, int quantity) {
        for (SaleDetail detail : cartList) {
            if (detail.getProductId().equals(product.getProductId())) {
                detail.setQuantity(detail.getQuantity() + quantity);
                showCart();
                return;
            }
        }
        SaleDetail detail = new SaleDetail();
        detail.setProductId(product.getProductId());
        detail.setProductName(product.getProductName());
        detail.setSalePrice(product.getPrice());
        detail.setQuantity(quantity);
        cartList.add(detail);
        showCart();
    }

    public boolean removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= cartList.size()) {
            return false;
        }
        cartList.remove(row);
        showCart();
        return true;
    }

    public void clearCart() {
        cartList.clear();
        fieldQuantity.setText("");
        showCart();
    }

    public int getCartQuantity(String productId) {
        for (SaleDetail detail : cartList) {
            if (detail.getProductId().equals(productId)) {
                return detail.getQuantity();
            }
        }
        return 0;
    }

    public int getTotalPrice() {
        int total = 0;
        for (SaleDetail detail : cartList) {
            total += detail.getAmount();
        }
        return total;
    }

    private void showCart() {
        model.setRowCount(0);
        for (SaleDetail detail : cartList) {
            Object[] row = {
                    detail.getProductId(),
                    detail.getProductName(),
                    String.format("%,d", detail.getSalePrice()),
                    detail.getQuantity(),
                    String.format("%,d", detail.getAmount())
            };
            model.addRow(row);
        }
        lblTotal.setText("총금액: " + String.format("%,d", getTotalPrice()) + "원");
    }

    public ArrayList<SaleDetail> getCartList() {
        return cartList;
    }

    public Product getSelectedProduct() {
        return (Product) comboProduct.getSelectedItem();
    }

    public JTextField getFieldQuantity() {
        return fieldQuantity;
    }

    public String getPayType() {
        return (String) comboPay.getSelectedItem();
    }

    public JButton getBtnAdd() {
        return btnAdd;
    }

    public JButton getBtnRemove() {
        return btnRemove;
    }

    public JButton getBtnSell() {
        return btnSell;
    }
}
