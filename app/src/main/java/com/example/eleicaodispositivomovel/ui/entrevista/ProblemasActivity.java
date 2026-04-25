package com.example.eleicaodispositivomovel.ui.entrevista;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.R;

import java.util.ArrayList;
import java.util.List;

public class ProblemasActivity extends AppCompatActivity {

    private Button btnConfirmarProblemas;
    private EditText editOutroProblema;
    private List<CheckBox> listaProblemas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_problemas);

        editOutroProblema = findViewById(R.id.editOutroProblema);
        btnConfirmarProblemas = findViewById(R.id.btnConfirmarProblemas);

        listaProblemas.add((CheckBox) findViewById(R.id.cbSaude));
        listaProblemas.add((CheckBox) findViewById(R.id.cbEducacao));
        listaProblemas.add((CheckBox) findViewById(R.id.cbSeguranca));
        listaProblemas.add((CheckBox) findViewById(R.id.cbTransporte));
        listaProblemas.add((CheckBox) findViewById(R.id.cbEmprego));
        listaProblemas.add((CheckBox) findViewById(R.id.cbMoradia));
        listaProblemas.add((CheckBox) findViewById(R.id.cbCorrupcao));
        listaProblemas.add((CheckBox) findViewById(R.id.cbMeioAmbiente));
        listaProblemas.add((CheckBox) findViewById(R.id.cbSaneamento));
        listaProblemas.add((CheckBox) findViewById(R.id.cbInfraestrutura));

        btnConfirmarProblemas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int quantidadeMarcada = 0;
                StringBuilder problemasEscolhidos = new StringBuilder();

                for (CheckBox cb : listaProblemas) {
                    if (cb.isChecked()) {
                        quantidadeMarcada++;
                        problemasEscolhidos.append(cb.getText().toString()).append(", ");
                    }
                }

                String outro = editOutroProblema.getText().toString().trim();
                if (!outro.isEmpty()) {
                    quantidadeMarcada++;
                    problemasEscolhidos.append(outro).append(", ");
                }

                if (quantidadeMarcada != 3) {
                    Toast.makeText(ProblemasActivity.this, "Por favor, selecione ou digite 3 problemas.", Toast.LENGTH_LONG).show();
                } else {
                    String resultado = problemasEscolhidos.toString();
                    resultado = resultado.substring(0, resultado.length() - 2);

                    SharedPreferences prefs = getSharedPreferences("MemoriaPesquisa", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("problemas_escolhidos", resultado);
                    editor.apply();

                    Toast.makeText(ProblemasActivity.this, "Problemas registrados!", Toast.LENGTH_SHORT).show();

                    Intent intentDados = new Intent(ProblemasActivity.this, DadosEntrevistadoActivity.class);
                    startActivity(intentDados);
                    finish();
                }
            }
        });
    }
}