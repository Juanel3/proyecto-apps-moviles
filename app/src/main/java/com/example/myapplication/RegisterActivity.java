package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.Connetion.DBconexion;

public class RegisterActivity extends AppCompatActivity {

    EditText txtNomApellidos, txtEmail, txtTelefono, txtUsuario, txtClave;
    Button btnRegistrar;
    DBconexion dbConexion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar barra de estado café
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(getResources().getColor(R.color.brown, null));
        }
        
        setContentView(R.layout.activity_register);

        // Inicializar DB Firebase
        dbConexion = new DBconexion();

        // Conectar vistas
        txtNomApellidos = findViewById(R.id.txtnomapellidos);
        txtEmail = findViewById(R.id.txtemail);
        txtTelefono = findViewById(R.id.txttelefono);
        txtUsuario = findViewById(R.id.txtusuario);
        txtClave = findViewById(R.id.txtclave);
        btnRegistrar = findViewById(R.id.btnregistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = txtNomApellidos.getText().toString().trim();
            String email = txtEmail.getText().toString().trim();
            String telefono = txtTelefono.getText().toString().trim();
            String usuario = txtUsuario.getText().toString().trim();
            String clave = txtClave.getText().toString().trim();

            if(nombre.isEmpty() || email.isEmpty() || usuario.isEmpty() || clave.isEmpty()){
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Verificar si el usuario ya existe
            dbConexion.userExists(usuario, userExists -> {
                if(userExists){
                    runOnUiThread(() -> Toast.makeText(this, "El usuario ya está registrado", Toast.LENGTH_SHORT).show());
                } else {
                    // Verificar si el email ya existe
                    dbConexion.emailExists(email, emailExists -> {
                        if(emailExists){
                            runOnUiThread(() -> Toast.makeText(this, "El correo ya está registrado", Toast.LENGTH_SHORT).show());
                        } else {
                            // Registrar usuario
                            dbConexion.addUserRegistro(nombre, email, telefono, usuario, clave, success -> {
                                runOnUiThread(() -> {
                                    if(success){
                                        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                                        // Redirigir a LoginActivity
                                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            });
                        }
                    });
                }
            });
        });
    }
}
