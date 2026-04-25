package com.example.eleicaodispositivomovel.ui.entrevista;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eleicaodispositivomovel.R;

import java.util.ArrayList;
import java.util.List;

public class EstimuladaActivity extends AppCompatActivity {

    class Candidato {
        String nome;
        String partido;
        int fotoResId;

        Candidato(String nome, String partido, int fotoResId) {
            this.nome = nome;
            this.partido = partido;
            this.fotoResId = fotoResId;
        }
    }

    private ListView listViewCandidatos;
    private Button btnConfirmarEstimulada;
    private List<Candidato> listaCandidatos;
    private Candidato candidatoSelecionado = null;
    private CandidatoAdapter adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estimulada);

        listViewCandidatos = findViewById(R.id.listViewCandidatos);
        btnConfirmarEstimulada = findViewById(R.id.btnConfirmarEstimulada);

        prepararListaDeCandidatos();

        adaptador = new CandidatoAdapter(listaCandidatos);
        listViewCandidatos.setAdapter(adaptador);

        listViewCandidatos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                candidatoSelecionado = listaCandidatos.get(position);
                adaptador.notifyDataSetChanged();
            }
        });

        btnConfirmarEstimulada.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (candidatoSelecionado == null) {
                    Toast.makeText(EstimuladaActivity.this, "Por favor, selecione um candidato.", Toast.LENGTH_SHORT).show();
                } else {
                    SharedPreferences prefs = getSharedPreferences("MemoriaPesquisa", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("voto_estimulada", candidatoSelecionado.nome);
                    editor.putBoolean("estimulada_ok", true);
                    editor.apply();

                    finish();
                }
            }
        });
    }

    private void prepararListaDeCandidatos() {
        listaCandidatos = new ArrayList<>();


        listaCandidatos.add(new Candidato("Luiz Inácio Lula da Silva", "PT - Partido dos Trabalhadores", R.drawable.lula_candidatura));
        listaCandidatos.add(new Candidato("Flávio Bolsonaro", "PL - Partido Liberal", R.drawable.flavio_candidatura));
        listaCandidatos.add(new Candidato("Renan Santos", "Missão", R.drawable.renan_candidatura));
        listaCandidatos.add(new Candidato("Ciro Gomes", "PSDB - Partido da Social Democracia Brasileira", R.drawable.ciro_candidatura));
        listaCandidatos.add(new Candidato("Samara Martins", "MDB - Unidade Popular", R.drawable.samara_candidatura));


        listaCandidatos.add(new Candidato("Branco", "", 0));
        listaCandidatos.add(new Candidato("Nulo", "", 0));
        listaCandidatos.add(new Candidato("Não sei", "", 0));
    }
    class CandidatoAdapter extends ArrayAdapter<Candidato> {
        public CandidatoAdapter(List<Candidato> candidatos) {
            super(EstimuladaActivity.this, 0, candidatos);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_candidato, parent, false);
            }

            Candidato cand = getItem(position);

            ImageView imgFoto = convertView.findViewById(R.id.imgFoto);
            TextView txtNome = convertView.findViewById(R.id.txtNomeCandidato);
            TextView txtPartido = convertView.findViewById(R.id.txtPartido);
            RadioButton radioSelecionado = convertView.findViewById(R.id.radioSelecionado);

            txtNome.setText(cand.nome);

            if (cand.partido.isEmpty()) {
                txtPartido.setVisibility(View.GONE);
                imgFoto.setVisibility(View.GONE);
            } else {
                txtPartido.setVisibility(View.VISIBLE);
                txtPartido.setText(cand.partido);

                imgFoto.setVisibility(View.VISIBLE);
                imgFoto.setImageResource(cand.fotoResId);
            }

            radioSelecionado.setChecked(cand == candidatoSelecionado);

            return convertView;
        }
    }
}