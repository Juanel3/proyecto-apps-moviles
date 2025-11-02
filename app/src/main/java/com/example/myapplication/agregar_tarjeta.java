package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

public class agregar_tarjeta extends AppCompatActivity {

    private ImageButton btnBackAddCard;
    private Button btnGuardarTarjeta;
    private TextInputEditText editNumeroTarjeta, editNombreTitular, editFechaVencimiento, editCVV;
    private TextInputEditText editDireccionFacturacion, editCiudadFacturacion, editCodigoPostalFacturacion;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        
        setContentView(R.layout.activity_agregar_tarjeta);

        // Inicializar vistas
        btnBackAddCard = findViewById(R.id.btnBackAddCard);
        btnGuardarTarjeta = findViewById(R.id.btnGuardarTarjeta);
        editNumeroTarjeta = findViewById(R.id.editNumeroTarjeta);
        editNombreTitular = findViewById(R.id.editNombreTitular);
        editFechaVencimiento = findViewById(R.id.editFechaVencimiento);
        editCVV = findViewById(R.id.editCVV);
        editDireccionFacturacion = findViewById(R.id.editDireccionFacturacion);
        editCiudadFacturacion = findViewById(R.id.editCiudadFacturacion);
        editCodigoPostalFacturacion = findViewById(R.id.editCodigoPostalFacturacion);
        bottomNav = findViewById(R.id.bottomNavigationAddCard);

        // Botón volver
        btnBackAddCard.setOnClickListener(v -> finish());

        // Botón guardar tarjeta
        btnGuardarTarjeta.setOnClickListener(v -> guardarTarjeta());

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(agregar_tarjeta.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(agregar_tarjeta.this, Activity_carrito.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(agregar_tarjeta.this, Activity_catalogo.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(agregar_tarjeta.this, PerfilActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void guardarTarjeta() {
        // Validar campos requeridos
        if (editNumeroTarjeta.getText().toString().trim().isEmpty()) {
            editNumeroTarjeta.setError("Número de tarjeta requerido");
            return;
        }
        if (editNombreTitular.getText().toString().trim().isEmpty()) {
            editNombreTitular.setError("Nombre del titular requerido");
            return;
        }
        if (editFechaVencimiento.getText().toString().trim().isEmpty()) {
            editFechaVencimiento.setError("Fecha de vencimiento requerida");
            return;
        }
        if (editCVV.getText().toString().trim().isEmpty()) {
            editCVV.setError("CVV requerido");
            return;
        }
        if (editDireccionFacturacion.getText().toString().trim().isEmpty()) {
            editDireccionFacturacion.setError("Dirección de facturación requerida");
            return;
        }
        if (editCiudadFacturacion.getText().toString().trim().isEmpty()) {
            editCiudadFacturacion.setError("Ciudad requerida");
            return;
        }
        if (editCodigoPostalFacturacion.getText().toString().trim().isEmpty()) {
            editCodigoPostalFacturacion.setError("Código postal requerido");
            return;
        }

        // Validaciones adicionales
        String numeroTarjeta = editNumeroTarjeta.getText().toString().trim();
        if (numeroTarjeta.length() < 13 || numeroTarjeta.length() > 19) {
            editNumeroTarjeta.setError("Número de tarjeta inválido");
            return;
        }

        String fechaVencimiento = editFechaVencimiento.getText().toString().trim();
        if (!fechaVencimiento.matches("\\d{2}/\\d{2}")) {
            editFechaVencimiento.setError("Formato MM/AA requerido");
            return;
        }

        String cvv = editCVV.getText().toString().trim();
        if (cvv.length() < 3 || cvv.length() > 4) {
            editCVV.setError("CVV inválido");
            return;
        }

        // Aquí puedes agregar la lógica para guardar la tarjeta
        // Por ejemplo, en SharedPreferences o en una base de datos
        
        Toast.makeText(this, "Tarjeta guardada exitosamente", Toast.LENGTH_SHORT).show();
        
        // Retornar resultado
        Intent resultIntent = new Intent();
        resultIntent.putExtra("card_added", true);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}