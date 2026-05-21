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
import javafx.scene.control.ComboBox;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
public class CursoController {

	
	
	
    @FXML
    private FlowPane listaCursos;
    @FXML
    public void initialize(){
        cargarCursos();
        }


    //donde se crean las tarjetasel getChildren clear es como que limpi a
    private void cargarCursos(){
        listaCursos.getChildren().clear();

        try{
        	
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            
            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");

                
                if (json.trim().isEmpty()) return;

                String[] cursos = json.split("\\},\\{");

                for(String cursoJson : cursos){
                    cursoJson = cursoJson.replace("{","").replace("}","");
                    int id=Integer.parseInt(obtenerValor(cursoJson,"id"));
                    String nombre = obtenerValor(cursoJson,"nombre");
                    String etapa = obtenerValor(cursoJson,"etapa");

                    crearTarjetaCurso(id,nombre,etapa,"0","0");
                }
            }

        } 
        
        catch(Exception error){
            error.printStackTrace();
        }
    }

    
    
    private String obtenerValor(String texto, String campo) {
        String[] partes = texto.split(",");
        for(String parte : partes){
            if(parte.contains("\"" + campo + "\"")){
                String[] valor = parte.split(":");
                return valor[1].replace("\"","").trim();}
        }
        
        return "";
    }

//Esto s epue
    private void crearTarjetaCurso(int id,String nombre,String etapa,String alumnos,String asignaturas){
        VBox tarjeta=new VBox(15);
        tarjeta.getStyleClass().add("card");
        tarjeta.setPrefWidth(350);
        
        

        java.util.ArrayList<String> listaAsignaturas = new java.util.ArrayList<>();
        listaAsignaturas.add("Matemáticas");
        listaAsignaturas.add("Lengua");
        listaAsignaturas.add("Inglés");

        Label lblNombre=new Label(nombre);
        lblNombre.getStyleClass().add("titulo-principal");
        Label lblEtapa=new Label(etapa);
        lblEtapa.getStyleClass().add("subtitulo");

        
        
        Button btnEditar=new Button("Editar");
        btnEditar.getStyleClass().add("btnEditar");
        btnEditar.setPrefWidth(70);

        btnEditar.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                editarCurso(id,lblNombre,lblEtapa);
            }
        });

        
        Button btnBorrar=new Button("Borrar");
        btnBorrar.getStyleClass().add("btnEliminar");
        btnBorrar.setPrefWidth(70);

        btnBorrar.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                borrarCursoBackend(id);
            }
        });

        //hay botones de pueba de mejora que se va a proponer como mejora durane la presentacion que no guardan nada
        lblNombre.setWrapText(true);
        lblNombre.setMaxWidth(190);

        HBox acciones = new HBox(10,btnEditar,btnBorrar);

        VBox textos = new VBox(3,lblNombre,lblEtapa);
        textos.setPrefWidth(180);

        HBox cabecera = new HBox(10,textos,acciones);

        Button btnAlumnos=new Button("Ver alumnos");
        btnAlumnos.setPrefWidth(180);
        btnAlumnos.getStyleClass().add("card");

        btnAlumnos.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                verAlumnos(nombre);
            }
        });

        
        
        Label numAlumnos=new Label(alumnos);
        numAlumnos.getStyleClass().add("contadorAzul");

        HBox filaAlumnos=new HBox(10,btnAlumnos,numAlumnos);

        Button btnAsignaturas=new Button("Ver Asignaturas");
        btnAsignaturas.setPrefWidth(180);
        btnAsignaturas.getStyleClass().add("card");

        btnAsignaturas.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                verAsignaturas(listaAsignaturas);
            }
        });

        
        Label numAsignaturas = new Label(asignaturas);
        numAsignaturas.getStyleClass().add("contadorVerde");
        HBox filaAsignaturas=new HBox(10,btnAsignaturas,numAsignaturas);

        Button btnAsignar = new Button("Asignar Asignatura");
        btnAsignar.getStyleClass().add("btnAsignar");
        btnAsignar.setPrefWidth(300);

        btnAsignar.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                asignarAsignatura(nombre,listaAsignaturas);
            }
        });

        tarjeta.getChildren().add(cabecera);
        tarjeta.getChildren().add(filaAlumnos);
        tarjeta.getChildren().add(filaAsignaturas);
        tarjeta.getChildren().add(btnAsignar);

        listaCursos.getChildren().add(tarjeta);
    }


    
    @FXML
    private void abrirNuevoCurso(){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo Curso");

        Label lblNombre=new Label("Nombre del Curso");
        lblNombre.getStyleClass().add("titulo-principal");
        TextField txtNombre=new TextField();
        txtNombre.setPromptText("Ej:1º ESO A");

        Label lblEtapa = new Label("Etapa");
        lblEtapa.getStyleClass().add("subtitulo");
        TextField txtEtapa=new TextField();
        txtEtapa.setPromptText("Ej:ESO,Colegio,2ºDAM");

        
        
       
        VBox contenido=new VBox(25);
        contenido.getChildren().add(lblNombre);
        contenido.getChildren().add(txtNombre);
        contenido.getChildren().add(lblEtapa);
        contenido.getChildren().add(txtEtapa);

        
        dialogo.getDialogPane().setContent(contenido);

        
        ButtonType btnGuardar=new ButtonType("Guardar");
        ButtonType btnCancelar=new ButtonType("Cancelar");
        dialogo.getDialogPane().getButtonTypes().addAll(btnGuardar,btnCancelar);

        Optional<ButtonType> resultado = dialogo.showAndWait();
        if(resultado.isPresent() && resultado.get() == btnGuardar){
            guardarCursoBackend(
                    txtNombre.getText(),
                    txtEtapa.getText()
            );
        }
    }

    private void guardarCursoBackend(String nombre, String etapa){
        try{
            String json="{\"nombre\":\"" + nombre + "\",\"etapa\":\"" + etapa + "\"}";
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            
            
            HttpResponse<String>respuesta = cliente.send(
                    peticion,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("Código crear curso: " + respuesta.statusCode());
            System.out.println("Respuesta crear curso: " + respuesta.body());

            
            if(respuesta.statusCode() == 200 || respuesta.statusCode() == 201){
                cargarCursos();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }
//|| = o 
    
    
    
    
    private void borrarCursoBackend(int id){
        try{
            HttpClient cliente = HttpClient.newHttpClient();

            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + id))
                    .DELETE()
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    peticion,
                    HttpResponse.BodyHandlers.ofString()
            );

            System.out.println("Código borrar curso: " + respuesta.statusCode());

            if(respuesta.statusCode() == 200 || respuesta.statusCode() == 204){
                cargarCursos();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }

    
    
    private void editarCurso(int id, Label lblNombre, Label lblEtapa){
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar Curso");

        TextField txtNombre = new TextField();
        TextField txtEtapa = new TextField();
        txtNombre.setText(lblNombre.getText());
        txtEtapa.setText(lblEtapa.getText());

        VBox contenido = new VBox(15);
        contenido.getChildren().add(new Label("Nombre del Curso"));
        contenido.getChildren().add(txtNombre);
        contenido.getChildren().add(new Label("Etapa"));
        contenido.getChildren().add(txtEtapa);

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnGuardar = new ButtonType("Guardar");
        ButtonType btnCancelar = new ButtonType("Cancelar");
        dialogo.getDialogPane().getButtonTypes().addAll(btnGuardar,btnCancelar);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if(resultado.isPresent() && resultado.get() == btnGuardar){
            editarCursoBackend(id,txtNombre.getText(),txtEtapa.getText());
        }
    }

    private void editarCursoBackend(int id, String nombre, String etapa){
        try{
            String json="{\"nombre\":\"" + nombre + "\",\"etapa\":\"" + etapa + "\"}";

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + id))
                    .header("Content-Type","application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                cargarCursos();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }

    @FXML
    private void borrarCurso(){
        System.out.println("Borrar curso");
    }

    @FXML
    private void verAlumnos(String nombreCurso){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Alumnos del Curso");

        VBox contenido = new VBox(15);
        contenido.setPrefWidth(500);
        contenido.setPrefHeight(300);
        contenido.setStyle("-fx-background-color: white");

        Label titulo = new Label("Alumnos del Curso");
        titulo.setStyle("-fx-text-fill: #1E3A8A;-fx-font-size:28px;fx-font-weight: bold;");

        // estos alumnos son de prueba, estan hardcodeados
        Label alumno1 = new Label("• María García López");
        alumno1.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        Label alumno2 = new Label("• Carlos Martínez Ruiz");
        alumno2.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        Label alumno3 = new Label("• Pablo Torres García");
        alumno3.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        contenido.getChildren().add(titulo);
        contenido.getChildren().add(alumno1);
        contenido.getChildren().add(alumno2);
        contenido.getChildren().add(alumno3);

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnCerrar = new ButtonType("Cerrar");
        dialogo.getDialogPane().getButtonTypes().add(btnCerrar);

        dialogo.showAndWait();
    }

    @FXML
    private void verAsignaturas(java.util.ArrayList<String> listaAsignaturas){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Asignaturas");

        VBox contenido = new VBox(15);
        contenido.setPrefWidth(500);
        contenido.setPrefHeight(300);
        contenido.setStyle("-fx-background-color: white");

        Label titulo = new Label("Asignaturas Curso");
        titulo.setStyle("-fx-text-fill: #1E3A8A;-fx-font-size:28px;fx-font-weight: bold;");

        contenido.getChildren().add(titulo);

        for(String asignatura : listaAsignaturas){
            Label label = new Label("• " + asignatura);
            label.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
            contenido.getChildren().add(label);
        }

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnCerrar = new ButtonType("Cerrar");
        dialogo.getDialogPane().getButtonTypes().add(btnCerrar);

        dialogo.showAndWait();
    }

    
    
    
    
    @FXML
    private void asignarAsignatura(String nombreCurso,java.util.ArrayList<String>listaAsignaturas){

    	
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Asignar Asignatura");

        
        VBox contenido = new VBox(15);
        contenido.setPrefWidth(400);
        contenido.setPrefHeight(200);
        contenido.setStyle("-fx-background-color: white");

        
        
        Label titulo = new Label("Asignar Asignatura");
        titulo.setStyle("-fx-text-fill: #1E3A8A; -fx-font-size:28px; -fx-font-weight: bold;");

        
        
        Label texto = new Label("Selecciona una asignatura");

        
        
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().add("-- Selecciona --");
        combo.getItems().add("Física");
        combo.getItems().add("Química");
        combo.getItems().add("Geografía");
        combo.setValue("-- Selecciona --");
        combo.setPrefWidth(350);

        contenido.getChildren().add(titulo);
        contenido.getChildren().add(texto);
        contenido.getChildren().add(combo);

        
        dialogo.getDialogPane().setContent(contenido);

        
        ButtonType btnGuardar = new ButtonType("Guardar");
        ButtonType btnCancelar = new ButtonType("Cancelar");

        dialogo.getDialogPane().getButtonTypes().addAll(btnGuardar,btnCancelar);

        
        dialogo.showAndWait();
        listaAsignaturas.add(combo.getValue());
        System.out.println("Asignatura asignada a " + nombreCurso + ": " + combo.getValue());
    }

}
