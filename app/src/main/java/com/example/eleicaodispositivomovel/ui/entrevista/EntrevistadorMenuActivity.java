package com.example.eleicaodispositivomovel.ui.entrevista;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.R;

public class EntrevistadorMenuActivity extends AppCompatActivity {

    private Button btnEstimulada, btnEspontanea, btnFinalizar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrevistador_menu);

        btnEstimulada = findViewById(R.id.btnEstimulada);
        btnEspontanea = findViewById(R.id.btnEspontanea);
        btnFinalizar = findViewById(R.id.btnFinalizar);

        btnEstimulada.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentEstimulada = new Intent(EntrevistadorMenuActivity.this, EstimuladaActivity.class);
                startActivity(intentEstimulada);
            }
        });

        btnEspontanea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentEspontanea = new Intent(EntrevistadorMenuActivity.this, EspontaneaActivity.class);
                startActivity(intentEspontanea);
            }
        });

        btnFinalizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentProblemas = new Intent(EntrevistadorMenuActivity.this, ProblemasActivity.class);
                startActivity(intentProblemas);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        verificarProgressoDasPesquisas();
    }

    private void verificarProgressoDasPesquisas() {
        SharedPreferences prefs = getSharedPreferences("MemoriaPesquisa", MODE_PRIVATE);

        boolean espontaneaOk = prefs.getBoolean("espontanea_ok", false);
        boolean estimuladaOk = prefs.getBoolean("estimulada_ok", false);

        if (espontaneaOk) {
            btnEspontanea.setEnabled(false);
            btnEspontanea.setAlpha(0.5f);
            btnEspontanea.setText(getString(R.string.pesquisa_espontanea_concluida));
        } else {
            btnEspontanea.setEnabled(true);
            btnEspontanea.setAlpha(1.0f);
            btnEspontanea.setText(getString(R.string.pesquisa_espontanea));
        }

        if (estimuladaOk) {
            btnEstimulada.setEnabled(false);
            btnEstimulada.setAlpha(0.5f);
            btnEstimulada.setText(getString(R.string.pesquisa_estimulada_concluida));
        }
        else if (espontaneaOk) {
            btnEstimulada.setEnabled(true);
            btnEstimulada.setAlpha(1.0f);
            btnEstimulada.setText(getString(R.string.pesquisa_estimulada));
        }
        else {
            btnEstimulada.setEnabled(false);
            btnEstimulada.setAlpha(0.4f);
            btnEstimulada.setText(getString(R.string.pesquisa_estimulada_bloqueada));
        }
        if (espontaneaOk && estimuladaOk) {
            btnFinalizar.setEnabled(true);
            btnFinalizar.setAlpha(1.0f);
        } else {
            btnFinalizar.setEnabled(false);
            btnFinalizar.setAlpha(0.4f);
        }
    }
}