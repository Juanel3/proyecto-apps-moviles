package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Connetion.DBconexion;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Activity_carrito extends AppCompatActivity {

    private RecyclerView recyclerCarrito;
    private TextView txtSubtotal, txtEnvio, txtTotal;
    private Button btnPagar;
    private ImageButton btnBack;
    private android.view.View layoutCarritoVacio;
    private android.view.View layoutResumenCarrito;
    private Activity_item_carrito adapter;
    private List<Carrito_item> itemsCarrito;
    private List<Carrito_grupo_item> itemsAgrupados;
    private DBconexion db;
    private String username;
    
    private static final double COSTO_ENVIO = 50.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carrito);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }

        // Inicializar vistas
        recyclerCarrito = findViewById(R.id.recyclerCarrito);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtEnvio = findViewById(R.id.txtEnvio);
        txtTotal = findViewById(R.id.txtTotal);
        btnPagar = findViewById(R.id.btnPagar);
        btnBack = findViewById(R.id.btnBackCarrito);
        layoutCarritoVacio = findViewById(R.id.layoutCarritoVacio);
        layoutResumenCarrito = findViewById(R.id.layoutResumenCarrito);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationCarrito);

        // Configurar RecyclerView
        recyclerCarrito.setLayoutManager(new LinearLayoutManager(this));
        itemsCarrito = new ArrayList<>();
        itemsAgrupados = new ArrayList<>();
        
        adapter = new Activity_item_carrito(itemsCarrito, 
            (item, position, newQuantity) -> {
                // Listener para cambio de cantidad
                actualizarCantidadEnFirebase(item, newQuantity);
                calcularTotales();
            },
            (item, position) -> {
                // Listener para eliminación
                mostrarDialogoEliminar(item, position);
            });
        recyclerCarrito.setAdapter(adapter);

        // Obtener usuario logueado
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        username = prefs.getString("username", "");

        // Inicializar BD
        db = new DBconexion();

        // Botón volver
        btnBack.setOnClickListener(v -> finish());

        // Botón pagar
        btnPagar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                procesarPago();
            }
        });

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_carrito);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(Activity_carrito.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                // Ya estamos en el carrito
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                Intent intent = new Intent(Activity_carrito.this, Activity_catalogo.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(Activity_carrito.this, PerfilActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

        // Cargar pedidos
        cargarPedidos();
    }

    private void cargarPedidos() {
        android.util.Log.d("Activity_carrito", "Iniciando carga de pedidos para usuario: " + username);
        
        if (username.isEmpty()) {
            android.util.Log.w("Activity_carrito", "Usuario vacío, no se pueden cargar pedidos");
            Toast.makeText(this, "No estás logueado", Toast.LENGTH_SHORT).show();
            return;
        }

        android.util.Log.d("Activity_carrito", "Llamando a obtenerPedidosUsuario...");
        db.obtenerPedidosUsuario(username, pedidos -> {
            android.util.Log.d("Activity_carrito", "Callback recibido con " + pedidos.size() + " pedidos");
            runOnUiThread(() -> {
                itemsCarrito.clear();
                
                android.util.Log.d("Activity_carrito", "Pedidos recibidos: " + pedidos.size());
                
                if (pedidos.isEmpty()) {
                    mostrarCarritoVacio(true);
                } else {
                    // Convertir los pedidos de Firebase a Carrito_items
                    for (Map<String, Object> pedido : pedidos) {
                        String id = (String) pedido.get("id");
                        String productos = (String) pedido.get("productos");
                        double total = 0;
                        
                        android.util.Log.d("Activity_carrito", "Procesando pedido: " + productos);
                        
                        // Obtener el total
                        Object totalObj = pedido.get("total");
                        if (totalObj instanceof Double) {
                            total = (Double) totalObj;
                        } else if (totalObj instanceof Long) {
                            total = ((Long) totalObj).doubleValue();
                        }
                        
                        // Obtener el ID de la imagen (si existe)
                        int imagenId = 0;
                        Object imagenObj = pedido.get("imagenResId");
                        if (imagenObj instanceof Long) {
                            imagenId = ((Long) imagenObj).intValue();
                        } else if (imagenObj instanceof Integer) {
                            imagenId = (Integer) imagenObj;
                        }
                        
                        // Parsear el string de productos (formato: "2 x Pastel de chocolate")
                        if (productos != null && !productos.isEmpty()) {
                            String[] partes = productos.split(" x ", 2);
                            int cantidad = 1;
                            String nombre = productos;
                            
                            if (partes.length == 2) {
                                try {
                                    cantidad = Integer.parseInt(partes[0].trim());
                                    nombre = partes[1].trim();
                                } catch (NumberFormatException e) {
                                    android.util.Log.e("Activity_carrito", "Error parseando cantidad", e);
                                }
                            }
                            
                            double precioUnitario = cantidad > 0 ? total / cantidad : 0;
                            
                            // Si no hay imagen guardada, intentar obtenerla por el nombre
                            if (imagenId == 0) {
                                imagenId = obtenerImagenProducto(nombre);
                            }
                            
                            Carrito_item item = new Carrito_item(id, nombre, precioUnitario, cantidad, imagenId);
                            itemsCarrito.add(item);
                            
                            android.util.Log.d("Activity_carrito", "Item agregado: " + nombre + ", cantidad: " + cantidad + ", precio: " + precioUnitario + ", imagen: " + imagenId);
                        }
                    }
                    
                    android.util.Log.d("Activity_carrito", "Total items en carrito: " + itemsCarrito.size());
                    
                    // Agrupar productos por tipo
                    agruparProductosPorTipo();
                    
                    mostrarCarritoVacio(false);
                    adapter.updateData(itemsCarrito);
                    calcularTotales();
                }
            });
        });
    }

    /**
     * Agrupa los productos del carrito por tipo
     */
    private void agruparProductosPorTipo() {
        itemsAgrupados.clear();
        
        // Crear un mapa para agrupar por tipo
        Map<String, Carrito_grupo_item> grupos = new java.util.HashMap<>();
        
        for (Carrito_item item : itemsCarrito) {
            String tipo = item.getTipoProducto();
            
            if (grupos.containsKey(tipo)) {
                // Si ya existe el grupo, agregar el producto
                grupos.get(tipo).agregarItem(item);
            } else {
                // Crear nuevo grupo
                Carrito_grupo_item nuevoGrupo = new Carrito_grupo_item(tipo, tipo);
                nuevoGrupo.agregarItem(item);
                grupos.put(tipo, nuevoGrupo);
            }
        }
        
        // Convertir el mapa a lista
        itemsAgrupados.addAll(grupos.values());
        
        android.util.Log.d("Activity_carrito", "Productos agrupados en " + itemsAgrupados.size() + " tipos");
    }

    private void mostrarCarritoVacio(boolean vacio) {
        if (vacio) {
            recyclerCarrito.setVisibility(View.GONE);
            layoutCarritoVacio.setVisibility(View.VISIBLE);
            layoutResumenCarrito.setVisibility(View.GONE);
        } else {
            recyclerCarrito.setVisibility(View.VISIBLE);
            layoutCarritoVacio.setVisibility(View.GONE);
            layoutResumenCarrito.setVisibility(View.VISIBLE);
        }
    }

    private void calcularTotales() {
        double subtotal = 0;
        for (Carrito_item item : itemsCarrito) {
            subtotal += item.getSubtotal();
        }
        
        double envio = subtotal > 0 ? COSTO_ENVIO : 0;
        double total = subtotal + envio;
        
        txtSubtotal.setText(formatCurrency(subtotal));
        txtEnvio.setText("+ " + formatCurrency(envio));
        txtTotal.setText(formatCurrency(total));
    }


    private void actualizarCantidadEnFirebase(Carrito_item item, int nuevaCantidad) {
        db.actualizarCantidadPedido(item.getId(), item.getNombre(), nuevaCantidad, item.getPrecio(), success -> {
            if (!success) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error al actualizar cantidad", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void procesarPago() {
        if (itemsCarrito.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calcular totales
        double subtotal = 0;
        for (Carrito_item item : itemsCarrito) {
            subtotal += item.getSubtotal();
        }
        double total = subtotal + COSTO_ENVIO;

        // Navegar a CheckoutActivity con los datos del pedido
        Intent intent = new Intent(Activity_carrito.this, activity_checkout.class);
        intent.putExtra("subtotal", subtotal);
        intent.putExtra("envio", COSTO_ENVIO);
        intent.putExtra("total", total);
        
        startActivity(intent);
    }

    private int obtenerImagenProducto(String nombre) {
        // Mapear nombres de productos a sus imágenes
        nombre = nombre.toLowerCase();
        
        // Pasteles populares
        if (nombre.contains("fresas 3 leches") || nombre.contains("fresas tres leches")) {
            return R.drawable.pastel_popular4;
        } else if (nombre.contains("rollo de mango")) {
            return R.drawable.pastel_popular3;
        } else if (nombre.contains("milky way") && !nombre.contains("cachito") && !nombre.contains("nevado")) {
            return R.drawable.pastel_popular2;
        } else if (nombre.contains("canasta de fresas")) {
            return R.drawable.pastel_popular1;
        }
        
        // Pasteles de coco
        else if (nombre.contains("coco") && !nombre.contains("cachito")) {
            return R.drawable.pastel_coco;
        }
        
        // Pasteles de 3 leches
        else if (nombre.contains("chocolate 3 leches") || nombre.contains("chocolate tres leches")) {
            return R.drawable.pastel3leches_chocolate;
        } else if (nombre.contains("3 leches combinado") || nombre.contains("tres leches combinado")) {
            return R.drawable.pastel3leches_combinado;
        } else if (nombre.contains("fresa 3 leches") || nombre.contains("fresa tres leches")) {
            return R.drawable.pastel3leches_fresa;
        }
        
        // Pasteles con fresas
        else if (nombre.contains("fresas con crema")) {
            return R.drawable.pastelfresasconcrema;
        }
        
        // Pasteles nevados
        else if (nombre.contains("nevado crunch rocks")) {
            return R.drawable.pastelnevado_crunchrocks;
        } else if (nombre.contains("nevado de fresa")) {
            return R.drawable.pastelnevado_fresa;
        } else if (nombre.contains("nevado milky way")) {
            return R.drawable.pastelnevado_milkyway;
        } else if (nombre.contains("nevado nuez")) {
            return R.drawable.pastelnevado_nuez;
        } else if (nombre.contains("nevado oreo")) {
            return R.drawable.pastelnevado_oreo;
        }
        
        // Pasteles especiales
        else if (nombre.contains("carlos v")) {
            return R.drawable.pastelcarlosv;
        } else if (nombre.contains("combinado")) {
            return R.drawable.pastelcombinado;
        } else if (nombre.contains("cubano")) {
            return R.drawable.pastelcubano_1;
        } else if (nombre.contains("zebra")) {
            return R.drawable.pastelzebra;
        }
        
        // ======= LETYCACHITOS =======
        else if (nombre.contains("cachitos de chocolate") || nombre.contains("cachito chocolate")) {
            return R.drawable.letycachito_chocolate;
        } else if (nombre.contains("cachitos de mostacho") || nombre.contains("cachito mostacho")) {
            return R.drawable.letycachito_mostacho;
        } else if (nombre.contains("cachitos de navidad") || nombre.contains("cachito navidad")) {
            return R.drawable.letycachito_navidad;
        } else if (nombre.contains("cachitos de tropical") || nombre.contains("cachito tropical")) {
            return R.drawable.letycachito_tropical;
        } else if (nombre.contains("cachitos de frutas") || nombre.contains("cachitos frutas")) {
            return R.drawable.letycachitos_frutas;
        } else if (nombre.contains("cachitos relleno de chocolate") || nombre.contains("cachito relleno")) {
            return R.drawable.letycachito_chocolate2;
        }
        
        // ======= REPOSTERÍA =======
        else if (nombre.contains("pan de muerto gloria")) {
            return R.drawable.reposteria1;
        } else if (nombre.contains("pan tradicional 5 piezas") || nombre.contains("pan tradicional")) {
            return R.drawable.reposteria2;
        } else if (nombre.contains("pan cubierto milkyway") || nombre.contains("pan cubierto")) {
            return R.drawable.reposteria3;
        } else if (nombre.contains("panque de platano") || nombre.contains("panque platano")) {
            return R.drawable.reposteria6;
        } else if (nombre.contains("panque chocochips")) {
            return R.drawable.reposteria4;
        } else if (nombre.contains("charola pasta fina") || nombre.contains("pasta fina de temporada")) {
            return R.drawable.reposteria5;
        }
        
        // ======= PASTELES PARA EVENTOS =======
        else if (nombre.contains("pastel de cumpleaños") || nombre.contains("pastel cumpleaños")) {
            return R.drawable.pastel_evento;
        } else if (nombre.contains("pastel bautizo")) {
            return R.drawable.evento1;
        } else if (nombre.contains("pastel xv años") || nombre.contains("pastel xv")) {
            return R.drawable.evento2;
        } else if (nombre.contains("pastel graduacion") || nombre.contains("pastel graduación")) {
            return R.drawable.evento3;
        } else if (nombre.contains("pastel quinceaños")) {
            return R.drawable.evento4;
        } else if (nombre.contains("pastel aniversario")) {
            return R.drawable.evento5;
        }
        
        // Otros productos
        else if (nombre.contains("nevadito milky way")) {
            return R.drawable.nevadito_milkyway;
        } else if (nombre.contains("galletas")) {
            return R.drawable.galletas_charola;
        } else if (nombre.contains("pay de fresa")) {
            return R.drawable.paydefresa_chico;
        }
        
        // Imagen por defecto
        else {
            return R.drawable.sample_cake;
        }
    }

    private void mostrarDialogoEliminar(Carrito_item item, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Estás seguro de que quieres eliminar \"" + item.getNombre() + "\" del carrito?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarItemDelCarrito(item, position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarItemDelCarrito(Carrito_item item, int position) {
        // Eliminar de Firebase
        db.eliminarPedido(item.getId(), success -> {
            runOnUiThread(() -> {
                if (success) {
                    // Eliminar de la lista local
                    itemsCarrito.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, itemsCarrito.size());
                    
                    // Recalcular totales
                    calcularTotales();
                    
                    // Si no hay items, mostrar carrito vacío
                    if (itemsCarrito.isEmpty()) {
                        mostrarCarritoVacio(true);
                    }
                    
                    Toast.makeText(this, "Producto eliminado del carrito", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error al eliminar el producto", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private String formatCurrency(double value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return format.format(value);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar pedidos al volver a la actividad
        cargarPedidos();
    }
}