package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class Carrito_grupo_item {
    private String tipoProducto;
    private String nombreGrupo;
    private List<Carrito_item> items;
    private double subtotalGrupo;
    private boolean expandido;

    // Constructores
    public Carrito_grupo_item() {
        this.items = new ArrayList<>();
        this.expandido = true;
        this.subtotalGrupo = 0.0;
    }

    public Carrito_grupo_item(String tipoProducto, String nombreGrupo) {
        this.tipoProducto = tipoProducto;
        this.nombreGrupo = nombreGrupo;
        this.items = new ArrayList<>();
        this.expandido = true;
        this.subtotalGrupo = 0.0;
    }

    public Carrito_grupo_item(String tipoProducto, String nombreGrupo, List<Carrito_item> items) {
        this.tipoProducto = tipoProducto;
        this.nombreGrupo = nombreGrupo;
        this.items = items != null ? items : new ArrayList<>();
        this.expandido = true;
        calcularSubtotal();
    }

    // Getters y Setters
    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    public List<Carrito_item> getItems() {
        return items;
    }

    public void setItems(List<Carrito_item> items) {
        this.items = items != null ? items : new ArrayList<>();
        calcularSubtotal();
    }

    public double getSubtotalGrupo() {
        return subtotalGrupo;
    }

    public boolean isExpandido() {
        return expandido;
    }

    public void setExpandido(boolean expandido) {
        this.expandido = expandido;
    }

    // Métodos de gestión de items
    public void agregarItem(Carrito_item item) {
        if (items == null) {
            items = new ArrayList<>();
        }
        
        // Verificar si ya existe un item con el mismo ID
        Carrito_item itemExistente = buscarItemPorId(item.getId());
        if (itemExistente != null) {
            // Si existe, aumentar la cantidad
            itemExistente.setCantidad(itemExistente.getCantidad() + item.getCantidad());
        } else {
            // Si no existe, agregarlo
            items.add(item);
        }
        calcularSubtotal();
    }

    public void removerItem(Carrito_item item) {
        if (items != null) {
            items.remove(item);
            calcularSubtotal();
        }
    }

    public void removerItemPorId(String itemId) {
        if (items != null) {
            items.removeIf(item -> item.getId().equals(itemId));
            calcularSubtotal();
        }
    }

    public Carrito_item buscarItemPorId(String itemId) {
        if (items != null) {
            for (Carrito_item item : items) {
                if (item.getId().equals(itemId)) {
                    return item;
                }
            }
        }
        return null;
    }

    public int getCantidadTotalItems() {
        if (items == null) return 0;
        return items.size();
    }

    public int getCantidadTotalProductos() {
        if (items == null) return 0;
        int total = 0;
        for (Carrito_item item : items) {
            total += item.getCantidad();
        }
        return total;
    }

    // Métodos de cálculo
    private void calcularSubtotal() {
        subtotalGrupo = 0.0;
        if (items != null) {
            for (Carrito_item item : items) {
                subtotalGrupo += item.getSubtotal();
            }
        }
    }

    public void recalcularSubtotal() {
        calcularSubtotal();
    }

    // Métodos de utilidad
    public boolean tieneItems() {
        return items != null && !items.isEmpty();
    }

    public boolean estaVacio() {
        return items == null || items.isEmpty();
    }

    public void limpiarItems() {
        if (items != null) {
            items.clear();
            subtotalGrupo = 0.0;
        }
    }

    public String getInfoResumen() {
        int cantidadItems = getCantidadTotalItems();
        int cantidadProductos = getCantidadTotalProductos();
        return nombreGrupo + " (" + cantidadItems + " tipos, " + cantidadProductos + " unidades)";
    }

    public void toggleExpandido() {
        this.expandido = !this.expandido;
    }

    @Override
    public String toString() {
        return "Carrito_grupo_item{" +
                "tipoProducto='" + tipoProducto + '\'' +
                ", nombreGrupo='" + nombreGrupo + '\'' +
                ", cantidadItems=" + getCantidadTotalItems() +
                ", subtotalGrupo=" + subtotalGrupo +
                ", expandido=" + expandido +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Carrito_grupo_item that = (Carrito_grupo_item) obj;
        return tipoProducto != null ? tipoProducto.equals(that.tipoProducto) : that.tipoProducto == null;
    }

    @Override
    public int hashCode() {
        return tipoProducto != null ? tipoProducto.hashCode() : 0;
    }
}
