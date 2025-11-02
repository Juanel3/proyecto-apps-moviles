package com.example.myapplication;

import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.Connetion.DBconexion;

public class Activity_mi_cuenta extends AppCompatActivity {

    private TextView txtNombreCuenta;
    private TextView txtCorreoCuenta;
        private TextView txtTelefonoCuenta;
        private TextView txtDireccionCuenta;
    private Switch switchNotificaciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mi_cuenta);

        // Configurar barra de estado
        configurarBarraEstado();

        // Inicializar vistas
        inicializarVistas();

        // Cargar datos del usuario
        cargarDatosUsuario();

        // Configurar listeners
        configurarListeners();
    }

    private void configurarBarraEstado() {
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
    }

    private void inicializarVistas() {
        ImageButton btnBack = findViewById(R.id.btnBackMiCuenta);
        btnBack.setOnClickListener(v -> finish());

        txtNombreCuenta = findViewById(R.id.txtNombreCuenta);
        txtCorreoCuenta = findViewById(R.id.txtCorreoCuenta);
            txtTelefonoCuenta = findViewById(R.id.txtTelefonoCuenta);
            txtDireccionCuenta = findViewById(R.id.txtDireccionCuenta);
        switchNotificaciones = findViewById(R.id.switchNotificaciones);
    }

    private void cargarDatosUsuario() {
        // Obtener datos del usuario desde SharedPreferences
        String username = getSharedPreferences("app_lety", MODE_PRIVATE)
                .getString("username", "Usuario");
        String email = getSharedPreferences("app_lety", MODE_PRIVATE)
                .getString("email", "");
        if (email == null || email.isEmpty()) {
            email = username + "@example.com";
        }
        String telefono = getSharedPreferences("app_lety", MODE_PRIVATE)
                .getString("telefono", "(000) 000-0000");
        String direccion = getSharedPreferences("app_lety", MODE_PRIVATE)
                .getString("direccion", "");
        boolean notificaciones = getSharedPreferences("app_lety", MODE_PRIVATE)
                .getBoolean("notificaciones", true);

        // Establecer datos en las vistas
        txtNombreCuenta.setText(username);
        txtCorreoCuenta.setText(email);
        txtTelefonoCuenta.setText(telefono);
        if (direccion != null && !direccion.isEmpty()) {
            txtDireccionCuenta.setText(direccion);
        }
        switchNotificaciones.setChecked(notificaciones);

        // Actualizar información adicional si es necesario
        actualizarInformacionAdicional(username);
    }

    private void actualizarInformacionAdicional(String username) {
        // Traer primera dirección del usuario desde Firestore y guardarla
        DBconexion db = new DBconexion();
        db.obtenerDirecciones(username, direcciones -> {
            if (direcciones != null && !direcciones.isEmpty()) {
                Object direccionCompleta = direcciones.get(0).get("direccionCompleta");
                if (direccionCompleta instanceof String) {
                    String dir = (String) direccionCompleta;
                    runOnUiThread(() -> {
                        txtDireccionCuenta.setText(dir);
                        getSharedPreferences("app_lety", MODE_PRIVATE)
                                .edit()
                                .putString("direccion", dir)
                                .apply();
                    });
                }
            }
        });
    }

    private void configurarListeners() {
        // Listener para el switch de notificaciones
        switchNotificaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Guardar preferencia de notificaciones
            getSharedPreferences("app_lety", MODE_PRIVATE)
                    .edit()
                    .putBoolean("notificaciones", isChecked)
                    .apply();
        });
    }
}


