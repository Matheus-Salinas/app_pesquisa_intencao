package com.example.eleicaodispositivomovel.ui.entrevista;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.eleicaodispositivomovel.data.DatabaseHelper;
import com.example.eleicaodispositivomovel.R;
import com.example.eleicaodispositivomovel.ui.auth.MainActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DadosEntrevistadoActivity extends AppCompatActivity {

    private static final int CODIGO_PERMISSAO_LOCALIZACAO = 1001;

    private EditText editNome, editCelular;
    private Button btnFinalizarTudo;
    private DatabaseHelper bancoDeDados;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dados_entrevistado);

        editNome = findViewById(R.id.editNome);
        editCelular = findViewById(R.id.editCelular);
        btnFinalizarTudo = findViewById(R.id.btnFinalizarTudo);

        bancoDeDados = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnFinalizarTudo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nome = editNome.getText().toString().trim();
                String celularDigitado = editCelular.getText().toString().trim();

                if (nome.isEmpty() || celularDigitado.isEmpty()) {
                    Toast.makeText(DadosEntrevistadoActivity.this, "Preencha o nome e o celular.", Toast.LENGTH_SHORT).show();
                    return;
                }

                String celularLimpo = celularDigitado.replaceAll("[^0-9]", "");
                if (celularLimpo.length() != 11) {
                    Toast.makeText(DadosEntrevistadoActivity.this, "O celular deve ter 11 números (DDD + 9 dígitos).", Toast.LENGTH_LONG).show();
                    return;
                }

                if (bancoDeDados.existeEleitor(celularLimpo)) {
                    Toast.makeText(DadosEntrevistadoActivity.this, "Este número de celular já foi utilizado em outra pesquisa!", Toast.LENGTH_LONG).show();
                    return;
                }

                verificarPermissaoESalvar(nome, celularLimpo);
            }
        });
    }

    private void verificarPermissaoESalvar(String nome, String celular) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            btnFinalizarTudo.setTag(new String[]{nome, celular});

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    CODIGO_PERMISSAO_LOCALIZACAO
            );
        } else {
            buscarLocalizacaoESalvar(nome, celular);
        }
    }

    private void buscarLocalizacaoESalvar(String nome, String celular) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, "Obtendo localização...", Toast.LENGTH_SHORT).show();

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                .setWaitForAccurateLocation(true)
                .setMinUpdateIntervalMillis(500)
                .setMaxUpdates(1)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                fusedLocationClient.removeLocationUpdates(locationCallback);

                Location location = locationResult.getLastLocation();

                if (location != null) {
                    salvarPesquisa(nome, celular, location.getLatitude(), location.getLongitude());
                } else {
                    Toast.makeText(DadosEntrevistadoActivity.this,
                            "Não foi possível obter localização. Verifique se o GPS está ativado.",
                            Toast.LENGTH_LONG).show();
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
    }

    private void salvarPesquisa(String nome, String celular, double latitude, double longitude) {
        SharedPreferences prefs = getSharedPreferences("MemoriaPesquisa", MODE_PRIVATE);
        String votoEstimulada = prefs.getString("voto_estimulada", "Não respondeu");
        String votoEspontanea = prefs.getString("voto_espontanea", "Não respondeu");
        String problemas = prefs.getString("problemas_escolhidos", "Nenhum");

        SimpleDateFormat formatador = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String dataHora = formatador.format(new Date());

        boolean inseriuComSucesso = bancoDeDados.inserirPesquisa(
                nome, celular, votoEstimulada, votoEspontanea,problemas, dataHora, latitude, longitude
        );

        if (inseriuComSucesso) {
            Toast.makeText(this, "Entrevista salva com sucesso!", Toast.LENGTH_LONG).show();
            prefs.edit().clear().apply();

            Intent intentLogin = new Intent(DadosEntrevistadoActivity.this, MainActivity.class);
            intentLogin.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intentLogin);
            finish();
        } else {
            Toast.makeText(this, "Erro ao salvar no banco de dados.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CODIGO_PERMISSAO_LOCALIZACAO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Object tag = btnFinalizarTudo.getTag();
                if (tag instanceof String[]) {
                    String[] dados = (String[]) tag;
                    buscarLocalizacaoESalvar(dados[0], dados[1]);
                }
            } else {
                Toast.makeText(this, "Permissão de localização negada. A pesquisa não pode ser salva sem localização.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}