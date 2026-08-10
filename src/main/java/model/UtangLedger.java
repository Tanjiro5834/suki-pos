/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ADMIN
 */
public class UtangLedger {
    private int id;
    private int customerId;       // FK → customer.id
    private Integer saleId;       // FK → sale.id (nullable)
    private double amount;        // positive = charge, negative = payment
    private double balanceAfter;
    private String note;
    private String createdAt;

    public UtangLedger(int customerId, Integer saleId, double amount, double balanceAfter, String note) {
        this.customerId = customerId;
        this.saleId = saleId;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note;
    }

    public UtangLedger(int id, int customerId, Integer saleId, double amount,
                       double balanceAfter, String note, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.saleId = saleId;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Integer getSaleId() { return saleId; }
    public void setSaleId(Integer saleId) { this.saleId = saleId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public double getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(double balanceAfter) { this.balanceAfter = balanceAfter; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}