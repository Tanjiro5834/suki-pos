package service;
import dao.ProductDAO;
import dao.SaleDAO;
import model.CartItem;
import model.Product;
import model.Sale;

import java.util.ArrayList;
import java.util.List;

public class POSService {
    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final List<CartItem> cart = new ArrayList<>();

    public List<CartItem> getCart(){
        return cart;
    }

    public Product findByBarcode(String barcode){
        return productDAO.findByBarcode(barcode);
    }

    public void addToCart(Product product, int qty){
        if(qty <= 0) throw new IllegalArgumentException("Qty must be positive");
        if(qty > product.getStockQty()) throw new IllegalStateException("Only " + product.getStockQty() + " in stock");

        for(CartItem item : cart){
            if(item.getProduct().getId().equals(product.getId())){
                item.setQty(item.getQty() + qty);
                return;
            }
        }
        cart.add(new CartItem(product, qty));
    }

    public void removeFromCart(int idx){
        if(idx < 0 || idx >= cart.size()) return;
        cart.remove(idx);
    }

    public double getCartTotal(){
        double total = 0;
        for(CartItem item : cart) total += item.getSubtotal();
        return total;
    }

    public Sale checkout(String paymentType, Long customerId) {
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }
        if ("UTANG".equals(paymentType) && customerId == null) {
            throw new IllegalArgumentException("Customer required for utang sale");
        }

        Sale sale = saleDAO.checkout(cart, paymentType, customerId);
        if (sale == null) {
            throw new RuntimeException("Checkout failed — check stock levels and try again");
        }
        cart.clear();
        return sale;
    }
}
