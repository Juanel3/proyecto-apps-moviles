package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistorialPedidosAdapter extends RecyclerView.Adapter<HistorialPedidosAdapter.PedidoViewHolder> {

    private List<Map<String, Object>> pedidos;
    private OnPedidoClickListener listener;

    public interface OnPedidoClickListener {
        void onPedidoClick(Map<String, Object> pedido);
    }

    public HistorialPedidosAdapter(List<Map<String, Object>> pedidos, OnPedidoClickListener listener) {
        this.pedidos = pedidos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historial_pedido, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Map<String, Object> pedido = pedidos.get(position);
        holder.bind(pedido, listener);
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    public static class PedidoViewHolder extends RecyclerView.ViewHolder {
        private TextView txtFecha, txtProductos, txtTotal, txtEstado;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            txtProductos = itemView.findViewById(R.id.txtProductos);
            txtTotal = itemView.findViewById(R.id.txtTotal);
            txtEstado = itemView.findViewById(R.id.txtEstado);
        }

        public void bind(Map<String, Object> pedido, OnPedidoClickListener listener) {
            // Fecha
            Date fecha = (Date) pedido.get("fecha");
            if (fecha != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                txtFecha.setText(sdf.format(fecha));
            } else {
                txtFecha.setText("Fecha no disponible");
            }

            // Productos
            String productos = (String) pedido.get("productos");
            txtProductos.setText(productos != null ? productos : "Productos no disponibles");

            // Total
            Double total = (Double) pedido.get("total");
            if (total != null) {
                txtTotal.setText(String.format("$%.2f", total));
            } else {
                txtTotal.setText("$0.00");
            }

            // Estado
            String estado = (String) pedido.get("estado");
            txtEstado.setText(estado != null ? estado : "Estado desconocido");

            // Configurar color del estado
            if (estado != null) {
                switch (estado.toLowerCase()) {
                    case "pendiente":
                        txtEstado.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
                        break;
                    case "confirmado":
                        txtEstado.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_blue_dark));
                        break;
                    case "entregado":
                        txtEstado.setTextColor(itemView.getContext().getResources().getColor(android.R.color.holo_green_dark));
                        break;
                    default:
                        txtEstado.setTextColor(itemView.getContext().getResources().getColor(android.R.color.black));
                        break;
                }
            }

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPedidoClick(pedido);
                }
            });
        }
    }
}





