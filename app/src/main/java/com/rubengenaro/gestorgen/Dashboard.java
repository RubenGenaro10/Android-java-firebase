package com.rubengenaro.gestorgen;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rubengenaro.gestorgen.Clientes.ListaClientes;
import com.rubengenaro.gestorgen.TipoClientes.ListaTipoClientes;

public class Dashboard extends AppCompatActivity {

    TextView tvNombresApellidos,tvCorreoUsuario,tvUidUsuario;
    CardView cvClientes,cvTipoClientes,cvTareas,cvListaTareas,cvPrioridades,cvMisDatos;
    Button btnCerrarSesion,btnDeveloper;
    FirebaseAuth firebaseAuth;
    FirebaseUser firebaseUser;
    DatabaseReference databaseReference;

    Dialog dialogDev;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvNombresApellidos=findViewById(R.id.tvNombresApellidos);
        tvCorreoUsuario=findViewById(R.id.tvCorreoUsuario);
        tvUidUsuario=findViewById(R.id.tvUidUsuario);

        cvClientes=findViewById(R.id.cvClientes);
        cvTipoClientes=findViewById(R.id.cvTipoClientes);
        cvTareas=findViewById(R.id.cvTareas);
        cvListaTareas=findViewById(R.id.cvListaTareas);
        cvPrioridades=findViewById(R.id.cvPrioridades);
        cvMisDatos=findViewById(R.id.cvMisDatos);

        btnCerrarSesion=findViewById(R.id.btnCerrarSesion);
        btnDeveloper=findViewById(R.id.btnDeveloper);
        //Inicializar Firebase Auth y Firebase User
        firebaseAuth=FirebaseAuth.getInstance();
        firebaseUser=firebaseAuth.getCurrentUser();

        // Obtener los datos del usuario de la base de datos de Firebase
        databaseReference= FirebaseDatabase.getInstance().getReference("usuarios");

        dialogDev= new Dialog(this);

        cvClientes.setOnClickListener( new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(Dashboard.this, "Estas en el modulo Clientes", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Dashboard.this, ListaClientes.class));
            }
        });

        cvTipoClientes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Toast.makeText(Dashboard.this, "Estas en el modulo Tipo Clientes", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Dashboard.this, ListaTipoClientes.class));
            }
        });

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cerrarSesion();
            }
        });

        btnDeveloper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               developer();
            }
        });

    }

    @Override
    protected void onStart() {
        comprobarDatos();
        super.onStart();
    }

    private  void comprobarDatos(){
        if(firebaseUser != null){
           //Si hay un usuario
            cargarDatosUsuario();
        }else{
            startActivity(new Intent(Dashboard.this,MainActivity.class));
        }
    }

    private void cargarDatosUsuario() {
        //Obtener los datos del usuario de la base de datos de Firebase
        // addValueEventListener escucha los cambios en la base de datos
        databaseReference.child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {

            // se ejecuta cuando se actualiza la base de datos o haya un cambio
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                //snapshot contiene los datos de la base de datos
                if(snapshot.exists()){
                    //Obtener los datos del usuario por medio de un snapshot y el nombre de la columna de la base de datos
                    String uid= ""+snapshot.child("uid").getValue();
                    String nombres= ""+snapshot.child("nombres_usuario").getValue();
                    String apellidos= ""+snapshot.child("apellidos_usuario").getValue();
                    String correo= ""+snapshot.child("correo").getValue();

                    String nombreApellido= nombres+" "+apellidos;

                    tvNombresApellidos.setText(nombreApellido);
                    tvCorreoUsuario.setText(correo);
                    tvUidUsuario.setText(uid);

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    private void developer() {
        ImageButton ibTelefono,ibYoutube;
        Button btnVolver;
        //Configuración del fondo del dialogo transparente para que sea redondos
        dialogDev.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialogDev.setContentView(R.layout.dialogo_developer);
        btnVolver= dialogDev.findViewById(R.id.btnVolverDiag);
        ibTelefono= dialogDev.findViewById(R.id.ibTelefono);
        ibYoutube= dialogDev.findViewById(R.id.ibYoutube);

        ibTelefono.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String numero = "960455341";
                Uri uri = Uri.parse("tel:" + numero);
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(intent);
            }
        });
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialogDev.dismiss();
            }
        });

        ibYoutube.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri uri = Uri.parse("https://youtube.com/");
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(intent);
            }
        });

        dialogDev.show();
        dialogDev.setCanceledOnTouchOutside(false); //Para que no se cierre al tocar fuera del dialogo
    }

    private void cerrarSesion() {
        firebaseAuth.signOut();
        startActivity(new Intent(Dashboard.this,MainActivity.class));
        Toast.makeText(this, "Hasta luego", Toast.LENGTH_SHORT).show();
        finish();
    }
}