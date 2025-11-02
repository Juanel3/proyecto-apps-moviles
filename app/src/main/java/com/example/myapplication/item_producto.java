package com.example.myapplication;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class item_producto extends RecyclerView.Adapter<item_producto.ViewHolder> {

    private List<Product> productos;

    public item_producto(List<Product> productos) {
        this.productos = productos;
    }

    public void updateData(List<Product> nuevosProductos) {
        this.productos = nuevosProductos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_item_producto, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = productos.get(position);

        holder.nombre.setText(p.nombre);
        holder.precio.setText("$" + (int) p.precio);
        holder.imagen.setImageResource(p.imagenResId);

        holder.btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), Agregar_producto.class);
            intent.putExtra("nombre", p.nombre);
            intent.putExtra("precio", p.precio);
            intent.putExtra("imagen", p.imagenResId);
            intent.putExtra("descripcion", p.descripcion); // ← PASAR DESCRIPCIÓN
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productos != null ? productos.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, precio;
        ImageView imagen;
        Button btnAgregar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.txtNombre);
            precio = itemView.findViewById(R.id.txtPrecio);
            imagen = itemView.findViewById(R.id.imgProducto);
            btnAgregar = itemView.findViewById(R.id.btnAgregar);
        }
    }
}