package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.Connetion.DBconexion;

import java.text.NumberFormat;
import java.util.Locale;

public class Agregar_producto extends AppCompatActivity {

    private int cantidad = 1;
    private String nombre;
    private double precio;
    private String descripcion; // ← NUEVA VARIABLE
    private int imagenId; // ← Guardar imagenId como variable de instancia

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_producto);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageButton btnFavorito = findViewById(R.id.btnFavorito);
        if (btnFavorito != null) {
            btnFavorito.setOnClickListener(v ->
                    Toast.makeText(this, "Añadido a favoritos", Toast.LENGTH_SHORT).show());
        }

        // Obtener datos del Intent
        Intent intent = getIntent();
        nombre = intent.getStringExtra("nombre");
        precio = intent.getDoubleExtra("precio", 0.0);
        imagenId = intent.getIntExtra("imagen", -1); // ← Guardar en variable de instancia
        descripcion = intent.getStringExtra("descripcion"); // ← OBTENER DESCRIPCIÓN

        // Vistas
        TextView txtNombre = findViewById(R.id.txtNombre);
        TextView txtPrecio = findViewById(R.id.txtPrecio);
        TextView txtRating = findViewById(R.id.txtRating);
        TextView txtCantidad = findViewById(R.id.txtCantidad);
        TextView txtDescripcion = findViewById(R.id.txtDescripcion); // ← NUEVA VISTA
        ImageView imgProducto = findViewById(R.id.imgProducto);
        Button btnMas = findViewById(R.id.btnMas);
        Button btnMenos = findViewById(R.id.btnMenos);
        Button btnAñadir = findViewById(R.id.btnAñadir);

        // Asignar datos
        if (txtNombre != null) txtNombre.setText(nombre);
        if (txtPrecio != null) txtPrecio.setText(formatCurrency(precio));
        if (txtRating != null) txtRating.setText("⭐⭐⭐⭐⭐");
        if (txtCantidad != null) txtCantidad.setText(String.valueOf(cantidad));
        if (txtDescripcion != null) {
            if (descripcion != null && !descripcion.isEmpty()) {
                txtDescripcion.setText(descripcion);
            } else {
                txtDescripcion.setText("Descripción no disponible.");
            }
        }
        if (imagenId != -1 && imgProducto != null) imgProducto.setImageResource(imagenId);

        // Botón +
        if (btnMas != null) {
            btnMas.setOnClickListener(v -> {
                cantidad++;
                txtCantidad.setText(String.valueOf(cantidad));
            });
        }

        // Botón -
        if (btnMenos != null) {
            btnMenos.setOnClickListener(v -> {
                if (cantidad > 1) {
                    cantidad--;
                    txtCantidad.setText(String.valueOf(cantidad));
                }
            });
        }

        // Botón AÑADIR → GUARDAR EN FIREBASE Y REDIRIGIR
        if (btnAñadir != null) {
            btnAñadir.setOnClickListener(v -> {
                SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
                String username = prefs.getString("username", "");

                if (username.isEmpty()) {
                    Toast.makeText(this, "No estás logueado", Toast.LENGTH_SHORT).show();
                    return;
                }

                String productos = cantidad + " x " + nombre;
                double total = precio * cantidad;
                String estado = "pendiente";

                android.util.Log.d("Agregar_producto", "Guardando pedido - Usuario: " + username + ", Productos: " + productos + ", Total: " + total + ", Imagen: " + imagenId);

                DBconexion db = new DBconexion();
                db.guardarPedido(username, productos, total, estado, imagenId, new DBconexion.CallbackBoolean() {
                    @Override
                    public void onResult(boolean success) {
                        android.util.Log.d("Agregar_producto", "Callback recibido - Success: " + success);
                        runOnUiThread(() -> {
                            if (success) {
                                android.util.Log.d("Agregar_producto", "Pedido guardado exitosamente, navegando a MainPrincipal");
                                Toast.makeText(Agregar_producto.this, "Producto añadido al carrito", Toast.LENGTH_SHORT).show();
                                // Navegar de vuelta a MainPrincipal
                                Intent intent = new Intent(Agregar_producto.this, MainPrincipal.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            } else {
                                android.util.Log.e("Agregar_producto", "Error al guardar el pedido");
                                Toast.makeText(Agregar_producto.this, "Error al guardar el pedido", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            });
        }
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return format.format(value);
    }
}