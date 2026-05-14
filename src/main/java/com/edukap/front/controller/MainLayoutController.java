package com.edukap.front.controller;

import com.edukap.front.navegacion.PantallasManager;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

public class MainLayoutController {

    @FXML
    private StackPane contenedorPrincipal;

    @FXML
    public void initialize(){
        PantallasManager.setContenedorPrincipal(contenedorPrincipal);
        PantallasManager.cargarPantalla("dashboard.fxml");
        
    
    }

    
    @FXML
    private void abrirPanel(){
        PantallasManager.cargarPantalla("dashboard.fxml");
    }

    
    @FXML
    private void abrirCursos(){
        PantallasManager.cargarPantalla("cursos.fxml");
   
    }
    
    
    @FXML
    private void abrirAsignaturas(){
        PantallasManager.cargarPantalla("asignaturas.fxml");
    
    }
    
    
    @FXML
    private void abrirAlumnos(){
        PantallasManager.cargarPantalla("alumnos.fxml");
   
    }

    
    @FXML
    private void abrirRegistro(){
        PantallasManager.cargarPantalla("registro.fxml");
   
    
    }

    @FXML
    private void abrirInformes(){
        PantallasManager.cargarPantalla("informes.fxml");
    
    }
    
    
    @FXML
    private void abrirConfiguracion() {
        PantallasManager.cargarPantalla("configuracion.fxml");

    }

}
