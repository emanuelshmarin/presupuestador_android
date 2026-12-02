package com.example.presupuestador;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONObject;

public class RegistroActivity extends AppCompatActivity {

    private EditText etNombre, etApellido, etEmail, etPassword, etNroMatricula;
    private CheckBox chkMatricula;
    private Button btnRegistrar;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_registro);

        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );
            return insets;
        });

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        chkMatricula = findViewById(R.id.chkMatricula);
        etNroMatricula = findViewById(R.id.etNroMatricula);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        TextView txtVolverLogin = findViewById(R.id.txtVolverLogin);

        chkMatricula.setOnCheckedChangeListener((boton, marcado) ->
                etNroMatricula.setVisibility(marcado ? View.VISIBLE : View.GONE)
        );

        txtVolverLogin.setOnClickListener(v -> finish());

        btnRegistrar.setOnClickListener(v -> registrar());
    }

    private void registrar() {

        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        boolean tieneMatricula = chkMatricula.isChecked();

        // Validar nombre
        if (nombre.isEmpty()) {
            etNombre.setError("Ingresá tu nombre");
            etNombre.requestFocus();
            return;
        }

        // Validar apellido
        if (apellido.isEmpty()) {
            etApellido.setError("Ingresá tu apellido");
            etApellido.requestFocus();
            return;
        }

        // Validar email
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingresá un email válido");
            etEmail.requestFocus();
            return;
        }

        // Validar contraseña
        if (password.length() < 8 || password.length() > 72) {
            etPassword.setError("La contraseña debe tener entre 8 y 72 caracteres");
            etPassword.requestFocus();
            return;
        }

        // Validar matrícula
        final Integer nroMatricula;

        if (tieneMatricula) {

            String textoMatricula = etNroMatricula.getText().toString().trim();

            if (textoMatricula.isEmpty()) {
                etNroMatricula.setError("Ingresá tu número de matrícula");
                etNroMatricula.requestFocus();
                return;
            }

            try {
                int numero = Integer.parseInt(textoMatricula);

                if (numero < 1) {
                    etNroMatricula.setError("El número debe ser mayor que cero");
                    etNroMatricula.requestFocus();
                    return;
                }

                nroMatricula = numero;

            } catch (NumberFormatException e) {
                etNroMatricula.setError("Ingresá un número válido");
                etNroMatricula.requestFocus();
                return;
            }

        } else {
            nroMatricula = null;
        }

        btnRegistrar.setEnabled(false);

        // Crear usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser usuarioFirebase = mAuth.getCurrentUser();

                        if (usuarioFirebase != null) {

                            String firebaseUid = usuarioFirebase.getUid();

                            // Guardar los datos adicionales en MySQL
                            guardarEnMySQL(
                                    nombre,
                                    apellido,
                                    email,
                                    firebaseUid,
                                    tieneMatricula,
                                    nroMatricula
                            );

                        } else {
                            btnRegistrar.setEnabled(true);
                            Toast.makeText(
                                    this,
                                    "No se pudo obtener el usuario de Firebase",
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    } else {

                        btnRegistrar.setEnabled(true);

                        String mensaje = task.getException() != null
                                ? task.getException().getMessage()
                                : "No se pudo crear la cuenta";

                        Toast.makeText(
                                this,
                                mensaje,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void guardarEnMySQL(
            String nombre,
            String apellido,
            String email,
            String firebaseUid,
            boolean tieneMatricula,
            Integer nroMatricula
    ) {

        JSONObject body = new JSONObject();

        try {

            body.put("nombre", nombre);
            body.put("apellido", apellido);
            body.put("email", email);
            body.put("firebase_uid", firebaseUid);
            body.put("matricula", tieneMatricula);

            if (tieneMatricula) {
                body.put("nro_matricula", nroMatricula);
            } else {
                body.put("nro_matricula", JSONObject.NULL);
            }

        } catch (Exception e) {

            btnRegistrar.setEnabled(true);

            Toast.makeText(
                    this,
                    "Error al preparar los datos",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        ApiHttp.pedir(
                "POST",
                "registro.php",
                body.toString(),
                "application/json; charset=UTF-8",
                (codigo, cuerpo) -> {

                    btnRegistrar.setEnabled(true);

                    if (codigo == 201) {

                        Toast.makeText(
                                this,
                                "Cuenta creada correctamente",
                                Toast.LENGTH_LONG
                        ).show();

                        Intent intent = new Intent(
                                RegistroActivity.this,
                                HomeActivity.class
                        );

                        startActivity(intent);
                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Error HTTP: " + codigo + "\nRespuesta: " + cuerpo,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}