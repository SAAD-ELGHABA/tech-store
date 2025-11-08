package com.example.demo.entity;
public enum OrderStatus {
    PENDING("En attente"),
    CONFIRMED("Confirmée"),
    CANCELLED("Annulée");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }
    public String getLabel() {
        return label;
    }
}