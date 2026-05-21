package com.edukap.front.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DashboardController {

    @FXML private Label lblTotalEstudiantes;
    @FXML private Label lblCalificacionPromedio;
    @FXML private Label lblAsistenciaPromedio;
    @FXML private Label lblCursosActivos;

    @FXML private BarChart<String, Number> graficoCursos;

    @FXML
    public void initialize() {
        cargarDashboard();
    }

    private void cargarDashboard() {
        cargarTotalEstudiantes();
        cargarCalificacionPromedio();
        cargarAsistenciaPromedio();
        cargarCursosActivos();
        cargarGraficaPromedioGeneral();
    }

    private void cargarTotalEstudiantes() {
        try {
            String respuesta = hacerGet("http://localhost:8080/api/alumnos/total");
            lblTotalEstudiantes.setText(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarCalificacionPromedio() {
        try {
            String respuesta = hacerGet("http://localhost:8080/api/notas/promedio");
            double promedio = Double.parseDouble(respuesta);
            lblCalificacionPromedio.setText(String.format("%.1f", promedio));
        } catch (Exception e) {
            e.printStackTrace();
            lblCalificacionPromedio.setText("0.0");
        }
    }

    private void cargarAsistenciaPromedio() {
        try {
            String respuesta = hacerGet("http://localhost:8080/api/asistencias/promedio");
            double asistencia = Double.parseDouble(respuesta);
            lblAsistenciaPromedio.setText(String.format("%.0f%%", asistencia));
        } catch (Exception e) {
            e.printStackTrace();
            lblAsistenciaPromedio.setText("0%");
        }
    }

    private void cargarCursosActivos() {
        try {
            String respuesta = hacerGet("http://localhost:8080/api/cursos/total");
            lblCursosActivos.setText(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarGraficaPromedioGeneral() {
        try {
            String respuesta = hacerGet("http://localhost:8080/api/notas/promedio");
            double promedio = Double.parseDouble(respuesta);

            graficoCursos.getData().clear();

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.getData().add(new XYChart.Data<>("General", promedio));

            graficoCursos.getData().add(serie);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String hacerGet(String url) throws Exception {
        HttpClient cliente = HttpClient.newHttpClient();

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> respuesta = cliente.send(
                peticion,
                HttpResponse.BodyHandlers.ofString()
        );

        if (respuesta.statusCode() == 200) {
            return respuesta.body();
        }

        return "0";
    }
}