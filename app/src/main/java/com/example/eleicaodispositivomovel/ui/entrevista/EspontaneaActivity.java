package com.example.eleicaodispositivomovel.ui.entrevista;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.R;

public class EspontaneaActivity extends AppCompatActivity {

    private EditText editVotoEspontaneo;
    private Button btnConfirmarEspontanea;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_espontanea);

        editVotoEspontaneo = findViewById(R.id.editVotoEspontaneo);
        btnConfirmarEspontanea = findViewById(R.id.btnConfirmarEspontanea);

        btnConfirmarEspontanea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String voto = editVotoEspontaneo.getText().toString().trim();

                if (voto.isEmpty()) {
                    Toast.makeText(EspontaneaActivity.this, "Por favor, digite um candidato.", Toast.LENGTH_SHORT).show();
                } else {
                    SharedPreferences prefs = getSharedPreferences("MemoriaPesquisa", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("voto_espontanea", voto);
                    editor.putBoolean("espontanea_ok", true);
                    editor.apply();

                    finish();
                }
            }
        });
    }
}