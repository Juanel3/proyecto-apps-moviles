package com.example.myapplication;

public class Product {
    public String nombre;
    public double precio;
    public int imagenResId;
    public String descripcion;
    public Product(String nombre, double precio, int imagenResId, String descripcion) {
        this.nombre = nombre;
        this.precio = precio;
        this.imagenResId = imagenResId;
        this.descripcion = descripcion;
    }
}
