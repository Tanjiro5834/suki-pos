/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author nathaniel
 */
public class Customer {
    private Long id;              // PRIMARY KEY AUTOINCREMENT
    private String name;         // NOT NULL
    private String contact;      // optional
    private String createdAt;    // datetime('now')
    private double balance;

    public Customer(){}

    public Customer(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }

    public Customer(Long id, String name, String contact, String createdAt) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.createdAt = createdAt;
    }

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString(){ return name + (balance > 0 ? String.format(" — ₱%.2f", balance) : ""); }
}