package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class categoriaAdapter extends RecyclerView.Adapter<categoriaAdapter.CategoriaViewHolder> {

    private List<categoria> categorias;
    private OnCategoriaClickListener listener;

    public interface OnCategoriaClickListener {
        void onCategoriaClick(categoria categoria);
    }

    public categoriaAdapter(List<categoria> categorias, OnCategoriaClickListener listener) {
        this.categorias = categorias;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_categoria, parent, false);
        return new CategoriaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
        categoria categoria = categorias.get(position);
        holder.bind(categoria);
    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }

    public void actualizarLista(List<categoria> nuevasCategorias) {
        this.categorias = nuevasCategorias;
        notifyDataSetChanged();
    }

    class CategoriaViewHolder extends RecyclerView.ViewHolder {
        private ImageView imgCategoria;
        private TextView txtNombreCategoria;

        public CategoriaViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCategoria = itemView.findViewById(R.id.imgCategoria);
            txtNombreCategoria = itemView.findViewById(R.id.txtNombreCategoria);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onCategoriaClick(categorias.get(position));
                    }
                }
            });
        }

        public void bind(categoria categoria) {
            imgCategoria.setImageResource(categoria.getImagenResId());
            txtNombreCategoria.setText(categoria.getNombre());
        }
    }
}