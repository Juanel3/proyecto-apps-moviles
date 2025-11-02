package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class Activity_productos_categoria extends AppCompatActivity {

    private RecyclerView recyclerProductos;
    private item_producto adapter;
    private List<Product> todosLosProductos;
    private List<Product> productosFiltrados;
    private EditText searchBar;
    private TextView txtCantidadProductos;
    private TextView txtTituloCategoria;
    private ImageButton btnBackProductos;
    private String categoriaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado para respetar safe area
        configurarBarraEstado();
        
        setContentView(R.layout.activity_productos_categoria);

        // Obtener la categoría seleccionada
        categoriaActual = getIntent().getStringExtra("categoria");
        String nombreCategoria = getIntent().getStringExtra("nombreCategoria");

        // Inicializar vistas
        recyclerProductos = findViewById(R.id.recyclerProductos);
        searchBar = findViewById(R.id.searchBarProductos);
        txtCantidadProductos = findViewById(R.id.txtCantidadProductos);
        txtTituloCategoria = findViewById(R.id.txtTituloCategoria);
        btnBackProductos = findViewById(R.id.btnBackProductos);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationProductos);

        // Configurar título del header
        if (nombreCategoria != null) {
            txtTituloCategoria.setText(nombreCategoria);
        }

        // Configurar RecyclerView responsive
        configurarRecyclerView();

        // Obtener productos según la categoría
        todosLosProductos = obtenerProductosPorCategoria(categoriaActual);
        productosFiltrados = new ArrayList<>(todosLosProductos);
        
        adapter = new item_producto(productosFiltrados);
        recyclerProductos.setAdapter(adapter);

        // Forzar recálculo de altura para scroll completo
        recyclerProductos.post(() -> {
            if (recyclerProductos.getAdapter() != null) {
                recyclerProductos.getAdapter().notifyDataSetChanged();
                recyclerProductos.requestLayout();
            }
        });

        // Actualizar contador
        actualizarContador();

        // Botón volver
        btnBackProductos.setOnClickListener(v -> finish());

        // Configurar búsqueda
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarProductos(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_catalogo);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent navIntent = new Intent(Activity_productos_categoria.this, MainPrincipal.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent navIntent = new Intent(Activity_productos_categoria.this, Activity_carrito.class);
                startActivity(navIntent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent navIntent = new Intent(Activity_productos_categoria.this, PerfilActivity.class);
                startActivity(navIntent);
                return true;
            }
            return false;
        });
    }

    private void filtrarProductos(String query) {
        if (query.isEmpty()) {
            productosFiltrados.clear();
            productosFiltrados.addAll(todosLosProductos);
            adapter.updateData(productosFiltrados);
        } else {
            List<Product> filtrados = new ArrayList<>();
            for (Product p : todosLosProductos) {
                if (p.nombre.toLowerCase().contains(query.toLowerCase())) {
                    filtrados.add(p);
                }
            }
            adapter.updateData(filtrados);
        }
        actualizarContador();
    }

    private void actualizarContador() {
        int cantidad = adapter.getItemCount();
        txtCantidadProductos.setText("Mostrando " + cantidad + " producto" + (cantidad != 1 ? "s" : ""));
    }

    private Product crearProducto(String nombre, double precio, int imagenResId, String descripcionCorta) {
        return new Product(nombre, precio, imagenResId, descripcionCorta);
    }

    private List<Product> obtenerProductosPorCategoria(String categoria) {
        List<Product> lista = new ArrayList<>();
        
        if (categoria == null) {
            return lista;
        }
        
        switch (categoria) {
            case "lety_cachitos":
                lista.add(crearProducto("Cachitos de chocolate", 150, R.drawable.letycachito_chocolate,
                        "Pequeños pasteles individuales de chocolate con relleno cremoso y decoración especial."));
                lista.add(crearProducto("Cachitos de mostacho", 250, R.drawable.letycachito_mostacho,
                        "Cachitos esponjosos de vainilla con glaseado suave y toques de canela."));
                lista.add(crearProducto("Cachitos de navidad", 180, R.drawable.letycachito_navidad,
                        "Deliciosos cachitos con sabor a fresa natural y relleno de crema."));
                lista.add(crearProducto("Cachitos de tropical", 200, R.drawable.letycachito_tropical,
                        "Cachitos refrescantes de limón con glaseado cítrico."));
                lista.add(crearProducto("Cachitos de frutas", 170, R.drawable.letycachitos_frutas,
                        "Cachitos dulces de caramelo con relleno cremoso y decoración dorada."));
                lista.add(crearProducto("Cachitos relleno de chocolate", 300, R.drawable.letycachito_chocolate2,
                        "Cachitos tropicales de coco con ralladura fresca y crema de coco."));
                break;
                
            case "reposteria":
                lista.add(crearProducto("Pan de muerto gloria", 51, R.drawable.reposteria1,
                        "Galletas artesanales decoradas a mano con diseños personalizados."));
                lista.add(crearProducto("Pan tradicional 5 piezas", 127, R.drawable.reposteria2,
                        "Pack de 6 cupcakes con sabores variados: vainilla, chocolate y red velvet."));
                lista.add(crearProducto("Pan cubierto MilkyWay", 51, R.drawable.reposteria3,
                        "Brownies clásicos con nueces y chocolate, horneados al punto perfecto."));
                lista.add(crearProducto("Panque de platano", 43, R.drawable.reposteria6,
                        "Donas esponjosas cubiertas con glaseado de colores y chispas."));
                lista.add(crearProducto("Panque chocochips", 43, R.drawable.reposteria4,
                        "Macarons franceses con rellenos de diferentes sabores."));
                lista.add(crearProducto("Charola pasta fina de temporada", 220, R.drawable.reposteria5,
                        "Tartaletas individuales con frutas frescas y crema."));
                break;
                
            case "eventos":
                lista.add(crearProducto("Pastel de cumpleaños", 1200, R.drawable.pastel_evento,
                        "Pastel personalizado para cumpleaños con diseño a tu gusto."));
                lista.add(crearProducto("Pastel bautizo", 800, R.drawable.evento1,
                        "Pastel elegante de varios pisos perfecto para bodas y eventos especiales."));
                lista.add(crearProducto("Pastel XV años", 4000, R.drawable.evento2,
                        "Pastel especial para quinceañeras con diseño elegante y decoración sofisticada."));
                lista.add(crearProducto("Pastel graduacion", 1000, R.drawable.evento3,
                        "Pastel tierno para celebrar la llegada del bebé."));
                lista.add(crearProducto("Pastel quinceaños", 4000, R.drawable.evento4,
                        "Pastel para celebrar logros académicos y graduaciones."));
                lista.add(crearProducto("Pastel aniversario", 4200, R.drawable.evento5,
                        "Pastel romántico para celebrar aniversarios especiales."));
                break;
                
            case "pasteles":
                lista.add(crearProducto("Pastel milky way ", 300, R.drawable.pastel_popular2,
                        "Delicioso pastel de chocolate con relleno de malvavisco y cubierto con salsa de caramelo y nueces."));
                lista.add(crearProducto("Pastel de chocolate 3 leches", 500, R.drawable.pastel3leches_chocolate,
                        "Versión decadente del clásico tres leches, con base de chocolate y salsa de chocolate."));
                lista.add(crearProducto("Pastel 3 leches combinado", 500, R.drawable.pastel3leches_combinado,
                        "Mezcla perfecta de tres leches tradicional con toques de frutas y chocolate."));
                lista.add(crearProducto("Pastel fresas con crema", 400, R.drawable.pastelfresasconcrema,
                        "Capas de bizcocho ligero con crema batida y fresas frescas entre cada una."));
                lista.add(crearProducto("Pastel nevado crunch rocks", 450, R.drawable.pastelnevado_crunchrocks,
                        "Pastel nevado con trozos crujientes de chocolate y relleno de mousse de vainilla."));
                lista.add(crearProducto("Pastel nevado de fresa", 400, R.drawable.pastelnevado_fresa,
                        "Pastel nevado con sabor a fresa, decorado con crema chantilly y frutas del bosque."));
                lista.add(crearProducto("Pastel de fresas 3 leches", 400, R.drawable.pastel_popular4,
                        "Pastel esponjoso de tres leches bañado con salsa de fresas frescas y decorado con crema batida."));
                lista.add(crearProducto("Pastel rollo de mango", 300, R.drawable.pastel_popular3,
                        "Rollo suave relleno de crema de mango natural y trozos de fruta, ideal para ocasiones especiales."));
                break;
        }
        
        return lista;
    }

    private void configurarRecyclerView() {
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

        GridLayoutManager layoutManager = new GridLayoutManager(this, columnCount);
        recyclerProductos.setLayoutManager(layoutManager);
        recyclerProductos.setHasFixedSize(false);
        recyclerProductos.setNestedScrollingEnabled(false);
    }

    private void configurarBarraEstado() {
        // Configuración de la barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
    }
}