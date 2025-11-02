package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Connetion.DBconexion;
// removed MaterialButton import because header uses ImageButton

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Activity_historial_pedidos extends AppCompatActivity {

    private RecyclerView recyclerHistorial;
    private LinearLayout txtSinPedidos;
    private ImageButton btnRegresar;
    private HistorialPedidosAdapter adapter;
    private DBconexion db;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
        
        android.util.Log.d("HistorialPedidos", "onCreate iniciado");
        setContentView(R.layout.activity_historial_pedidos);
        android.util.Log.d("HistorialPedidos", "Layout cargado exitosamente");

        // Obtener username de SharedPreferences
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        username = prefs.getString("username", "");

        // Inicializar vistas
        inicializarVistas();

        // Configurar RecyclerView
        configurarRecyclerView();

        // Cargar historial de pedidos
        cargarHistorialPedidos();

        // Configurar botón regresar
        btnRegresar.setOnClickListener(v -> {
            android.util.Log.d("HistorialPedidos", "Click en botón regresar detectado");
            Toast.makeText(this, "Regresando al perfil...", Toast.LENGTH_SHORT).show();
            // Navegar específicamente al perfil
            Intent intent = new Intent(this, PerfilActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void inicializarVistas() {
        recyclerHistorial = findViewById(R.id.recyclerHistorial);
        txtSinPedidos = findViewById(R.id.txtSinPedidos);
        btnRegresar = findViewById(R.id.btnRegresar);
        android.util.Log.d("HistorialPedidos", "btnRegresar inicializado: " + (btnRegresar != null));
        db = new DBconexion();
    }

    private void configurarRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerHistorial.setLayoutManager(layoutManager);
        recyclerHistorial.setHasFixedSize(true);
    }

    private void cargarHistorialPedidos() {
        if (username.isEmpty()) {
            mostrarSinPedidos();
            return;
        }

        // Obtener todos los pedidos del usuario (no solo pendientes)
        db.obtenerTodosPedidosUsuario(username, new DBconexion.CallbackPedidos() {
            @Override
            public void onResult(List<Map<String, Object>> pedidos) {
                runOnUiThread(() -> {
                    if (pedidos.isEmpty()) {
                        mostrarSinPedidos();
                    } else {
                        mostrarPedidos(pedidos);
                    }
                });
            }
        });
    }

    private void mostrarSinPedidos() {
        recyclerHistorial.setVisibility(View.GONE);
        txtSinPedidos.setVisibility(View.VISIBLE);
    }

    private void mostrarPedidos(List<Map<String, Object>> pedidos) {
        recyclerHistorial.setVisibility(View.VISIBLE);
        txtSinPedidos.setVisibility(View.GONE);

        // Ordenar pedidos por fecha (más recientes primero)
        pedidos.sort((p1, p2) -> {
            Date fecha1 = (Date) p1.get("fecha");
            Date fecha2 = (Date) p2.get("fecha");
            if (fecha1 == null || fecha2 == null) return 0;
            return fecha2.compareTo(fecha1); // Orden descendente
        });

        adapter = new HistorialPedidosAdapter(pedidos, this::onPedidoClick);
        recyclerHistorial.setAdapter(adapter);
    }

    private void onPedidoClick(Map<String, Object> pedido) {
        String estado = (String) pedido.get("estado");
        String productos = (String) pedido.get("productos");
        Double total = (Double) pedido.get("total");
        Date fecha = (Date) pedido.get("fecha");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String fechaStr = fecha != null ? sdf.format(fecha) : "Fecha no disponible";

        String mensaje = String.format(
            "Pedido del %s\n" +
            "Productos: %s\n" +
            "Total: $%.2f\n" +
            "Estado: %s",
            fechaStr, productos, total, estado
        );

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onBackPressed() {
        // Navegar al perfil cuando se presiona el botón de regreso
        Intent intent = new Intent(this, PerfilActivity.class);
        startActivity(intent);
        finish();
    }
}
