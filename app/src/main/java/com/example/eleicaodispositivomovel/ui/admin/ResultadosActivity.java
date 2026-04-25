package com.example.eleicaodispositivomovel.ui.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// Importações da biblioteca de Gráficos
import com.example.eleicaodispositivomovel.data.DatabaseHelper;
import com.example.eleicaodispositivomovel.R;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.components.Legend;

public class ResultadosActivity extends AppCompatActivity {

    private TextView textTotalResultados;
    private PieChart pieChartCandidatos;
    private HorizontalBarChart barChartProblemas;
    private DatabaseHelper bancoDeDados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultados);

        textTotalResultados = findViewById(R.id.textTotalResultados);
        pieChartCandidatos = findViewById(R.id.pieChartCandidatos);
        barChartProblemas = findViewById(R.id.barChartProblemas);
        bancoDeDados = new DatabaseHelper(this);

        gerarGraficos();
    }

    private void gerarGraficos() {
        int totalEntrevistados = bancoDeDados.getTotalEntrevistados();
        textTotalResultados.setText(getString(R.string.quantidade_entrevistados, totalEntrevistados));

        if (totalEntrevistados == 0) {
            Toast.makeText(this, "Nenhuma pesquisa registrada ainda.", Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Integer> contagemVotos = bancoDeDados.getContagemVotosEstimulada();
        configurarGraficoPizza(contagemVotos);

        Map<String, Integer> contagemProblemas = calcularContagemDeProblemas();
        configurarGraficoColunas(contagemProblemas);
    }

    private void configurarGraficoPizza(Map<String, Integer> dados) {
        ArrayList<PieEntry> entradas = new ArrayList<>();

        for (Map.Entry<String, Integer> entrada : dados.entrySet()) {
            entradas.add(new PieEntry(entrada.getValue(), entrada.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entradas, "");
        ArrayList<Integer> listaDeCores = new ArrayList<>();

        for (int cor : ColorTemplate.MATERIAL_COLORS) listaDeCores.add(cor);
        for (int cor : ColorTemplate.COLORFUL_COLORS) listaDeCores.add(cor);
        for (int cor : ColorTemplate.JOYFUL_COLORS) listaDeCores.add(cor);
        for (int cor : ColorTemplate.VORDIPLOM_COLORS) listaDeCores.add(cor);
        for (int cor : ColorTemplate.PASTEL_COLORS) listaDeCores.add(cor);

        dataSet.setColors(listaDeCores);
        dataSet.setValueTextSize(16f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        pieData.setValueFormatter(new PercentFormatter(pieChartCandidatos));

        pieChartCandidatos.setUsePercentValues(true);
        pieChartCandidatos.getDescription().setEnabled(false);

        pieChartCandidatos.setEntryLabelTextSize(20f);

        pieChartCandidatos.setDrawEntryLabels(false);
        pieChartCandidatos.animateY(1000);

        pieChartCandidatos.setUsePercentValues(true);
        pieChartCandidatos.getDescription().setEnabled(false);
        pieChartCandidatos.setDrawEntryLabels(false);
        pieChartCandidatos.animateY(1000);

        // ✅ ADICIONE ESTE BLOCO para aumentar a legenda
        Legend legenda = pieChartCandidatos.getLegend();
        legenda.setTextSize(14f);          // Tamanho do nome dos candidatos
        legenda.setFormSize(14f);          // Tamanho do quadradinho de cor
        legenda.setXEntrySpace(10f);       // Espaço entre itens na horizontal
        legenda.setYEntrySpace(6f);        // Espaço entre itens na vertical
        legenda.setWordWrapEnabled(true);  // Quebra linha se o nome for longo

        pieChartCandidatos.setData(pieData);
        pieChartCandidatos.invalidate();
    }

    private void configurarGraficoColunas(Map<String, Integer> dados) {
        ArrayList<BarEntry> entradas = new ArrayList<>();
        ArrayList<String> nomesProblemas = new ArrayList<>();

        List<Map.Entry<String, Integer>> listaOrdenada = new ArrayList<>(dados.entrySet());

        Collections.sort(listaOrdenada, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
                return o1.getValue().compareTo(o2.getValue());
            }
        });

        int index = 0;
        for (Map.Entry<String, Integer> entrada : listaOrdenada) {
            entradas.add(new BarEntry(index, entrada.getValue()));
            nomesProblemas.add(entrada.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entradas, "Quantidade de Votos");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextSize(12f);

        dataSet.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.7f);

        barChartProblemas.setData(barData);
        barChartProblemas.getDescription().setEnabled(false);
        barChartProblemas.animateY(1000);
        barChartProblemas.getLegend().setEnabled(false);

        XAxis xAxis = barChartProblemas.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(nomesProblemas));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelCount(nomesProblemas.size());
        xAxis.setTextSize(16f);

        YAxis eixoEsquerdo = barChartProblemas.getAxisLeft();
        eixoEsquerdo.setDrawLabels(false);
        eixoEsquerdo.setDrawGridLines(false);
        eixoEsquerdo.setAxisMinimum(0f);

        YAxis eixoDireito = barChartProblemas.getAxisRight();
        eixoDireito.setEnabled(false);

        barChartProblemas.setExtraLeftOffset(15f);

        barChartProblemas.invalidate();
    }

    private Map<String, Integer> calcularContagemDeProblemas() {
        Map<String, Integer> mapaProblemas = new HashMap<>();
        List<String> listaDeTodosProblemas = bancoDeDados.getTodosProblemas();

        for (String linhaProblemas : listaDeTodosProblemas) {
            String[] problemasSeparados = linhaProblemas.split(",");
            for (String problema : problemasSeparados) {
                String p = problema.trim();
                if (!p.isEmpty()) {
                    mapaProblemas.put(p, mapaProblemas.getOrDefault(p, 0) + 1);
                }
            }
        }
        return mapaProblemas;
    }
}