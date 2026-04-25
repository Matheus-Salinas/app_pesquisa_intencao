package com.example.eleicaodispositivomovel.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.ui.admin.AdminMenuActivity;
import com.example.eleicaodispositivomovel.ui.entrevista.EntrevistadorMenuActivity;
import com.example.eleicaodispositivomovel.R;

public class MainActivity extends AppCompatActivity {

    private EditText editUsuario, editSenha;
    private Button btnEntrar, btnFinalizar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editUsuario = findViewById(R.id.editUsuario);
        editSenha = findViewById(R.id.editSenha);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnFinalizar = findViewById(R.id.btnFinalizar);

        btnEntrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = editUsuario.getText().toString().trim();
                String senha = editSenha.getText().toString().trim();

                if (usuario.equals("admin") && senha.equals("admin")) {
                    Intent intentAdmin = new Intent(MainActivity.this, AdminMenuActivity.class);
                    startActivity(intentAdmin);

                } else if (usuario.equals("entrevistador") && senha.equals("entrevistador")) {
                    Intent intentEntrevistador = new Intent(MainActivity.this, EntrevistadorMenuActivity.class);
                    startActivity(intentEntrevistador);

                } else {
                    Toast.makeText(MainActivity.this, "Usuário ou senha incorretos!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnFinalizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishAffinity();
            }
        });
    }
}