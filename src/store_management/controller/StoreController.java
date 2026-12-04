package store_management.controller;

import store_management.domain.Category;
import store_management.domain.Product;
import store_management.domain.Sale;
import store_management.domain.SaleDetail;
import store_management.domain.StockLog;
import store_management.domain.Supplier;
import store_management.repository.CategoryRepository;
import store_management.repository.JDBCConnector;
import store_management.repository.ProductRepository;
import store_management.repository.SaleRepository;
import store_management.repository.StockLogRepository;
import store_management.repository.SupplierRepository;
import store_management.view.ProductPan;
import store_management.view.SalePan;
import store_management.view.SalesStatusPan;
import store_management.view.StockLogPan;
import store_management.view.StockStatusPan;
import store_management.view.SupplierPan;
import store_management.view.center.SetFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

public class StoreController extends JFrame {
    JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);

    CategoryRepository categoryRepository = new CategoryRepository();
    SupplierRepository supplierRepository = new SupplierRepository();
    ProductRepository productRepository = new ProductRepository();
    StockLogRepository stockLogRepository = new StockLogRepository();
    SaleRepository saleRepository = new SaleRepository();

    ProductPan productPan = new ProductPan();
    SupplierPan supplierPan = new SupplierPan();
    SalePan salePan = new SalePan();
    StockLogPan stockLogPan = new StockLogPan();
    StockStatusPan stockStatusPan = new StockStatusPan();
    SalesStatusPan salesStatusPan = new SalesStatusPan();

    public StoreController() {
        tabbedPane.add("상품 관리", productPan);
        tabbedPane.add("거래처 관리", supplierPan);
        tabbedPane.add("판매 등록", salePan);
        tabbedPane.add("입고·폐기 등록", stockLogPan);
        tabbedPane.add("재고 현황", stockStatusPan);
        tabbedPane.add("매출 현황", salesStatusPan);
        add(tabbedPane);

        addListeners();

        SetFrame.setFrame(this, "편의점 판매·재고 관리 시스템", 900, 660);

        if (JDBCConnector.isConnectable()) {
            refreshAll();
        } else {
            showMessage("DB에 연결할 수 없습니다. Oracle 실행 여부와 계정 정보를 확인하세요.");
        }
    }

    private void addListeners() {
        productPan.getBtnSearch().addActionListener(productListener);
        productPan.getBtnInsert().addActionListener(productListener);
        productPan.getBtnUpdate().addActionListener(productListener);
        productPan.getBtnDelete().addActionListener(productListener);
        productPan.getBtnClear().addActionListener(productListener);
        productPan.getTable().addMouseListener(productTableListener);

        supplierPan.getBtnInsert().addActionListener(supplierListener);
        supplierPan.getBtnUpdate().addActionListener(supplierListener);
        supplierPan.getBtnDelete().addActionListener(supplierListener);
        supplierPan.getBtnClear().addActionListener(supplierListener);
        supplierPan.getTable().addMouseListener(supplierTableListener);

        salePan.getBtnAdd().addActionListener(saleListener);
        salePan.getBtnRemove().addActionListener(saleListener);
        salePan.getBtnSell().addActionListener(saleListener);

        stockLogPan.getBtnAdd().addActionListener(stockLogListener);

        stockStatusPan.getCheckLow().addActionListener(stockStatusListener);
        stockStatusPan.getBtnRefresh().addActionListener(stockStatusListener);

        salesStatusPan.getComboMode().addActionListener(salesStatusListener);
        salesStatusPan.getBtnSearch().addActionListener(salesStatusListener);
    }

    private void refreshAll() {
        ArrayList<Category> categoryList = categoryRepository.selectAll();
        ArrayList<Supplier> supplierList = supplierRepository.selectAll();
        ArrayList<Product> productList = productRepository.selectAll();

        productPan.setCategories(categoryList);
        productPan.setSuppliers(supplierList);
        showProducts();

        supplierPan.showList(supplierList);

        salePan.setProducts(productList);

        stockLogPan.setProducts(productList);
        stockLogPan.showList(stockLogRepository.selectAll());

        showStockStatus();
        showSalesStatus();
    }

    ActionListener productListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == productPan.getBtnSearch()) {
                showProducts();
            } else if (source == productPan.getBtnInsert()) {
                insertProduct();
            } else if (source == productPan.getBtnUpdate()) {
                updateProduct();
            } else if (source == productPan.getBtnDelete()) {
                deleteProduct();
            } else if (source == productPan.getBtnClear()) {
                productPan.clearInput();
            }
        }
    };

    MouseListener productTableListener = new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            Product product = productPan.getSelectedProduct();
            if (product != null) {
                productPan.setInput(product);
            }
        }
    };

    private void showProducts() {
        productPan.showList(productRepository.select(productPan.getSearchWord(), productPan.getSearchIndex()));
    }

    private Product readProductInput() {
        String productId = productPan.getFieldId().getText().trim();
        String productName = productPan.getFieldName().getText().trim();
        if (productId.isEmpty() || productName.isEmpty()) {
            showMessage("상품코드와 상품명을 입력하세요.");
            return null;
        }
        if (productId.length() > 5) {
            showMessage("상품코드는 5자 이내로 입력하세요.");
            return null;
        }
        int price = toNumber(productPan.getFieldPrice().getText());
        int minStock = toNumber(productPan.getFieldMinStock().getText());
        if (price < 0 || minStock < 0) {
            showMessage("판매가와 적정재고는 0 이상의 숫자로 입력하세요.");
            return null;
        }
        Category category = productPan.getSelectedCategory();
        Supplier supplier = productPan.getSelectedSupplier();
        if (category == null || supplier == null) {
            showMessage("분류와 거래처를 선택하세요.");
            return null;
        }

        Product product = new Product();
        product.setProductId(productId);
        product.setProductName(productName);
        product.setPrice(price);
        product.setMinStock(minStock);
        product.setCategoryId(category.getCategoryId());
        product.setSupplierId(supplier.getSupplierId());
        return product;
    }

    private void insertProduct() {
        Product product = readProductInput();
        if (product == null) {
            return;
        }
        if (productRepository.insert(product)) {
            showMessage("상품이 등록되었습니다.");
            productPan.clearInput();
            refreshAll();
        } else {
            showMessage("등록에 실패했습니다. 상품코드가 이미 있거나 입력값이 너무 깁니다.");
        }
    }

    private void updateProduct() {
        Product product = readProductInput();
        if (product == null) {
            return;
        }
        if (productRepository.update(product)) {
            showMessage("상품이 수정되었습니다.");
            productPan.clearInput();
            refreshAll();
        } else {
            showMessage("수정에 실패했습니다. 상품코드가 없거나 입력값이 너무 깁니다.");
        }
    }

    private void deleteProduct() {
        String productId = productPan.getFieldId().getText().trim();
        if (productId.isEmpty()) {
            showMessage("삭제할 상품을 표에서 선택하세요.");
            return;
        }
        if (!confirm(productId + " 상품을 삭제하시겠습니까?")) {
            return;
        }
        if (productRepository.delete(productId)) {
            showMessage("상품이 삭제되었습니다.");
            productPan.clearInput();
            refreshAll();
        } else {
            showMessage("삭제할 수 없습니다. 판매 내역이나 입출고 내역이 있는 상품이거나 없는 상품코드입니다.");
        }
    }

    ActionListener supplierListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == supplierPan.getBtnInsert()) {
                insertSupplier();
            } else if (source == supplierPan.getBtnUpdate()) {
                updateSupplier();
            } else if (source == supplierPan.getBtnDelete()) {
                deleteSupplier();
            } else if (source == supplierPan.getBtnClear()) {
                supplierPan.clearInput();
            }
        }
    };

    MouseListener supplierTableListener = new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            Supplier supplier = supplierPan.getSelectedSupplier();
            if (supplier != null) {
                supplierPan.setInput(supplier);
            }
        }
    };

    private Supplier readSupplierInput() {
        String supplierId = supplierPan.getFieldId().getText().trim();
        String supplierName = supplierPan.getFieldName().getText().trim();
        if (supplierId.isEmpty() || supplierName.isEmpty()) {
            showMessage("거래처코드와 거래처명을 입력하세요.");
            return null;
        }
        if (supplierId.length() > 5) {
            showMessage("거래처코드는 5자 이내로 입력하세요.");
            return null;
        }

        Supplier supplier = new Supplier();
        supplier.setSupplierId(supplierId);
        supplier.setSupplierName(supplierName);
        supplier.setManager(supplierPan.getFieldManager().getText().trim());
        supplier.setPhone(supplierPan.getFieldPhone().getText().trim());
        return supplier;
    }

    private void insertSupplier() {
        Supplier supplier = readSupplierInput();
        if (supplier == null) {
            return;
        }
        if (supplierRepository.insert(supplier)) {
            showMessage("거래처가 등록되었습니다.");
            supplierPan.clearInput();
            refreshAll();
        } else {
            showMessage("등록에 실패했습니다. 거래처코드가 이미 있거나 입력값이 너무 깁니다.");
        }
    }

    private void updateSupplier() {
        Supplier supplier = readSupplierInput();
        if (supplier == null) {
            return;
        }
        if (supplierRepository.update(supplier)) {
            showMessage("거래처가 수정되었습니다.");
            supplierPan.clearInput();
            refreshAll();
        } else {
            showMessage("수정에 실패했습니다. 거래처코드가 없거나 입력값이 너무 깁니다.");
        }
    }

    private void deleteSupplier() {
        String supplierId = supplierPan.getFieldId().getText().trim();
        if (supplierId.isEmpty()) {
            showMessage("삭제할 거래처를 표에서 선택하세요.");
            return;
        }
        if (!confirm(supplierId + " 거래처를 삭제하시겠습니까?")) {
            return;
        }
        if (supplierRepository.delete(supplierId)) {
            showMessage("거래처가 삭제되었습니다.");
            supplierPan.clearInput();
            refreshAll();
        } else {
            showMessage("삭제할 수 없습니다. 납품 상품이 있는 거래처이거나 없는 거래처코드입니다.");
        }
    }

    ActionListener saleListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == salePan.getBtnAdd()) {
                addToCart();
            } else if (source == salePan.getBtnRemove()) {
                if (!salePan.removeSelected()) {
                    showMessage("뺄 상품을 표에서 선택하세요.");
                }
            } else if (source == salePan.getBtnSell()) {
                sell();
            }
        }
    };

    private void addToCart() {
        Product product = salePan.getSelectedProduct();
        if (product == null) {
            showMessage("상품을 선택하세요.");
            return;
        }
        int quantity = toNumber(salePan.getFieldQuantity().getText());
        if (quantity <= 0) {
            showMessage("수량은 1 이상의 숫자로 입력하세요.");
            return;
        }
        int stock = productRepository.selectStock(product.getProductId());
        int cartQuantity = salePan.getCartQuantity(product.getProductId());
        if (cartQuantity + quantity > stock) {
            showMessage("재고가 부족합니다. (현재 재고: " + stock + ", 이미 담은 수량: " + cartQuantity + ", 입력한 수량: " + quantity + ")");
            return;
        }
        salePan.addItem(product, quantity);
        salePan.getFieldQuantity().setText("");
    }

    private void sell() {
        ArrayList<SaleDetail> cartList = salePan.getCartList();
        if (cartList.isEmpty()) {
            showMessage("판매할 상품을 먼저 담으세요.");
            return;
        }
        for (SaleDetail detail : cartList) {
            int stock = productRepository.selectStock(detail.getProductId());
            if (detail.getQuantity() > stock) {
                showMessage(detail.getProductName() + "의 재고가 부족합니다. (현재 재고: " + stock + ")");
                return;
            }
        }

        Sale sale = new Sale();
        sale.setSaleDate(Date.valueOf(LocalDate.now()));
        sale.setPayType(salePan.getPayType());
        sale.setTotalPrice(salePan.getTotalPrice());

        if (saleRepository.insert(sale, cartList)) {
            showMessage("판매가 완료되었습니다. 총금액: " + String.format("%,d", sale.getTotalPrice()) + "원");
            salePan.clearCart();
            refreshAll();
        } else {
            showMessage("판매 등록에 실패했습니다.");
        }
    }

    ActionListener stockLogListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            addStockLog();
        }
    };

    private void addStockLog() {
        Product product = stockLogPan.getSelectedProduct();
        if (product == null) {
            showMessage("상품을 선택하세요.");
            return;
        }
        int quantity = toNumber(stockLogPan.getFieldQuantity().getText());
        if (quantity <= 0) {
            showMessage("수량은 1 이상의 숫자로 입력하세요.");
            return;
        }
        String logType = stockLogPan.getLogType();
        if (logType.equals("폐기")) {
            int stock = productRepository.selectStock(product.getProductId());
            if (quantity > stock) {
                showMessage("현재 재고보다 많이 폐기할 수 없습니다. (현재 재고: " + stock + ")");
                return;
            }
        }

        StockLog log = new StockLog();
        log.setProductId(product.getProductId());
        log.setLogType(logType);
        log.setQuantity(quantity);
        log.setLogDate(Date.valueOf(LocalDate.now()));

        if (stockLogRepository.insert(log)) {
            showMessage(logType + " 내역이 등록되었습니다.");
            stockLogPan.getFieldQuantity().setText("");
            refreshAll();
        } else {
            showMessage(logType + " 등록에 실패했습니다.");
        }
    }

    ActionListener stockStatusListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            showStockStatus();
        }
    };

    private void showStockStatus() {
        if (stockStatusPan.isLowOnly()) {
            stockStatusPan.showList(productRepository.selectLowStock());
        } else {
            stockStatusPan.showList(productRepository.selectAll());
        }
    }

    ActionListener salesStatusListener = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            showSalesStatus();
        }
    };

    private void showSalesStatus() {
        if (salesStatusPan.isDailyMode()) {
            salesStatusPan.showList(saleRepository.selectDailySales());
        } else {
            salesStatusPan.showList(saleRepository.selectProductSales());
        }
    }

    private int toNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private boolean confirm(String message) {
        int answer = JOptionPane.showConfirmDialog(this, message, "확인", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    public static void main(String[] args) {
        new StoreController();
    }
}
