package com.example.eleicaodispositivomovel.data;

import android.content.ContentValues;
import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import java.io.IOException;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.Normalizer;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Eleicoes2026.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_PESQUISA = "pesquisa";
    public static final String COL_ID = "id";
    public static final String COL_NOME = "nome";
    public static final String COL_CELULAR = "celular";
    public static final String COL_CANDIDATO = "candidato";
    public static final String COL_CANDIDATO_ESPONTANEA = "candidato_espontanea";
    public static final String COL_PROBLEMAS = "problemas";
    public static final String COL_DATA_HORA = "data_hora";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PESQUISA + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOME + " TEXT, " +
                COL_CELULAR + " TEXT, " +
                COL_CANDIDATO + " TEXT, " +
                COL_CANDIDATO_ESPONTANEA + " TEXT, " +
                COL_PROBLEMAS + " TEXT, " +
                COL_DATA_HORA + " TEXT, " +
                COL_LATITUDE + " REAL, " +
                COL_LONGITUDE + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PESQUISA);
        onCreate(db);
    }

    public boolean inserirPesquisa(String nome, String celular, String candidato, String candidatoEspontanea, String problemas, String dataHora, double lat, double lon) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_NOME, nome);
        contentValues.put(COL_CELULAR, celular);
        contentValues.put(COL_CANDIDATO, candidato);
        contentValues.put(COL_CANDIDATO_ESPONTANEA, candidatoEspontanea);
        contentValues.put(COL_PROBLEMAS, problemas);
        contentValues.put(COL_DATA_HORA, dataHora);
        contentValues.put(COL_LATITUDE, lat);
        contentValues.put(COL_LONGITUDE, lon);

        long result = db.insert(TABLE_PESQUISA, null, contentValues);
        return result != -1;
    }
    public int getTotalEntrevistados() {
        String query = "SELECT * FROM " + TABLE_PESQUISA;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        int total = cursor.getCount();
        cursor.close();
        return total;
    }

    public void limparDados() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_PESQUISA);
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='" + TABLE_PESQUISA + "'");
    }

    public List<String> getListaEleitores(Context context) {
        List<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PESQUISA, null);

        if (cursor.moveToFirst()) {
            Geocoder geocoder = new Geocoder(context, new Locale("pt", "BR"));

            do {
                String nome = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME));
                String celular = cursor.getString(cursor.getColumnIndexOrThrow(COL_CELULAR));
                String dataHora = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATA_HORA));
                String candidato = cursor.getString(cursor.getColumnIndexOrThrow(COL_CANDIDATO));

                double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE));
                double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE));

                String localizacaoMapeada;

                try {
                    List<Address> enderecos = geocoder.getFromLocation(latitude, longitude, 1);

                    if (enderecos != null && !enderecos.isEmpty()) {
                        String cidade = enderecos.get(0).getLocality();
                        if (cidade == null) {
                            cidade = enderecos.get(0).getSubAdminArea();
                        }
                        String estado = enderecos.get(0).getAdminArea();

                        localizacaoMapeada = cidade + " - " + estado;
                    } else {
                        localizacaoMapeada = "Endereço não encontrado";
                    }
                } catch (IOException e) {
                    localizacaoMapeada = "Lat " + latitude + ", Lon " + longitude;
                }

                String infoEleitor = "Nome: " + nome + "\n" +
                        "Celular: " + celular + "\n" +
                        "Data/Hora: " + dataHora + "\n" +
                        "Localização: " + localizacaoMapeada + "\n" +
                        "Voto: " + candidato;

                lista.add(infoEleitor);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public Map<String, Integer> getContagemVotosEstimulada() {
        Map<String, Integer> contagem = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_CANDIDATO + ", COUNT(*) as total_votos FROM " + TABLE_PESQUISA + " GROUP BY " + COL_CANDIDATO + " ORDER BY total_votos DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String candidato = cursor.getString(0);
                int votos = cursor.getInt(1);
                contagem.put(candidato, votos);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return contagem;
    }

    public Map<String, Integer> getContagemVotosEspontanea(){
        Map<String, Integer> contagem = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_CANDIDATO_ESPONTANEA + "FROM " + TABLE_PESQUISA;
        Cursor cursor = db.rawQuery(query, null);

        if(cursor.moveToFirst()) {
            do {
                String candidatoBruto = cursor.getString(0);

                String candidatoLimpo = normaliazarNomeCandidato(candidatoBruto);

                int totalAtual = contagem.containsKey(candidatoLimpo) ? contagem.get(candidatoLimpo) : 0;
                contagem.put(candidatoLimpo, totalAtual + 1);
            } while (cursor.moveToNext());
        }
            cursor.close();
            return contagem;
    }

    public boolean existeEleitor(String celular) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PESQUISA + " WHERE " + COL_CELULAR + "=?", new String[]{celular});
        boolean existe = cursor.getCount() > 0;
        cursor.close();

        return existe;
    }

    public List<String> getTodosProblemas() {
        List<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_PROBLEMAS + " FROM " + TABLE_PESQUISA, null);

        if (cursor.moveToFirst()) {
            do {
                lista.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public String normaliazarNomeCandidato(String input) {
        if(input == null || input.trim().isEmpty()){
            return "Não Respondeu";
        }
        String normalizado = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                .toLowerCase()
                .trim();

        if (normalizado.contains("lula") || normalizado.contains("luis inacio") || normalizado.contains("pt")) {
            return "Lula";
        }
        else if (normalizado.contains("bolsonaro") || normalizado.contains("flavio") || normalizado.contains("pl")|| normalizado.contains("jair")){
            return "Flavio Bolsonaro";
        }
        else if (normalizado.contains("renan") || normalizado.contains("renan santos") || normalizado.contains("missao") || normalizado.contains("santos")){
            return "Renan Santos";
        }
        else if (normalizado.contains("ciro") || normalizado.contains("ciro gomes") || normalizado.contains("psdb") || normalizado.contains("gomes")){
            return "Ciro Gomes";
        }
        else if (normalizado.contains("samara") || normalizado.contains("samara martins") || normalizado.contains("mdb") || normalizado.contains("martins")){
            return "Samara Martins";
        }
        else if (normalizado.contains("branco") || normalizado.contains("nulo") || normalizado.contains("ninguem")|| normalizado.contains("nao sei") || normalizado.contains("sei la")){
            return "Nulo / Branco";
        }
        else {
            return "Outros";
        }
    }

}