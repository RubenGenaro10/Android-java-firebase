package com.rubengenaro.gestorgen;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;

import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class MainActivity extends AppCompatActivity {

    //Paso 1: Declarar variable con el tipo de control
    EditText etCorreo,etContrasena;
    Button btnWeb,btnIngresar;
    TextView tvRegistrate;

    FirebaseAuth firebaseAuth;
    ProgressDialog progressDialog;

    String correo="",contrasena="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //Pso 2: Asociar mi variable con el control de mi xml
        etCorreo=findViewById(R.id.etUsuario);
        etContrasena=findViewById(R.id.etClave);

        btnWeb=findViewById(R.id.btnWeb);
        btnIngresar=findViewById(R.id.btnIngresar);
        tvRegistrate=findViewById(R.id.tvRegistrate);
        //Instanciar firebase
        firebaseAuth=FirebaseAuth.getInstance();
        //ProgressDialog
        //Instanciar
        progressDialog=new ProgressDialog(this);
        progressDialog.setTitle("Aviso de Aplicacion");
        //hacemos que no se pueda cancelar
        progressDialog.setCanceledOnTouchOutside(false);

        etCorreo.setText("roier@gmail.com");
        etContrasena.setText("123456");


        //Paso 3: Agregar evento click al control
        btnWeb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               startActivity(new Intent(MainActivity.this,PaginaWeb.class));
            }
        });

        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDatos();
            }
        });

        //Redireccionar a Registro
        tvRegistrate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, Registro.class));
            }
        });


    }

    private void validarDatos() {
        //trim() elimina espacios en blanco
        correo=etCorreo.getText().toString().trim();
        contrasena=etContrasena.getText().toString().trim();

        if(!Patterns.EMAIL_ADDRESS.matcher(correo).matches()){
            Toast.makeText(this, "Correo Invalido", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(contrasena)) {
            Toast.makeText(this, "Ingrese Contraseña", Toast.LENGTH_SHORT).show();
        }else {
            logearUsuario();
        }
    }

    private void logearUsuario() {
        progressDialog.setMessage("Iniciando Sesion");
        progressDialog.show();
        firebaseAuth.signInWithEmailAndPassword(correo,contrasena)
                .addOnCompleteListener(MainActivity.this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            //Si el login es correcto
                            progressDialog.dismiss();
                            FirebaseUser firebaseUser=firebaseAuth.getCurrentUser();
                            startActivity(new Intent(MainActivity.this,Dashboard.class));
                            Toast.makeText(MainActivity.this, "Bienvenido a RubenGen", Toast.LENGTH_SHORT).show();
                            finish();
                        }else {
                            progressDialog.dismiss();
                            Toast.makeText(MainActivity.this, "Correo o Contraseña Incorrecta", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {}
                });
                }
}