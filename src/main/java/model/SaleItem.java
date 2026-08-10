/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ADMIN
 */
public class SaleItem {
    private int id;
    private int saleId;        // FK → sale.id
    private int productId;     // FK → product.id
    private int qty;
    private double priceAtSale;
    private double subtotal;

    public SaleItem(int saleId, int productId, int qty, double priceAtSale, double subtotal) {
        this.saleId = saleId;
        this.productId = productId;
        this.qty = qty;
        this.priceAtSale = priceAtSale;
        this.subtotal = subtotal;
    }

    public SaleItem(int id, int saleId, int productId, int qty, double priceAtSale, double subtotal) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.qty = qty;
        this.priceAtSale = priceAtSale;
        this.subtotal = subtotal;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getPriceAtSale() { return priceAtSale; }
    public void setPriceAtSale(double priceAtSale) { this.priceAtSale = priceAtSale; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
}
