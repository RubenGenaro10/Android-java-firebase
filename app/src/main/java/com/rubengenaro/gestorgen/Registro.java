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

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class Registro extends AppCompatActivity {
    EditText etNombre,etApellido,etCorreo,etClave;
    Button btnRegistrarR;
    TextView tvIrLogin;
    FirebaseAuth firebaseAuth;
    ProgressDialog progressDialog;
    //Declaracion de variables y inicializacion
    String nombres="",apellidos="",correo="",contrasena="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);

        btnRegistrarR=findViewById(R.id.btnRegistrarR);
        tvIrLogin=findViewById(R.id.tvIrLoginR);
        etNombre=findViewById(R.id.etNombreR);
        etApellido=findViewById(R.id.etApellidoR);
        etCorreo=findViewById(R.id.etCorreoR);
        etClave=findViewById(R.id.etContrasenaR);

        //Inicializacion de variables
        firebaseAuth=FirebaseAuth.getInstance();
        progressDialog=new ProgressDialog(Registro.this);
        progressDialog.setTitle("Espere por favor");
        //No permite cerrar el dialogo
        progressDialog.setCanceledOnTouchOutside(false);

        btnRegistrarR.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Toast.makeText(Registro.this,"Registro exitoso!",Toast.LENGTH_SHORT).show();
                validarDatos();
            }
        });

        tvIrLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }

    private void validarDatos() {
        //.trim() elimina espacios en blanco
        nombres=etNombre.getText().toString().trim();
        apellidos=etApellido.getText().toString().trim();
        correo=etCorreo.getText().toString().trim();
        contrasena=etClave.getText().toString().trim();

        //si los campos estan vacios
        if(TextUtils.isEmpty(nombres)){
            Toast.makeText(this,"El campo nombre esta vacio",Toast.LENGTH_SHORT).show();
        }else if (TextUtils.isEmpty(apellidos)){
            Toast.makeText(this,"El campo apellido esta vacio",Toast.LENGTH_SHORT).show();
        }else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()){
            Toast.makeText(this,"Ingrese un correo valido",Toast.LENGTH_SHORT).show();
        }else if (TextUtils.isEmpty(contrasena) || contrasena.length()<6){
            Toast.makeText(this,"Ingrese una contraseña minimo de 6 caracteres",Toast.LENGTH_SHORT).show();
        }else {
            //Toast.makeText(this,"Registro exitoso!",Toast.LENGTH_SHORT).show();
            registar();
        }
    }

    private void registar() {
        progressDialog.setMessage("Registrando Usuario...");
        progressDialog.show();

        firebaseAuth.createUserWithEmailAndPassword(correo,contrasena)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        guardarUsuario();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(Registro.this,"Ocurrio un error al registrar",Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void guardarUsuario() {
        progressDialog.setMessage("Guardando Usuario...");
        progressDialog.show();

        String uid=firebaseAuth.getUid();
        HashMap<String,String> datosUsuario=new HashMap<>();
        datosUsuario.put("uid",uid);
        datosUsuario.put("nombres_usuario",nombres);
        datosUsuario.put("apellidos_usuario",apellidos);
        datosUsuario.put("correo",correo);
        datosUsuario.put("contrasena",contrasena);
        datosUsuario.put("estado","1");


        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("usuarios");
        assert uid != null;
        databaseReference.child(uid).setValue(datosUsuario).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                progressDialog.dismiss();
                Toast.makeText(Registro.this,"Usuario Registrado exitoso!",Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Registro.this,Dashboard.class));
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                progressDialog.dismiss();
                Toast.makeText(Registro.this,"Ocurrio un error al guardar los datos",Toast.LENGTH_SHORT).show();
            }
        });

    }


}