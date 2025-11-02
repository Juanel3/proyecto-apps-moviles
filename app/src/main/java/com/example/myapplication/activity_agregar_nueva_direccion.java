package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.Connetion.DBconexion;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

public class activity_agregar_nueva_direccion extends AppCompatActivity {

    private ImageButton btnBackAddAddress;
    private Button btnGuardarDireccion;
    private TextInputEditText editNombreDireccion, editDireccionCompleta, editCiudadDireccion;
    private TextInputEditText editEstadoDireccion, editCodigoPostalDireccion, editReferenciasDireccion, editTelefonoDireccion;
    private BottomNavigationView bottomNav;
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
        
        setContentView(R.layout.activity_agregar_nueva_direccion);

        // Inicializar vistas
        btnBackAddAddress = findViewById(R.id.btnBackAddAddress);
        btnGuardarDireccion = findViewById(R.id.btnGuardarDireccion);
        editNombreDireccion = findViewById(R.id.editNombreDireccion);
        editDireccionCompleta = findViewById(R.id.editDireccionCompleta);
        editCiudadDireccion = findViewById(R.id.editCiudadDireccion);
        editEstadoDireccion = findViewById(R.id.editEstadoDireccion);
        editCodigoPostalDireccion = findViewById(R.id.editCodigoPostalDireccion);
        editReferenciasDireccion = findViewById(R.id.editReferenciasDireccion);
        editTelefonoDireccion = findViewById(R.id.editTelefonoDireccion);
        bottomNav = findViewById(R.id.bottomNavigationAddAddress);

        // Obtener usuario logueado
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        username = prefs.getString("username", "");

        // Inicializar BD
        db = new DBconexion();

        // Botón volver
        btnBackAddAddress.setOnClickListener(v -> finish());

        // Botón guardar dirección
        btnGuardarDireccion.setOnClickListener(v -> guardarDireccion());

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(activity_agregar_nueva_direccion.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(activity_agregar_nueva_direccion.this, Activity_carrito.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(activity_agregar_nueva_direccion.this, Activity_catalogo.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(activity_agregar_nueva_direccion.this, PerfilActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void guardarDireccion() {
        // Validar campos requeridos
        if (editNombreDireccion.getText().toString().trim().isEmpty()) {
            editNombreDireccion.setError("Nombre de la dirección requerido");
            return;
        }
        if (editDireccionCompleta.getText().toString().trim().isEmpty()) {
            editDireccionCompleta.setError("Dirección completa requerida");
            return;
        }
        if (editCiudadDireccion.getText().toString().trim().isEmpty()) {
            editCiudadDireccion.setError("Ciudad requerida");
            return;
        }
        if (editEstadoDireccion.getText().toString().trim().isEmpty()) {
            editEstadoDireccion.setError("Estado requerido");
            return;
        }
        if (editCodigoPostalDireccion.getText().toString().trim().isEmpty()) {
            editCodigoPostalDireccion.setError("Código postal requerido");
            return;
        }

        // Obtener datos del formulario
        final String nombre = editNombreDireccion.getText().toString().trim();
        final String direccionCompleta = editDireccionCompleta.getText().toString().trim();
        final String ciudad = editCiudadDireccion.getText().toString().trim();
        final String estado = editEstadoDireccion.getText().toString().trim();
        final String codigoPostal = editCodigoPostalDireccion.getText().toString().trim();
        final String referencias = editReferenciasDireccion.getText().toString().trim();
        final String telefono = editTelefonoDireccion.getText().toString().trim();

        // Crear dirección completa formateada
        final String direccionFormateada = direccionCompleta + ", " + ciudad + ", " + estado + " " + codigoPostal +
                (!referencias.isEmpty() ? " (" + referencias + ")" : "");

        // Guardar en Firebase
        db.guardarDireccion(username, nombre, direccionFormateada, ciudad, estado, codigoPostal, referencias, telefono, new DBconexion.CallbackBoolean() {
            @Override
            public void onResult(boolean success) {
                runOnUiThread(() -> {
                    if (success) {
                        Toast.makeText(activity_agregar_nueva_direccion.this, "Dirección guardada exitosamente", Toast.LENGTH_SHORT).show();

                        // Retornar resultado
                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("address_added", true);
                        resultIntent.putExtra("address_name", nombre);
                        resultIntent.putExtra("address_full", direccionFormateada);
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    } else {
                        Toast.makeText(activity_agregar_nueva_direccion.this, "Error al guardar la dirección", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}
