package com.example.eleicaodispositivomovel.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.data.DatabaseHelper;
import com.example.eleicaodispositivomovel.R;

import java.util.List;

public class ListaEleitoresActivity extends AppCompatActivity {

    private ListView listViewEleitores;
    private DatabaseHelper bancoDeDados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_eleitores);

        listViewEleitores = findViewById(R.id.listViewEleitores);
        bancoDeDados = new DatabaseHelper(this);

        List<String> dadosDosEleitores = bancoDeDados.getListaEleitores(this);

        if (dadosDosEleitores.isEmpty()) {
            Toast.makeText(this, "Nenhum eleitor registrado ainda.", Toast.LENGTH_LONG).show();
        } else {
            ArrayAdapter<String> adaptador = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    dadosDosEleitores
            );
            listViewEleitores.setAdapter(adaptador);
        }
    }
}