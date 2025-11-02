package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class activity_payment extends AppCompatActivity {

    private ImageButton btnBackPaymentMethod;
    private RadioButton radioCreditCard, radioCash, radioPayPal;
    private View cardCreditCard, cardCash, cardPayPal;
    private CardView cardAddNewCard;
    private Button btnConfirmarPaymentMethod;
    private BottomNavigationView bottomNav;

    private String selectedPaymentMethod = "credit_card";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));

        setContentView(R.layout.activity_payment);

        // Inicializar vistas
        btnBackPaymentMethod = findViewById(R.id.btnBackPaymentMethod);
        radioCreditCard = findViewById(R.id.radioCreditCard);
        radioCash = findViewById(R.id.radioCash);
        radioPayPal = findViewById(R.id.radioPayPal);
        cardCreditCard = findViewById(R.id.cardCreditCard);
        cardCash = findViewById(R.id.cardCash);
        cardPayPal = findViewById(R.id.cardPayPal);
        cardAddNewCard = findViewById(R.id.cardAddNewCard);
        // En perfil solo mostramos métodos; no hay botón de confirmar en este layout
        bottomNav = findViewById(R.id.bottomNavigationPaymentMethod);

        // Configurar listeners para los radio buttons
        radioCreditCard.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPaymentMethod = "credit_card";
                radioCash.setChecked(false);
                radioPayPal.setChecked(false);
            }
        });

        radioCash.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPaymentMethod = "cash";
                radioCreditCard.setChecked(false);
                radioPayPal.setChecked(false);
            }
        });

        radioPayPal.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPaymentMethod = "paypal";
                radioCreditCard.setChecked(false);
                radioCash.setChecked(false);
            }
        });

        // Configurar listeners para las tarjetas
        cardCreditCard.setOnClickListener(v -> {
            radioCreditCard.setChecked(true);
            selectedPaymentMethod = "credit_card";
        });

        cardCash.setOnClickListener(v -> {
            radioCash.setChecked(true);
            selectedPaymentMethod = "cash";
        });

        cardPayPal.setOnClickListener(v -> {
            radioPayPal.setChecked(true);
            selectedPaymentMethod = "paypal";
        });

        // Botón agregar nueva tarjeta
        cardAddNewCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, agregar_tarjeta.class);
            startActivityForResult(intent, 1003);
        });

        // Botón volver
        btnBackPaymentMethod.setOnClickListener(v -> {
            guardarSeleccion();
            Intent resultIntent = new Intent();
            resultIntent.putExtra("payment_method", selectedPaymentMethod);
            setResult(RESULT_OK, resultIntent);
            finish();
        });

        // Sin botón confirmar en esta variante

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(activity_payment.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(activity_payment.this, Activity_carrito.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(activity_payment.this, Activity_catalogo.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(activity_payment.this, PerfilActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
        
        // Configurar manejo del botón back
        configurarOnBackPressed();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == 1003) {
                if (data != null && data.getBooleanExtra("card_added", false)) {
                    Toast.makeText(this, "Nueva tarjeta agregada exitosamente", Toast.LENGTH_SHORT).show();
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
                resultIntent.putExtra("payment_method", selectedPaymentMethod);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void guardarSeleccion() {
        SharedPreferences prefs = this.getSharedPreferences("app_lety", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("metodo_pago_seleccionado", selectedPaymentMethod);
        editor.apply();
        android.util.Log.d("activity_payment", "Método de pago guardado: " + selectedPaymentMethod);
    }
}
