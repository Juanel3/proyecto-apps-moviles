package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.util.Locale;

public class activity_delivery_maps extends AppCompatActivity {

    private TextView txtDireccionEntrega, txtSucursalCercana, txtTiempoEstimado, txtDistancia, txtHoraLlegada;
    private Button btnVerSeguimiento;
    private ImageButton btnBackMaps;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
        
        setContentView(R.layout.activity_delivery_maps);

        // Inicializar vistas
        txtDireccionEntrega = findViewById(R.id.txtDireccionEntrega);
        txtSucursalCercana = findViewById(R.id.txtSucursalCercana);
        txtTiempoEstimado = findViewById(R.id.txtTiempoEstimado);
        txtDistancia = findViewById(R.id.txtDistancia);
        txtHoraLlegada = findViewById(R.id.txtHoraLlegada);
        btnVerSeguimiento = findViewById(R.id.btnVerSeguimiento);
        btnBackMaps = findViewById(R.id.btnBackMaps);
        bottomNav = findViewById(R.id.bottomNavigationMaps);

        // Configurar información inicial
        configurarInformacionInicial();

        // Botón volver
        btnBackMaps.setOnClickListener(v -> finish());

        // Botón ver seguimiento
        btnVerSeguimiento.setOnClickListener(v -> {
            // Navegar a MainPrincipal con flag para mostrar botón de seguimiento
            Intent intent = new Intent(activity_delivery_maps.this, MainPrincipal.class);
            intent.putExtra("mostrar_seguimiento", true);
            startActivity(intent);
            finish();
        });

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent navIntent = new Intent(activity_delivery_maps.this, MainPrincipal.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent navIntent = new Intent(activity_delivery_maps.this, Activity_carrito.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent navIntent = new Intent(activity_delivery_maps.this, Activity_catalogo.class);
                startActivity(navIntent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent navIntent = new Intent(activity_delivery_maps.this, PerfilActivity.class);
                startActivity(navIntent);
                return true;
            }
            return false;
        });
    }

    private void configurarInformacionInicial() {
        // Obtener datos del intent si los hay
        Intent intent = getIntent();
        String direccion = intent.getStringExtra("direccion");
        
        if (direccion != null && !direccion.isEmpty()) {
            txtDireccionEntrega.setText(direccion);
        } else {
            txtDireccionEntrega.setText("Home - 123 Main St, Apt 4B");
        }

        // Configurar información por defecto
        txtSucursalCercana.setText("Pastelería LeTy - Centro");
        txtTiempoEstimado.setText("25 minutos");
        txtDistancia.setText("8.5 km");
        txtHoraLlegada.setText("3:15 p.m.");
    }
}