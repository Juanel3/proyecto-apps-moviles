package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class Activity_item_carrito extends RecyclerView.Adapter<Activity_item_carrito.ViewHolder> {

    private List<Carrito_item> items;
    private OnQuantityChangeListener quantityChangeListener;
    private OnItemDeleteListener deleteListener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged(Carrito_item item, int position, int newQuantity);
    }

    public interface OnItemDeleteListener {
        void onItemDeleted(Carrito_item item, int position);
    }

    public Activity_item_carrito(List<Carrito_item> items, OnQuantityChangeListener quantityChangeListener, OnItemDeleteListener deleteListener) {
        this.items = items;
        this.quantityChangeListener = quantityChangeListener;
        this.deleteListener = deleteListener;
    }

    // Constructor alternativo para compatibilidad
    public Activity_item_carrito(List<Carrito_item> items, OnQuantityChangeListener quantityChangeListener) {
        this.items = items;
        this.quantityChangeListener = quantityChangeListener;
        this.deleteListener = null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_carrito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Carrito_item item = items.get(position);

        holder.txtNombre.setText(item.getNombre());
        holder.txtCantidad.setText(String.valueOf(item.getCantidad()));
        holder.txtPrecio.setText(formatCurrency(item.getSubtotal()));

        // Si hay una imagen, mostrarla
        if (item.getImagenResId() != 0) {
            holder.imgProducto.setImageResource(item.getImagenResId());
        }

        // FORZAR COLORES DE BOTONES
        holder.btnMenos.setBackgroundResource(R.drawable.circle_brown);
        holder.btnMenos.setTextColor(0xFFFFFFFF);
        holder.btnMas.setBackgroundResource(R.drawable.circle_brown);
        holder.btnMas.setTextColor(0xFFFFFFFF);
        holder.btnEliminar.setBackgroundResource(R.drawable.circle_brown);
        holder.btnEliminar.setTextColor(0xFFFFFFFF);

        // Botón menos (-)
        holder.btnMenos.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                Carrito_item currentItem = items.get(currentPosition);
                int currentQuantity = currentItem.getCantidad();

                if (currentQuantity > 1) {
                    int newQuantity = currentQuantity - 1;
                    currentItem.setCantidad(newQuantity);
                    holder.txtCantidad.setText(String.valueOf(newQuantity));
                    holder.txtPrecio.setText(formatCurrency(currentItem.getSubtotal()));

                    if (quantityChangeListener != null) {
                        quantityChangeListener.onQuantityChanged(currentItem, currentPosition, newQuantity);
                    }
                }
            }
        });

        // Botón más (+)
        holder.btnMas.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                Carrito_item currentItem = items.get(currentPosition);
                int currentQuantity = currentItem.getCantidad();
                int newQuantity = currentQuantity + 1;

                currentItem.setCantidad(newQuantity);
                holder.txtCantidad.setText(String.valueOf(newQuantity));
                holder.txtPrecio.setText(formatCurrency(currentItem.getSubtotal()));

                if (quantityChangeListener != null) {
                    quantityChangeListener.onQuantityChanged(currentItem, currentPosition, newQuantity);
                }
            }
        });

        // Botón eliminar (🗑)
        holder.btnEliminar.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                Carrito_item currentItem = items.get(currentPosition);
                if (deleteListener != null) {
                    deleteListener.onItemDeleted(currentItem, currentPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public void removeItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, items.size());
        }
    }

    public void updateData(List<Carrito_item> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return format.format(value);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombre, txtCantidad, txtPrecio;
        ImageView imgProducto;
        Button btnMenos, btnMas, btnEliminar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreCarrito);
            txtCantidad = itemView.findViewById(R.id.txtCantidadCarrito);
            txtPrecio = itemView.findViewById(R.id.txtPrecioCarrito);
            imgProducto = itemView.findViewById(R.id.imgProductoCarrito);
            btnMenos = itemView.findViewById(R.id.btnMenosCarrito);
            btnMas = itemView.findViewById(R.id.btnMasCarrito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCarrito);
        }
    }
}