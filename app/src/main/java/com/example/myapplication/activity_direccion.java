package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapplication.Connetion.DBconexion;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Map;

public class activity_direccion extends AppCompatActivity {

    private ImageButton btnBackAddress;
    private RadioButton radioHomeAddress, radioWorkAddress;
    private View cardHomeAddress, cardWorkAddress;
    private CardView cardAddNewAddress;
    private Button btnConfirmarAddress;
    private BottomNavigationView bottomNav;
    private LinearLayout layoutDireccionesDinamicas;
    private DBconexion db;
    private String username;

    private String selectedAddress = "home";
    private List<Map<String, Object>> direccionesGuardadas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));

        setContentView(R.layout.activity_direccion);

        // Inicializar vistas
        btnBackAddress = findViewById(R.id.btnBackAddress);
        radioHomeAddress = findViewById(R.id.radioHomeAddress);
        radioWorkAddress = findViewById(R.id.radioWorkAddress);
        cardHomeAddress = findViewById(R.id.cardHomeAddress);
        cardWorkAddress = findViewById(R.id.cardWorkAddress);
        cardAddNewAddress = findViewById(R.id.cardAddNewAddress);
        btnConfirmarAddress = findViewById(R.id.btnConfirmarAddress);
        bottomNav = findViewById(R.id.bottomNavigationAddress);
        layoutDireccionesDinamicas = findViewById(R.id.layoutDireccionesDinamicas);

        // Obtener usuario logueado
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        username = prefs.getString("username", "");

        // Inicializar BD
        db = new DBconexion();

        // Configurar manejo del botón back
        configurarOnBackPressed();

        // Cargar direcciones guardadas
        cargarDireccionesGuardadas();

        // Configurar listeners para los radio buttons
        radioHomeAddress.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedAddress = "home";
                radioWorkAddress.setChecked(false);
            }
        });

        radioWorkAddress.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedAddress = "work";
                radioHomeAddress.setChecked(false);
            }
        });

        // Configurar listeners para las tarjetas
        cardHomeAddress.setOnClickListener(v -> {
            radioHomeAddress.setChecked(true);
            selectedAddress = "home";
        });

        cardWorkAddress.setOnClickListener(v -> {
            radioWorkAddress.setChecked(true);
            selectedAddress = "work";
        });

        cardAddNewAddress.setOnClickListener(v -> {
            Intent intent = new Intent(this, activity_agregar_nueva_direccion.class);
            startActivityForResult(intent, 1004);
        });

        // Botón volver
        btnBackAddress.setOnClickListener(v -> {
            guardarSeleccion();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("address", selectedAddress);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        // Botón confirmar
        btnConfirmarAddress.setOnClickListener(v -> {
            guardarSeleccion();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("address", selectedAddress);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(activity_direccion.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(activity_direccion.this, Activity_carrito.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(activity_direccion.this, Activity_catalogo.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(activity_direccion.this, PerfilActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == 1004) {
                if (data != null && data.getBooleanExtra("address_added", false)) {
                    Toast.makeText(this, "Nueva dirección agregada exitosamente", Toast.LENGTH_SHORT).show();
                    cargarDireccionesGuardadas();
                }
            }
        }
    }

    private void configurarOnBackPressed() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                guardarSeleccion();
                Intent resultIntent = new Intent();
                resultIntent.putExtra("address", selectedAddress);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void guardarSeleccion() {
        SharedPreferences prefs = this.getSharedPreferences("app_lety", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("direccion_seleccionada", selectedAddress);

        if (!selectedAddress.equals("home") && !selectedAddress.equals("work")) {
            for (Map<String, Object> direccion : direccionesGuardadas) {
                if (direccion.get("id").equals(selectedAddress)) {
                    String direccionCompleta = (String) direccion.get("direccionCompleta");
                    editor.putString("direccion_completa", direccionCompleta);
                    break;
                }
            }
        } else {
            if (selectedAddress.equals("home")) {
                editor.putString("direccion_completa", "123 Main St, Apt 4B");
            } else if (selectedAddress.equals("work")) {
                editor.putString("direccion_completa", "456 Business Ave, Suite 200");
            }
        }

        editor.apply();
        android.util.Log.d("activity_direccion", "Dirección guardada: " + selectedAddress);
    }

    private void cargarDireccionesGuardadas() {
        if (username.isEmpty()) return;

        db.obtenerDirecciones(username, new DBconexion.CallbackDirecciones() {
            @Override
            public void onResult(List<Map<String, Object>> direcciones) {
                runOnUiThread(() -> {
                    direccionesGuardadas = direcciones;
                    mostrarDireccionesGuardadas();
                });
            }
        });
    }

    private void mostrarDireccionesGuardadas() {
        layoutDireccionesDinamicas.removeAllViews();
        if (direccionesGuardadas == null || direccionesGuardadas.isEmpty()) return;

        for (Map<String, Object> direccion : direccionesGuardadas) {
            crearCardDireccion(direccion);
        }
    }

    private void crearCardDireccion(Map<String, Object> direccion) {
        String nombre = (String) direccion.get("nombre");
        String direccionCompleta = (String) direccion.get("direccionCompleta");
        String id = (String) direccion.get("id");

        CardView cardView = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 8, 0, 8);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(24);
        cardView.setCardElevation(4);
        cardView.setCardBackgroundColor(getResources().getColor(android.R.color.white));

        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        linearLayout.setPadding(32, 32, 32, 32);
        linearLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(64, 64);
        imageParams.setMarginEnd(24);
        imageView.setLayoutParams(imageParams);
        imageView.setImageResource(android.R.drawable.ic_menu_edit);
        imageView.setColorFilter(getResources().getColor(android.R.color.darker_gray));

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.weight = 1;
        textLayout.setLayoutParams(textParams);

        TextView nombreTextView = new TextView(this);
        nombreTextView.setText(nombre);
        nombreTextView.setTextSize(16);
        nombreTextView.setTextColor(getResources().getColor(android.R.color.black));
        nombreTextView.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView direccionTextView = new TextView(this);
        direccionTextView.setText(direccionCompleta);
        direccionTextView.setTextSize(14);
        direccionTextView.setTextColor(getResources().getColor(android.R.color.darker_gray));
        LinearLayout.LayoutParams direccionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        direccionParams.topMargin = 8;
        direccionTextView.setLayoutParams(direccionParams);

        RadioButton radioButton = new RadioButton(this);

        textLayout.addView(nombreTextView);
        textLayout.addView(direccionTextView);
        linearLayout.addView(imageView);
        linearLayout.addView(textLayout);
        linearLayout.addView(radioButton);
        cardView.addView(linearLayout);

        cardView.setOnClickListener(v -> {
            radioButton.setChecked(true);
            selectedAddress = id;
        });

        radioButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedAddress = id;
                desmarcarOtrosRadioButtons(radioButton);
            }
        });

        layoutDireccionesDinamicas.addView(cardView);
    }

    private void desmarcarOtrosRadioButtons(RadioButton radioButtonActual) {
        radioHomeAddress.setChecked(false);
        radioWorkAddress.setChecked(false);

        for (int i = 0; i < layoutDireccionesDinamicas.getChildCount(); i++) {
            CardView cardView = (CardView) layoutDireccionesDinamicas.getChildAt(i);
            LinearLayout linearLayout = (LinearLayout) cardView.getChildAt(0);
            RadioButton radioButton = (RadioButton) linearLayout.getChildAt(2);

            if (radioButton != radioButtonActual) {
                radioButton.setChecked(false);
            }
        }
    }
}
