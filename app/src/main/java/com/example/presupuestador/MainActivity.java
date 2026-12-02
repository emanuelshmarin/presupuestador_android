
package com.example.presupuestador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnIngresar;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);

        TextView txtIrRegistro = findViewById(R.id.txtIrRegistro);

        txtIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegistroActivity.class)));

        btnIngresar.setOnClickListener(v -> hacerLogin());
    }

    private void hacerLogin() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Ingresá tu email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Ingresá tu contraseña");
            etPassword.requestFocus();
            return;
        }

        btnIngresar.setEnabled(false);

        // 1. Autenticar con Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser usuarioFirebase = mAuth.getCurrentUser();

                        if (usuarioFirebase == null) {
                            btnIngresar.setEnabled(true);
                            Toast.makeText(this,
                                    "No se pudo obtener el usuario de Firebase",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        // 2. Obtener UID
                        String firebaseUid = usuarioFirebase.getUid();

                        // 3. Enviar UID a PHP
                        llamarApiLogin(firebaseUid);

                    } else {

                        btnIngresar.setEnabled(true);

                        Toast.makeText(this,
                                "Credenciales inválidas (Firebase)",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void llamarApiLogin(String firebaseUid) {

        JSONObject body = new JSONObject();

        try {
            body.put("firebase_uid", firebaseUid);

        } catch (Exception e) {

            btnIngresar.setEnabled(true);

            Toast.makeText(this,
                    "Error armando la petición",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        ApiHttp.pedir(
                "POST",
                "login.php",
                body.toString(),
                "application/json; charset=UTF-8",
                (codigo, cuerpo) -> {

                    if (isFinishing() || isDestroyed()) return;

                    btnIngresar.setEnabled(true);

                    if (codigo == 200) {

                        String nombre = "usuario";

                        try {
                            nombre = new JSONObject(cuerpo)
                                    .optString("nombre", "usuario");
                        } catch (Exception ignorada) {
                        }

                        Toast.makeText(this,
                                "¡Bienvenido, " + nombre + "!",
                                Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(
                                MainActivity.this, HomeActivity.class));

                        finish();

                    } else if (codigo == -1) {

                        Toast.makeText(this,
                                "No se pudo conectar al servidor",
                                Toast.LENGTH_LONG).show();

                    } else {

                        String mensaje = "No se pudo iniciar sesión";

                        try {
                            mensaje = new JSONObject(cuerpo)
                                    .optString("error", mensaje);
                        } catch (Exception ignorada) {
                        }

                        Toast.makeText(this,
                                mensaje,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
