/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author nathaniel
 */
public class Sale {
    private int id;
    private int customerId;       // FK → customer.id
    private double totalAmount;
    private String paymentType;   // CASH or UTANG
    private String createdAt;

    public Sale(int customerId, double totalAmount, String paymentType) {
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.paymentType = paymentType;
    }

    public Sale(int id, int customerId, double totalAmount, String paymentType, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.paymentType = paymentType;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
