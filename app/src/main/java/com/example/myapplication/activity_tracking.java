package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class activity_tracking extends AppCompatActivity {

    private TextView txtEstadoActual, txtRepartidor, txtTiempoEstimado;
    private Button btnPedidoConfirmado;
    private ImageButton btnBackTracking;
    private BottomNavigationView bottomNav;
    
    // Elementos para tarjetas colapsables
    private View headerInfoPedido, contentInfoPedido;
    private View headerProgresoPedido, contentProgresoPedido;
    private ImageView iconExpandInfo, iconExpandProgreso;
    private boolean infoExpanded = false;
    private boolean progresoExpanded = false;
    
    private double subtotal, envio, total;
    private String direccionEntrega;
    
    // Variables para simulación
    private int tiempoRestante = 15; // minutos
    private Handler handler;
    
    private enum EstadoPedido {
        CONFIRMADO("Confirmado"),
        PREPARANDO("En preparación"),
        EN_CAMINO("En camino"),
        ENTREGADO("Entregado");
        
        private final String nombre;
        
        EstadoPedido(String nombre) {
            this.nombre = nombre;
        }
        
        public String getNombre() {
            return nombre;
        }
    }
    
    private EstadoPedido estadoActual = EstadoPedido.EN_CAMINO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        
        setContentView(R.layout.activity_tracking);

        // Inicializar vistas
        txtEstadoActual = findViewById(R.id.txtEstadoActual);
        txtRepartidor = findViewById(R.id.txtRepartidor);
        txtTiempoEstimado = findViewById(R.id.txtTiempoEstimado);
        btnPedidoConfirmado = findViewById(R.id.btnPedidoConfirmado);
        btnBackTracking = findViewById(R.id.btnBackTracking);
        bottomNav = findViewById(R.id.bottomNavigationTracking);
        
        // Inicializar elementos colapsables
        headerInfoPedido = findViewById(R.id.headerInfoPedido);
        contentInfoPedido = findViewById(R.id.contentInfoPedido);
        iconExpandInfo = findViewById(R.id.iconExpandInfo);
        
        headerProgresoPedido = findViewById(R.id.headerProgresoPedido);
        contentProgresoPedido = findViewById(R.id.contentProgresoPedido);
        iconExpandProgreso = findViewById(R.id.iconExpandProgreso);

        // Obtener datos del intent
        Intent intent = getIntent();
        subtotal = intent.getDoubleExtra("subtotal", 0.0);
        envio = intent.getDoubleExtra("envio", 0.0);
        total = intent.getDoubleExtra("total", 0.0);
        direccionEntrega = intent.getStringExtra("direccion");

        // Configurar información inicial
        configurarInformacionInicial();

        // Inicializar handler
        handler = new Handler(Looper.getMainLooper());

        // Botón volver
        btnBackTracking.setOnClickListener(v -> finish());

        // Botón Pedido Confirmado - navega a delivery maps
        btnPedidoConfirmado.setOnClickListener(v -> irADeliveryMaps());

        // Configurar listeners para tarjetas colapsables
        headerInfoPedido.setOnClickListener(v -> toggleInfoPedido());
        headerProgresoPedido.setOnClickListener(v -> toggleProgresoPedido());

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent navIntent = new Intent(activity_tracking.this, MainPrincipal.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent navIntent = new Intent(activity_tracking.this, Activity_carrito.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent navIntent = new Intent(activity_tracking.this, Activity_catalogo.class);
                startActivity(navIntent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent navIntent = new Intent(activity_tracking.this, PerfilActivity.class);
                startActivity(navIntent);
                return true;
            }
            return false;
        });
    }

    private void configurarInformacionInicial() {
        try {
            txtEstadoActual.setText(estadoActual.getNombre());
            txtRepartidor.setText("Carlos Mendoza");
            txtTiempoEstimado.setText(tiempoRestante + " minutos");
        } catch (Exception e) {
            // Si hay algún error, mostrar valores por defecto
            txtEstadoActual.setText("En camino");
            txtRepartidor.setText("Carlos Mendoza");
            txtTiempoEstimado.setText("15 minutos");
        }
    }

    private void toggleInfoPedido() {
        if (infoExpanded) {
            // Contraer
            contentInfoPedido.setVisibility(View.GONE);
            iconExpandInfo.setRotation(90);
            infoExpanded = false;
        } else {
            // Expandir
            contentInfoPedido.setVisibility(View.VISIBLE);
            iconExpandInfo.setRotation(270);
            infoExpanded = true;
        }
    }

    private void toggleProgresoPedido() {
        if (progresoExpanded) {
            // Contraer
            contentProgresoPedido.setVisibility(View.GONE);
            iconExpandProgreso.setRotation(90);
            progresoExpanded = false;
        } else {
            // Expandir
            contentProgresoPedido.setVisibility(View.VISIBLE);
            iconExpandProgreso.setRotation(270);
            progresoExpanded = true;
        }
    }

    private void irADeliveryMaps() {
        Intent intent = new Intent(this, activity_delivery_maps.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }
}