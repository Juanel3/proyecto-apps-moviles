package com.example.myapplication;

public class categoria {
    private String id;
    private String nombre;
    private int imagenResId;

    public categoria(String id, String nombre, int imagenResId) {
        this.id = id;
        this.nombre = nombre;
        this.imagenResId = imagenResId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getImagenResId() {
        return imagenResId;
    }

    public void setImagenResId(int imagenResId) {
        this.imagenResId = imagenResId;
    }
}