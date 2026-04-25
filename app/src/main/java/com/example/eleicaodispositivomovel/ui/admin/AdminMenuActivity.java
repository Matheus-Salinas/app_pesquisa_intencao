package com.example.eleicaodispositivomovel.ui.admin;

import android.content.DialogInterface;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.data.DatabaseHelper;
import com.example.eleicaodispositivomovel.R;

public class AdminMenuActivity extends AppCompatActivity {

    private TextView textTotalEntrevistados;
    private Button btnEleitores, btnResultado, btnLimparDados;
    private DatabaseHelper bancoDeDados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_menu);

        textTotalEntrevistados = findViewById(R.id.textTotalEntrevistados);
        btnEleitores = findViewById(R.id.btnEleitores);
        btnResultado = findViewById(R.id.btnResultado);
        btnLimparDados = findViewById(R.id.btnLimparDados);

        bancoDeDados = new DatabaseHelper(this);

        atualizarTotalNaTela();

        btnEleitores.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentListaeleitores = new Intent(AdminMenuActivity.this, ListaEleitoresActivity.class);
                startActivity(intentListaeleitores);
            }
        });

        btnResultado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentResulados = new Intent(AdminMenuActivity.this, ResultadosActivity.class);
                startActivity(intentResulados);
            }
        });

        btnLimparDados.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(AdminMenuActivity.this)
                        .setTitle("Atenção!")
                        .setMessage("Tem certeza que deseja apagar todos os dados da pesquisa? Esta ação não pode ser desfeita.")
                        .setIcon(android.R.drawable.ic_dialog_alert)

                        .setPositiveButton("Sim, apagar", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                bancoDeDados.limparDados();
                                atualizarTotalNaTela();
                                Toast.makeText(AdminMenuActivity.this, "Todos os dados foram apagados!", Toast.LENGTH_SHORT).show();
                            }
                        })

                        .setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTotalNaTela();
    }
    private void atualizarTotalNaTela() {
        int total = bancoDeDados.getTotalEntrevistados();
        textTotalEntrevistados.setText(getString(R.string.quantidade_entrevistados, total));
    }
}