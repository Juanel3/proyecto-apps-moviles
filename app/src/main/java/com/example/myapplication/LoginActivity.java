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

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.Connetion.DBconexion;

public class LoginActivity extends AppCompatActivity {

    private EditText usuario, clave;
    private TextView lblregistrar;
    private Button btnregistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        setContentView(R.layout.login);
        
        // Configurar barra de estado café (después de setContentView)
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar vistas
        inicializarVistas();
        
        // Verificar si ya hay una sesión activa (deshabilitado para testing)
        // verificarSesionActiva();
        
        // Configurar listeners
        configurarListeners();
        
        // Configurar manejo del botón back
        configurarOnBackPressed();
    }

    private void inicializarVistas() {
        // Variables del XML
        usuario = findViewById(R.id.txtusuario);
        clave = findViewById(R.id.txtclave);
        lblregistrar = findViewById(R.id.lblregistrar);
        btnregistrar = findViewById(R.id.btningresar);
    }

    private void verificarSesionActiva() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        String usernameGuardado = prefs.getString("username", null);
        
        if (usernameGuardado != null && !usernameGuardado.isEmpty()) {
            // Ya hay una sesión activa, ir directamente al MainPrincipal
            Toast.makeText(this, "Bienvenido de nuevo, " + usernameGuardado, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainPrincipal.class);
            startActivity(intent);
            finish();
        }
    }

    private void configurarListeners() {
        // Instancia de la base de datos Firebase
        DBconexion db = new DBconexion();

        // Iniciar sesión el usuario
        btnregistrar.setOnClickListener(v -> {
            String user = usuario.getText().toString().trim();
            String pass = clave.getText().toString().trim();

            if (validarCampos(user, pass)) {
                return;
            }

            // Mostrar loading
            btnregistrar.setEnabled(false);
            btnregistrar.setText("Iniciando sesión...");

            // Llamada asíncrona a Firebase
            db.checkUser(user, pass, exists -> {
                runOnUiThread(() -> {
                    btnregistrar.setEnabled(true);
                    btnregistrar.setText("Iniciar Sesión");
                    
                    if (exists) {
                        // Obtener perfil y luego guardar sesión
                        db.obtenerPerfilUsuario(user, perfil -> {
                            guardarSesionUsuarioConPerfil(user, perfil);
                            runOnUiThread(() -> {
                                Toast.makeText(LoginActivity.this, "¡Bienvenido, " + user + "!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, MainPrincipal.class);
                                startActivity(intent);
                                finish();
                            });
                        });
                    } else {
                        Toast.makeText(LoginActivity.this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                        // Limpiar campo de contraseña
                        clave.setText("");
                        clave.requestFocus();
                    }
                });
            });
        });

        // Registrar un usuario
        lblregistrar.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Enter key listener para el campo de contraseña
        clave.setOnEditorActionListener((v, actionId, event) -> {
            btnregistrar.performClick();
            return true;
        });
    }

    private boolean validarCampos(String user, String pass) {
        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(LoginActivity.this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (user.length() < 3) {
            Toast.makeText(LoginActivity.this, "El usuario debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            usuario.requestFocus();
            return true;
        }

        if (pass.length() < 4) {
            Toast.makeText(LoginActivity.this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show();
            clave.requestFocus();
            return true;
        }

        return false;
    }

    private void guardarSesionUsuarioConPerfil(String username, java.util.Map<String, Object> perfil) {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("username", username);
        if (perfil != null) {
            Object nombre = perfil.get("nombre");
            Object email = perfil.get("email");
            Object telefono = perfil.get("telefono");

            if (nombre instanceof String) editor.putString("nombre", (String) nombre);
            if (email instanceof String) editor.putString("email", (String) email);
            if (telefono instanceof String) editor.putString("telefono", (String) telefono);
        }

        editor.putLong("fecha_login", System.currentTimeMillis());
        editor.putBoolean("sesion_activa", true);
        editor.apply();
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Limpiar campos al volver a la pantalla
        usuario.setText("");
        clave.setText("");
        usuario.requestFocus();
    }

    private void configurarOnBackPressed() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Prevenir volver atrás desde el login
                moveTaskToBack(true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    // Método para limpiar sesión (útil para testing)
    private void limpiarSesion() {
        SharedPreferences prefs = getSharedPreferences("app_lety", MODE_PRIVATE);
        prefs.edit().clear().apply();
        Toast.makeText(this, "Sesión limpiada", Toast.LENGTH_SHORT).show();
    }
}