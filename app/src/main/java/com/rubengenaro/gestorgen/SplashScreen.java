package com.rubengenaro.gestorgen;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashScreen extends AppCompatActivity {

    FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        //initializer firebase
        firebaseAuth=FirebaseAuth.getInstance();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                //redirection de activity
                verificarUsuario();
                finish();
            }
        },4000); // tiempo para ejecutar run()
    }

    private void  verificarUsuario(){
        //obtener el usuario actual
        FirebaseUser firebaseUser=firebaseAuth.getCurrentUser();
        if(firebaseUser==null){
            //usuario no logueado
            //SplashScreen --> MainActivity(login)
            startActivity(new Intent(SplashScreen.this,MainActivity.class));
        }else{
            //usuario logueado
            //SplashScreen --> Dashboard
            startActivity(new Intent(SplashScreen.this,Dashboard.class));
        }

    }


}