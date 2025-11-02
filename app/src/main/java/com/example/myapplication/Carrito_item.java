package com.example.myapplication;

import android.os.Parcel;
import android.os.Parcelable;

public class Carrito_item implements Parcelable {
    private String id;
    private String nombre;
    private double precio;
    private int cantidad;
    private int imagenResId;
    private String tipoProducto;

    public Carrito_item() {
        // Constructor vacío requerido
    }

    public Carrito_item(String id, String nombre, double precio, int cantidad, int imagenResId) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenResId = imagenResId;
        this.tipoProducto = determinarTipoProducto(nombre);
    }

    public Carrito_item(String id, String nombre, double precio, int cantidad, int imagenResId, String tipoProducto) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenResId = imagenResId;
        this.tipoProducto = tipoProducto;
    }

    protected Carrito_item(Parcel in) {
        id = in.readString();
        nombre = in.readString();
        precio = in.readDouble();
        cantidad = in.readInt();
        imagenResId = in.readInt();
        tipoProducto = in.readString();
    }

    public static final Creator<Carrito_item> CREATOR = new Creator<Carrito_item>() {
        @Override
        public Carrito_item createFromParcel(Parcel in) {
            return new Carrito_item(in);
        }

        @Override
        public Carrito_item[] newArray(int size) {
            return new Carrito_item[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(nombre);
        dest.writeDouble(precio);
        dest.writeInt(cantidad);
        dest.writeInt(imagenResId);
        dest.writeString(tipoProducto);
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

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getImagenResId() {
        return imagenResId;
    }

    public void setImagenResId(int imagenResId) {
        this.imagenResId = imagenResId;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public double getSubtotal() {
        return precio * cantidad;
    }

    /**
     * Determina el tipo de producto basado en el nombre
     */
    private String determinarTipoProducto(String nombre) {
        if (nombre == null) return "Otros";

        String nombreLower = nombre.toLowerCase();

        if (nombreLower.contains("pastel") || nombreLower.contains("cake")) {
            return "Pasteles";
        } else if (nombreLower.contains("galleta") || nombreLower.contains("cookie")) {
            return "Galletas";
        } else if (nombreLower.contains("pan") || nombreLower.contains("bread")) {
            return "Pan";
        } else if (nombreLower.contains("donut") || nombreLower.contains("donas")) {
            return "Donas";
        } else if (nombreLower.contains("muffin")) {
            return "Muffins";
        } else if (nombreLower.contains("cupcake")) {
            return "Cupcakes";
        } else if (nombreLower.contains("tarta") || nombreLower.contains("pie")) {
            return "Tartas";
        } else {
            return "Otros";
        }
    }
}
