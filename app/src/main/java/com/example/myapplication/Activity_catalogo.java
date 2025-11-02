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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class Activity_catalogo extends AppCompatActivity {

    private RecyclerView recyclerCategorias;
    private categoriaAdapter categoriaAdapter;
    private List<categoria> categorias;
    private EditText searchBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado para respetar safe area
        configurarBarraEstado();
        
        setContentView(R.layout.activity_catalogo);

        // Inicializar vistas
        recyclerCategorias = findViewById(R.id.recyclerCategorias);
        searchBar = findViewById(R.id.searchBarCatalogo);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationCatalogo);

        // Configurar RecyclerView de categorías
        recyclerCategorias.setLayoutManager(new LinearLayoutManager(this));

        // Inicializar lista de categorías
        categorias = obtenerCategorias();

        // Configurar adaptador
        categoriaAdapter = new categoriaAdapter(categorias, this::navegarACategoria);
        recyclerCategorias.setAdapter(categoriaAdapter);
        
        // Mostrar contador de categorías
        android.util.Log.d("Activity_catalogo", "Total de categorías: " + categorias.size());

        // El botón de back ha sido eliminado del header

        // Configurar búsqueda
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarCategorias(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        // Bottom Navigation
        bottomNav.setSelectedItemId(R.id.nav_catalogo);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_inicio) {
                Intent intent = new Intent(Activity_catalogo.this, MainPrincipal.class);
                startActivity(intent);
                finish();
                return true;
            } else if (item.getItemId() == R.id.nav_carrito) {
                Intent intent = new Intent(Activity_catalogo.this, Activity_carrito.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_perfil) {
                Intent intent = new Intent(Activity_catalogo.this, PerfilActivity.class);
                startActivity(intent);
                return true;
            } else if (item.getItemId() == R.id.nav_catalogo) {
                return true;
            }
            return false;
        });
    }

    private void navegarACategoria(categoria categoria) {
        Intent intent = new Intent(this, Activity_productos_categoria.class);
        intent.putExtra("categoria", categoria.getId());
        intent.putExtra("nombreCategoria", categoria.getNombre());
        startActivity(intent);
    }

    private void filtrarCategorias(String query) {
        if (query.isEmpty()) {
            categoriaAdapter.actualizarLista(categorias);
        } else {
            List<categoria> filtradas = new ArrayList<>();
            for (categoria c : categorias) {
                if (c.getNombre().toLowerCase().contains(query.toLowerCase())) {
                    filtradas.add(c);
                }
            }
            categoriaAdapter.actualizarLista(filtradas);
        }
    }

    private Product crearProducto(String nombre, double precio, int imagenResId, String descripcionCorta) {
        return new Product(nombre, precio, imagenResId, descripcionCorta);
    }

    private List<categoria> obtenerCategorias() {
        List<categoria> lista = new ArrayList<>();
        lista.add(new categoria("lety_cachitos", "Lety cachitos", R.drawable.letycachito_chocolate));
        lista.add(new categoria("reposteria", "Repostería", R.drawable.reposteria1));
        lista.add(new categoria("eventos", "Pasteles para eventos", R.drawable.pastel_evento));
        lista.add(new categoria("pasteles", "Pasteles", R.drawable.pastel_popular4));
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
        
        // Configurar para que el contenido se extienda completamente hasta arriba
        window.getDecorView().setSystemUiVisibility(
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        );
        
        // Habilitar dibujo de la barra de estado
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        
        // Limpiar flags de translucencia
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
    }
}
