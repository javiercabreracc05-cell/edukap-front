package com.edukap.front.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.scene.control.TextField;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import java.util.Optional;

public class CursoController {

    @FXML
    private FlowPane listaCursos;

    
    
    @FXML
    public void initialize(){
        cargarCursos();

    }

    
    
    
    
    //Aqui es donde se crean las tarjetas y elimina lo que había antes recordas el get children
    
    private void cargarCursos(){

        listaCursos.getChildren().clear();

        crearTarjetaCurso("1º ESO A","ESO","3","4");
        crearTarjetaCurso("2º ESO B","ESO","2","4");
        crearTarjetaCurso("3º ESO A","ESO","2","3");
        crearTarjetaCurso("1º Bachillerato","Bachillerato","1","3");
        
        
    }

    

    private void crearTarjetaCurso(String nombre,String etapa,String alumnos,String asignaturas){
        VBox tarjeta= new VBox(15);
        tarjeta.getStyleClass().add("card");
        tarjeta.setPrefWidth(310);

        
        Label lblNombre= new Label(nombre);
        lblNombre.getStyleClass().add("titulo-principal");
        Label lblEtapa= new Label(etapa);
        lblEtapa.getStyleClass().add("subtitulo");

        
        Button btnEditar= new Button("Editar");
        btnEditar.getStyleClass().add("btnEditar");
        btnEditar.setOnAction(new EventHandler<ActionEvent>() {
        	
            @Override
            public void handle(ActionEvent actionEvent){
                System.out.println("Alumno editad:"+nombre);
            }
        });
        
        
        
        Button btnBorrar= new Button("Borrar");
        btnBorrar.getStyleClass().add("btnEliminar");
        
        btnBorrar.setOnAction(new EventHandler<ActionEvent>(){

            @Override
            public void handle(ActionEvent actionEvent) {

                listaCursos.getChildren().remove(tarjeta);
                
            }
});

        
        //Donde si dibuja la tarjeta (fijarse en las etiquetas, que no te pase lo de antes) 

        
        HBox cabecera= new HBox(8,lblNombre,lblEtapa,btnEditar,btnBorrar);

        Button btnAlumnos= new Button("Ver alumnos");
        btnAlumnos.setPrefWidth(180);
        btnAlumnos.getStyleClass().add("card");
        Label numAlumnos= new Label(alumnos);        
        numAlumnos.getStyleClass().add("contadorAzul");
        
        
        
        HBox filaAlumnos= new HBox(10, btnAlumnos, numAlumnos);

        
        Button btnAsignaturas= new Button("Ver Asignaturas");
        btnAsignaturas.setPrefWidth(180);
        btnAsignaturas.getStyleClass().add("card");
        Label numAsignaturas = new Label(asignaturas);
        numAsignaturas.getStyleClass().add("contadorVerde");
        HBox filaAsignaturas= new HBox(10, btnAsignaturas, numAsignaturas);

        Button btnAsignar = new Button("Asignar Asignatura");
        btnAsignar.getStyleClass().add("btnAsignar");
        btnAsignar.setPrefWidth(300);

        tarjeta.getChildren().add(cabecera);
        tarjeta.getChildren().add(filaAlumnos);
        tarjeta.getChildren().add(filaAsignaturas);
        tarjeta.getChildren().add(btnAsignar);

        listaCursos.getChildren().add(tarjeta);
    }
    
    
    
    
    
    
    
    //Pestaña para añadir el nuevo curso (subpantalla) esto lo hace la parte del dialog 
    
    @FXML
    private void abrirNuevoCurso() {

        Dialog<ButtonType>dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo Curso");

        Label lblNombre= new Label("Nombre del Curso");
        lblNombre.getStyleClass().add("titulo-principal");
        TextField txtNombre= new TextField();
        txtNombre.setPromptText("Ej:1º ESO A");

        
        Label lblEtapa = new Label("Etapa");
        lblEtapa.getStyleClass().add("subtitulo");
        TextField txtEtapa= new TextField();
        txtEtapa.setPromptText("Ej:ESO,Bachillerato,Primaria");

        
        
        VBox contenido= new VBox(25);
        contenido.getChildren().add(lblNombre);
        contenido.getChildren().add(txtNombre);
        contenido.getChildren().add(lblEtapa);
        contenido.getChildren().add(txtEtapa);

        
        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnGuardar= new ButtonType("Guardar");
        ButtonType btnCancelar= new ButtonType("Cancelar");
        dialogo.getDialogPane().getButtonTypes().addAll(btnGuardar,btnCancelar);

        Optional<ButtonType> resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get()==btnGuardar) {
            crearTarjetaCurso(txtNombre.getText(), txtEtapa.getText(),"0","0");
        }
    }

    @FXML
    private void editarCurso() {

        System.out.println("Editar curso");
    }

    
     
    
    @FXML
    private void borrarCurso() {

        System.out.println("Borrar curso");

    }

    @FXML
    private void verAlumnos() {

        System.out.println("Ver alumnos");

    }

    @FXML
    private void verAsignaturas() {

        System.out.println("Ver asignaturas");

    }

    @FXML
    private void asignarAsignatura() {

        System.out.println("Asignar asignatura");

    }

}