package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.util.Locale;

public class activity_checkout extends AppCompatActivity {

    private TextView txtSubtotalCheckout, txtEnvioCheckout, txtTotalCheckout;
    private Button btnPagar;
    private ImageButton btnBackCheckout;
    private CardView cardDeliveryInfo, cardPaymentMethod, cardAddCoupon;
    private BottomNavigationView bottomNav;

    private double subtotal, envio, total;
    private String selectedPaymentMethod = "credit_card";
    private String selectedAddress = "home";
    private String direccionEntrega = "123 Main St, Apt 4B";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.brown, null));

        setContentView(R.layout.activity_checkout);

        // Inicializar vistas
        txtSubtotalCheckout = findViewById(R.id.txtSubtotalCheckout);
        txtEnvioCheckout = findViewById(R.id.txtEnvioCheckout);
        txtTotalCheckout = findViewById(R.id.txtTotalCheckout);
        btnPagar = findViewById(R.id.btnPagar);
        btnBackCheckout = findViewById(R.id.btnBackCheckout);
        cardDeliveryInfo = findViewById(R.id.cardDeliveryInfo);
        cardPaymentMethod = findViewById(R.id.cardPaymentMethod);
        cardAddCoupon = findViewById(R.id.cardAddCoupon);
        bottomNav = findViewById(R.id.bottomNavigationCheckout);

        // Obtener datos del intent
        Intent intent = getIntent();
        subtotal = intent.getDoubleExtra("subtotal", 0.0);
        envio = intent.getDoubleExtra("envio", 0.0);
        total = intent.getDoubleExtra("total", 0.0);

        // Cargar preferencias guardadas
        cargarPreferenciasGuardadas();

        // Mostrar los totales
        mostrarTotales();

        // Configurar listeners para las tarjetas
        cardDeliveryInfo.setOnClickListener(v -> {
            Intent addressIntent = new Intent(this, activity_agregar_nueva_direccion.class);
            startActivityForResult(addressIntent, 1001);
        });

        cardPaymentMethod.setOnClickListener(v -> {
            Intent paymentIntent = new Intent(this, activity_payment.class);
            startActivityForResult(paymentIntent, 1002);
        });

        cardAddCoupon.setOnClickListener(v -> {
            Toast.makeText(this, "Función de cupones próximamente", Toast.LENGTH_SHORT).show();
        });

        // Botón volver
        btnBackCheckout.setOnClickListener(v -> finish());

        // Botón pagar
        btnPagar.setOnClickListener(v -> procesarPago());

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                startActivity(new Intent(activity_checkout.this, MainPrincipal.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                startActivity(new Intent(activity_checkout.this, Activity_carrito.class));
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                startActivity(new Intent(activity_checkout.this, Activity_catalogo.class));
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                startActivity(new Intent(activity_checkout.this, PerfilActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == 1001) { // AddressActivity
                if (data != null) {
                    selectedAddress = data.getStringExtra("address");
                    Toast.makeText(this, "Dirección actualizada", Toast.LENGTH_SHORT).show();
                    guardarPreferencias();
                }
            } else if (requestCode == 1002) { // PaymentMethodActivity
                if (data != null) {
                    selectedPaymentMethod = data.getStringExtra("payment_method");
                    Toast.makeText(this, "Método de pago actualizado", Toast.LENGTH_SHORT).show();
                    guardarPreferencias();
                }
            }
        }
    }

    private void guardarPreferencias() {
        SharedPreferences prefs = this.getSharedPreferences("app_lety", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("metodo_pago_seleccionado", selectedPaymentMethod);
        editor.putString("direccion_seleccionada", selectedAddress);
        editor.apply();
    }

    private void cargarPreferenciasGuardadas() {
        SharedPreferences prefs = this.getSharedPreferences("app_lety", MODE_PRIVATE);
        selectedPaymentMethod = prefs.getString("metodo_pago_seleccionado", "credit_card");
        selectedAddress = prefs.getString("direccion_seleccionada", "home");
        direccionEntrega = prefs.getString("direccion_completa", "123 Main St, Apt 4B");
    }

    private void mostrarTotales() {
        txtSubtotalCheckout.setText(formatCurrency(subtotal));
        txtEnvioCheckout.setText("+ " + formatCurrency(envio));
        txtTotalCheckout.setText(formatCurrency(total));
    }

    private void procesarPago() {
        String paymentText = "";
        switch (selectedPaymentMethod) {
            case "credit_card":
                paymentText = "Tarjeta de Crédito";
                break;
            case "cash":
                paymentText = "Efectivo";
                break;
            case "paypal":
                paymentText = "PayPal";
                break;
        }

        String addressText = selectedAddress.equals("home") ? "Casa" : "Trabajo";

        Toast.makeText(this, "Procesando pago con " + paymentText + " a " + addressText, Toast.LENGTH_SHORT).show();

        // Intent simple para ir a tracking
        Intent intent = new Intent(this, activity_tracking.class);
        startActivity(intent);
        finish();
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return format.format(value);
    }
}
