package com.example.usermanagement.entity;

/**
 * @ClassName Car
 * @Description todo
 * @Author xinfazhang
 * @Date 2025/10/15 11:41
 * @Version 1.0
 */
public class Car {

    private double  price;

    private String  color;

    public Car() {

    }

    public Car(double price, String color) {
        this.price = price;
        this.color = color;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
}
