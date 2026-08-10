/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author nathaniel
 */
public class Product {
    private Long id;
    private String barcode;
    private String name;
    private String unit;
    private double costPrice;             // REAL NOT NULL DEFAULT 0
    private double sellPrice;             // REAL NOT NULL DEFAULT 0
    private int stockQty;                 // INTEGER NOT NULL DEFAULT 0
    private int lowStockThreshold;        // INTEGER NOT NULL DEFAULT 5
    private String createdAt;             // TEXT NOT NULL DEFAULT datetime('now')
    private boolean isActive;             // INTEGER NOT NULL DEFAULT 1 (map to boolean)

    // Constructor for new products (no id yet, created_at handled by DB)
    public Product(String barcode, String name, String unit,
                   double costPrice, double sellPrice,
                   int stockQty, int lowStockThreshold,
                   boolean isActive) {
        this.barcode = barcode;
        this.name = name;
        this.unit = unit;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.stockQty = stockQty;
        this.lowStockThreshold = lowStockThreshold;
        this.isActive = isActive;
    }

    // Constructor for existing products (with id and createdAt)
    public Product(Long id, String barcode, String name, String unit,
                   double costPrice, double sellPrice,
                   int stockQty, int lowStockThreshold,
                   String createdAt, boolean isActive) {
        this.id = id;
        this.barcode = barcode;
        this.name = name;
        this.unit = unit;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.stockQty = stockQty;
        this.lowStockThreshold = lowStockThreshold;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getCostPrice() { return costPrice; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }

    public double getSellPrice() { return sellPrice; }
    public void setSellPrice(double sellPrice) { this.sellPrice = sellPrice; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}
