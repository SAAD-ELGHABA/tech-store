package com.example.demo.dto;

public class Statistics {
    private int usersCount;
    private int productsCount;
    private int ordersCount;
    private double revenue;

    public Statistics(int usersCount, int productsCount, int ordersCount, double revenue) {
        this.usersCount = usersCount;
        this.productsCount = productsCount;
        this.ordersCount = ordersCount;
        this.revenue = revenue;
    }

    public int getUsersCount() { return usersCount; }
    public int getProductsCount() { return productsCount; }
    public int getOrdersCount() { return ordersCount; }
    public double getRevenue() { return revenue; }

    public void setUsersCount(int usersCount) { this.usersCount = usersCount; }
    public void setProductsCount(int productsCount) { this.productsCount = productsCount; }
    public void setOrdersCount(int ordersCount) { this.ordersCount = ordersCount; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}
