package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Arrays;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import com.example.myapplication.Connetion.DBconexion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import android.view.View;

public class MainPrincipal extends AppCompatActivity {

    // Método auxiliar para crear productos fácilmente
    private Product crearProducto(String nombre, double precio, int imagenResId, String descripcionCorta) {
        return new Product(nombre, precio, imagenResId, descripcionCorta);
    }

    RecyclerView recyclerPopulares, recyclerPasteles;
    item_producto adapterPasteles;
    EditText searchBar;
    MaterialButton btnOrderNow, btnVerSeguimiento, btnPedidoEntregado;
    android.view.View cardSeguimiento;
    TextView txtTiempoRestante;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado para respetar safe area
        configurarBarraEstado();
        
        setContentView(R.layout.activity_main_principal);

        // Verificar sesión de usuario
        verificarSesionUsuario();

        // Inicializar vistas
        inicializarVistas();

        // Configurar RecyclerViews
        configurarRecyclerViews();

        // Cargar datos
        cargarDatosProductos();

        // Configurar botón de seguimiento
        configurarBotonSeguimiento();

        // Video de YouTube solo si logueado
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String username = prefs.getString("username", null);
        if (username != null && !username.isEmpty()) {
            // No hay bloque dedicado a inicializar el reproductor de YouTube ni nada de video.
        }
    }

    private void configurarBotonSeguimiento() {
        // Verificar si se debe mostrar el botón de seguimiento
        Intent intent = getIntent();
        boolean mostrarSeguimiento = intent.getBooleanExtra("mostrar_seguimiento", false);
        
        // También verificar en SharedPreferences
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        boolean mostrarSeguimientoPrefs = prefs.getBoolean("mostrar_seguimiento", false);
        
        if (mostrarSeguimiento || mostrarSeguimientoPrefs) {
            cardSeguimiento.setVisibility(android.view.View.VISIBLE);
            
            // Guardar el flag en SharedPreferences para persistencia
            if (mostrarSeguimiento) {
                prefs.edit().putBoolean("mostrar_seguimiento", true).apply();
            }
            
            // Configurar listener del botón "Ver Seguimiento"
            btnVerSeguimiento.setOnClickListener(v -> {
                Intent seguimientoIntent = new Intent(MainPrincipal.this, activity_delivery_maps.class);
                startActivity(seguimientoIntent);
            });
            
            // Configurar listener del botón "Pedido Entregado"
            btnPedidoEntregado.setOnClickListener(v -> {
                confirmarPedidoEntregado();
            });
        } else {
            cardSeguimiento.setVisibility(android.view.View.GONE);
        }
    }

    private void confirmarPedidoEntregado() {
        // Mostrar diálogo de confirmación
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmar Entrega")
                .setMessage("¿Confirmas que tu pedido ha sido entregado?")
                .setPositiveButton("Sí, Entregado", (dialog, which) -> {
                    // Primero guardar el pedido como entregado en Firebase
                    guardarPedidoEntregado();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void guardarPedidoEntregado() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String username = prefs.getString("username", "");
        
        if (!username.isEmpty()) {
            DBconexion db = new DBconexion();
            
            // Primero obtener los pedidos pendientes para guardarlos como entregados
            db.obtenerPedidosUsuario(username, pedidos -> {
                if (!pedidos.isEmpty()) {
                    // Guardar cada pedido como entregado
                    guardarPedidosComoEntregados(pedidos, username);
                } else {
                    // Si no hay pedidos pendientes, solo limpiar la UI
                    limpiarUI();
                }
            });
        } else {
            limpiarUI();
        }
    }

    private void guardarPedidosComoEntregados(List<Map<String, Object>> pedidos, String username) {
        DBconexion db = new DBconexion();
        int totalPedidos = pedidos.size();
        final int[] procesados = {0};
        
        for (Map<String, Object> pedido : pedidos) {
            String productos = (String) pedido.get("productos");
            double total = 0;
            
            // Obtener el total
            Object totalObj = pedido.get("total");
            if (totalObj instanceof Double) {
                total = (Double) totalObj;
            } else if (totalObj instanceof Long) {
                total = ((Long) totalObj).doubleValue();
            }
            
            // Obtener el ID de la imagen (si existe)
            int imagenId = R.drawable.sample_cake; // Imagen por defecto
            Object imagenObj = pedido.get("imagenResId");
            if (imagenObj instanceof Long) {
                imagenId = ((Long) imagenObj).intValue();
            } else if (imagenObj instanceof Integer) {
                imagenId = (Integer) imagenObj;
            }
            
            // Guardar como pedido entregado
            db.guardarPedido(username, productos, total, "entregado", imagenId, success -> {
                procesados[0]++;
                if (procesados[0] == totalPedidos) {
                    // Todos los pedidos guardados como entregados, ahora limpiar los pendientes
                    limpiarPedidosPendientes();
                }
            });
        }
    }

    private void limpiarPedidosPendientes() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String username = prefs.getString("username", "");
        if (!username.isEmpty()) {
            DBconexion db = new DBconexion();
            db.eliminarTodosPedidosPendientes(username, success -> {
                if (success) {
                    android.util.Log.d("MainPrincipal", "Pedidos pendientes eliminados después de guardar como entregados");
                    // Limpiar la UI después de guardar todo
                    limpiarUI();
                } else {
                    android.util.Log.e("MainPrincipal", "Error al limpiar pedidos pendientes");
                    limpiarUI(); // Limpiar UI de todas formas
                }
            });
        } else {
            limpiarUI();
        }
    }

    private void limpiarUI() {
        // Ocultar la tarjeta de seguimiento
        cardSeguimiento.setVisibility(android.view.View.GONE);
        
        // Limpiar campos de la interfaz
        limpiarCamposInterfaz();
        
        // Limpiar el flag de seguimiento para que no se muestre de nuevo
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        prefs.edit().remove("mostrar_seguimiento").apply();
        
        // Mostrar mensaje de confirmación
        Toast.makeText(this, "¡Pedido entregado exitosamente!", Toast.LENGTH_LONG).show();
        
        // No recargar la actividad, solo ocultar la tarjeta
        // recreate(); // Comentado para evitar que se muestre de nuevo
    }

    private void limpiarCamposInterfaz() {
        // Limpiar barra de búsqueda
        if (searchBar != null) {
            searchBar.setText("");
        }
        
        // Limpiar cualquier estado de filtros
        // (Si tienes botones de categorías seleccionados, aquí los resetearías)
        
        // Limpiar cualquier estado de productos seleccionados
        // (Si tienes algún estado de selección, aquí lo limpiarías)
        
        android.util.Log.d("MainPrincipal", "Campos de interfaz limpiados");
    }

    private List<Product> obtenerTodosLosProductos() {
        List<Product> lista = new ArrayList<>();
        lista.add(crearProducto("Pastel de fresas", 280, R.drawable.sample_cake, "Pastel suave con fresas frescas."));
        lista.add(crearProducto("Galletas decoradas", 120, R.drawable.sample_cake, "Galletas artesanales decoradas a mano."));
        lista.add(crearProducto("Cupcakes surtidos", 180, R.drawable.sample_cake, "Pack de 6 cupcakes con sabores variados."));
        lista.add(crearProducto("Pastel de cumpleaños", 320, R.drawable.sample_cake, "Pastel personalizado para cumpleaños."));
        return lista;
    }

    private List<Product> obtenerSoloPasteles() {
        List<Product> lista = new ArrayList<>();
        lista.add(crearProducto("Pastel de fresas", 280, R.drawable.sample_cake, "Pastel suave con fresas frescas."));
        lista.add(crearProducto("Pastel de chocolate", 280, R.drawable.sample_cake, "Pastel de chocolate intenso con ganache."));
        lista.add(crearProducto("Pastel de coco", 280, R.drawable.sample_cake, "Pastel de vainilla con coco rallado."));
        return lista;
    }

    private List<Product> obtenerSoloReposteria() {
        List<Product> lista = new ArrayList<>();
        lista.add(crearProducto("Galletas decoradas", 120, R.drawable.sample_cake, "Galletas artesanales decoradas a mano."));
        lista.add(crearProducto("Cupcakes surtidos", 180, R.drawable.sample_cake, "Pack de 6 cupcakes con sabores variados."));
        lista.add(crearProducto("Brownies", 150, R.drawable.sample_cake, "Brownies clásicos con nueces y chocolate."));
        return lista;
    }

    private List<Product> obtenerSoloEventos() {
        List<Product> lista = new ArrayList<>();
        lista.add(crearProducto("Pastel de cumpleaños", 320, R.drawable.sample_cake, "Pastel personalizado para cumpleaños."));
        lista.add(crearProducto("Pastel bodas", 450, R.drawable.sample_cake, "Pastel elegante de varios pisos."));
        lista.add(crearProducto("Pastel XV años", 400, R.drawable.sample_cake, "Pastel temático para quinceañeras."));
        return lista;
    }



    private void configurarBarraEstado() {
        Window window = getWindow();
        
        // Configurar barra de estado café
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
    }

    private void verificarSesionUsuario() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String username = prefs.getString("username", null);
        
        if (username == null || username.isEmpty()) {
            // No hay sesión activa, redirigir al login
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void inicializarVistas() {
        recyclerPopulares = findViewById(R.id.recyclerPopulares);
        recyclerPasteles = findViewById(R.id.recyclerPasteles);
        searchBar = findViewById(R.id.searchBar);
        btnOrderNow = findViewById(R.id.btn_order_now);
        cardSeguimiento = findViewById(R.id.cardSeguimiento);
        btnVerSeguimiento = findViewById(R.id.btnVerSeguimiento);
        btnPedidoEntregado = findViewById(R.id.btnPedidoEntregado);
        txtTiempoRestante = findViewById(R.id.txtTiempoRestante);
    }

    private void configurarRecyclerViews() {
        // Configurar RecyclerView de Populares (horizontal)
        LinearLayoutManager layoutManagerPopulares = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerPopulares.setLayoutManager(layoutManagerPopulares);
        recyclerPopulares.setHasFixedSize(false); // Permitir cálculo dinámico de altura
        recyclerPopulares.setNestedScrollingEnabled(false);
        
        // Configurar RecyclerView de Pasteles (grid responsive)
        // Calcular número de columnas según el tamaño de pantalla
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int dpWidth = (int) (screenWidth / density);
        
        // Configuración responsive
        int columnCount;
        if (dpWidth < 600) {
            columnCount = 2; // Móviles
        } else if (dpWidth < 960) {
            columnCount = 3; // Tablets
        } else {
            columnCount = 4; // Pantallas grandes
        }
        
        GridLayoutManager layoutManagerPasteles = new GridLayoutManager(this, columnCount);
        recyclerPasteles.setLayoutManager(layoutManagerPasteles);
        recyclerPasteles.setHasFixedSize(false); // Permitir cálculo dinámico de altura
        recyclerPasteles.setNestedScrollingEnabled(false);
    }

    private void cargarDatosProductos() {
        // Datos de ejemplo
        List<Product> listaPopulares = Arrays.asList(
                crearProducto("Pastel de fresas 3 leches", 400, R.drawable.pastel_popular4,
                        "Pastel esponjoso de tres leches bañado con salsa de fresas frescas y decorado con crema batida."),
                crearProducto("Pastel rollo de mango", 300, R.drawable.pastel_popular3,
                        "Rollo suave relleno de crema de mango natural y trozos de fruta, ideal para ocasiones especiales."),
                crearProducto("Pastel milky way", 400, R.drawable.pastel_popular2,
                        "Delicioso pastel de chocolate con relleno de malvavisco y cubierto con salsa de caramelo y nueces."),
                crearProducto("Pastel canasta de fresas", 450, R.drawable.pastel_popular1,
                        "Pastel decorado como una canasta llena de fresas frescas, perfecto para celebraciones primaverales.")
        );

        List<Product> listaPasteles = Arrays.asList(
                crearProducto("Pastel de coco", 300, R.drawable.pastel_coco,
                        "Pastel de vainilla con relleno de coco rallado y cobertura de merengue tostado."),
                crearProducto("Pastel de chocolate 3 leches", 500, R.drawable.pastel3leches_chocolate,
                        "Versión decadente del clásico tres leches, con base de chocolate y salsa de chocolate."),
                crearProducto("Pastel 3 leches combinado", 500, R.drawable.pastel3leches_combinado,
                        "Mezcla perfecta de tres leches tradicional con toques de frutas y chocolate."),
                crearProducto("Pastel fresas con crema", 400, R.drawable.pastelfresasconcrema,
                        "Capas de bizcocho ligero con crema batida y fresas frescas entre cada una."),
                crearProducto("Pastel nevado crunch rocks", 450, R.drawable.pastelnevado_crunchrocks,
                        "Pastel nevado con trozos crujientes de chocolate y relleno de mousse de vainilla."),
                crearProducto("Pastel nevado de fresa", 400, R.drawable.pastelnevado_fresa,
                        "Pastel nevado con sabor a fresa, decorado con crema chantilly y frutas del bosque.")
        );
        
        // Configurar adaptadores
        recyclerPopulares.setAdapter(new item_producto(listaPopulares));
        adapterPasteles = new item_producto(listaPasteles);
        recyclerPasteles.setAdapter(adapterPasteles);
        
        // Forzar recálculo de altura para scroll completo
        recyclerPopulares.post(() -> {
            if (recyclerPopulares.getAdapter() != null) {
                recyclerPopulares.getAdapter().notifyDataSetChanged();
                recyclerPopulares.requestLayout();
            }
        });
        
        recyclerPasteles.post(() -> {
            if (recyclerPasteles.getAdapter() != null) {
                recyclerPasteles.getAdapter().notifyDataSetChanged();
                recyclerPasteles.requestLayout();
            }
        });


        // Los filtros de categoría han sido eliminados
        
        // Configurar botón "Order Now"
        configurarBotonOrderNow();
        
        // Configurar bottom navigation
        configurarBottomNavigation();
    }



    private void configurarBotonOrderNow() {
        btnOrderNow.setOnClickListener(v -> {
            Toast.makeText(this, "🚚 ¡Entrega gratis activada hasta el 10 de junio!", Toast.LENGTH_LONG).show();
            // Opcional: navegar directamente al carrito
            Intent intent = new Intent(this, Activity_carrito.class);
            startActivity(intent);
        });
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_inicio);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Toast.makeText(this, "Ya estás en inicio", Toast.LENGTH_SHORT).show();
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                android.util.Log.d("MainPrincipal", "Navegando a Activity_catalogo");
                try {
                    Intent intent = new Intent(MainPrincipal.this, Activity_catalogo.class);
                    startActivity(intent);
                    android.util.Log.d("MainPrincipal", "Intent creado exitosamente");
                } catch (Exception e) {
                    android.util.Log.e("MainPrincipal", "Error al navegar a catálogo", e);
                    Toast.makeText(this, "Error al abrir catálogo", Toast.LENGTH_SHORT).show();
                }
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(MainPrincipal.this, Activity_carrito.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(MainPrincipal.this, PerfilActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualizar datos si es necesario al volver a la pantalla
        verificarSesionUsuario();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Solo limpiar carrito si la app se está cerrando completamente
        // No limpiar cuando se navega entre actividades
        if (isFinishing()) {
            SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
            String username = prefs.getString("username", "");
            if (!username.isEmpty()) {
                DBconexion db = new DBconexion();
                db.eliminarTodosPedidosPendientes(username, success -> {
                    if (success) {
                        android.util.Log.d("MainPrincipal", "Carrito limpiado al cerrar la app");
                    } else {
                        android.util.Log.e("MainPrincipal", "Error al limpiar carrito");
                    }
                });
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
