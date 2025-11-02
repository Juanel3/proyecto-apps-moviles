package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PerfilActivity extends AppCompatActivity {

    private TextView txtUserName, txtUserEmail;
    private ImageButton btnEditProfile;
    private LinearLayout layoutMiCuenta, layoutHistorialPedidos, layoutMetodosPago;
    private LinearLayout layoutDireccionesEnvio, layoutSucursalesCercanas, layoutCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));

        setContentView(R.layout.activity_perfil);

        // Inicializar vistas
        txtUserName = findViewById(R.id.txtUserName);
        txtUserEmail = findViewById(R.id.txtUserEmail);
        layoutMiCuenta = findViewById(R.id.layoutMiCuenta);
        layoutHistorialPedidos = findViewById(R.id.layoutHistorialPedidos);
        layoutMetodosPago = findViewById(R.id.layoutMetodosPago);
        layoutDireccionesEnvio = findViewById(R.id.layoutDireccionesEnvio);
        layoutSucursalesCercanas = findViewById(R.id.layoutSucursalesCercanas);
        layoutCerrarSesion = findViewById(R.id.layoutCerrarSesion);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationPerfil);

        // Cargar datos del usuario
        cargarDatosUsuario();

        // Configurar listeners
        configurarListeners();

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_perfil);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(PerfilActivity.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(PerfilActivity.this, Activity_catalogo.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(PerfilActivity.this, Activity_carrito.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                return true;
            }
            return false;
        });
    }

    private void cargarDatosUsuario() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String username = prefs.getString("username", "Usuario");
        String email = prefs.getString("email", null);
        if (email == null || email.isEmpty()) {
            email = username + "@example.com";
        }

        txtUserName.setText(username);
        txtUserEmail.setText(email);
    }

    private void configurarListeners() {
        // Botón editar perfil
        btnEditProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Editar perfil - Próximamente", Toast.LENGTH_SHORT).show();
        });

        // Mi cuenta
        layoutMiCuenta.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity_mi_cuenta.class);
            startActivity(intent);
        });

        // Historial de pedidos
        layoutHistorialPedidos.setOnClickListener(v -> {
            android.util.Log.d("PerfilActivity", "Click en Historial de pedidos detectado");
            Toast.makeText(this, "Abriendo historial de pedidos...", Toast.LENGTH_SHORT).show();
            try {
                Intent intent = new Intent(this, Activity_historial_pedidos.class);
                android.util.Log.d("PerfilActivity", "Intent creado, iniciando actividad");
                startActivity(intent);
                android.util.Log.d("PerfilActivity", "Actividad iniciada exitosamente");
            } catch (Exception e) {
                android.util.Log.e("PerfilActivity", "Error al abrir historial: " + e.getMessage());
                Toast.makeText(this, "Error al abrir historial: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Métodos de pago
        layoutMetodosPago.setOnClickListener(v -> {
            Intent intent = new Intent(this, activity_payment.class);
            startActivity(intent);
        });

        // Direcciones de envío
        layoutDireccionesEnvio.setOnClickListener(v -> {
            Intent intent = new Intent(this, activity_direccion.class);
            startActivity(intent);
        });

        // Sucursales cercanas
        layoutSucursalesCercanas.setOnClickListener(v -> {
            Intent intent = new Intent(this, Activity_sucursales_cercanas.class);
            startActivity(intent);
        });

        // Cerrar sesión
        layoutCerrarSesion.setOnClickListener(v -> {
            mostrarDialogoCerrarSesion();
        });
    }

    private void mostrarDialogoCerrarSesion() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí", (d, which) -> {
                    cerrarSesion();
                })
                .setNegativeButton("No", null)
                .create();

        // Aplicar bordes redondeados
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.drawable.dialog_holo_light_frame);
        }

        dialog.show();
    }

    private void cerrarSesion() {
        // Limpiar datos de sesión
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        prefs.edit().clear().apply();

        // Regresar al login
        Intent intent = new Intent(PerfilActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Sesión cerrada exitosamente", Toast.LENGTH_SHORT).show();
    }
}
