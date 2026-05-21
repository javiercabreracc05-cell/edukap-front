package com.edukap.front.controller;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.fxml.FXML;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

import java.util.ArrayList;
import java.util.Optional;
import javafx.scene.control.ComboBox;
public class AsignaturaController {

    @FXML
    private FlowPane verAsignatura;
    @FXML
    public void initialize() {
        cargarAsignaturas();
    }

    
    
    
    
    private void cargarAsignaturas(){
        verAsignatura.getChildren().clear();

        try{
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asignaturas"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");
                if (json.trim().isEmpty()) return;

                
             // donde se esta creado la tarjeta es decir la forma tarejta           
                
                String[] asignaturas = json.split("\\},\\{");
                for(String asignaturaJson : asignaturas){
                    asignaturaJson = asignaturaJson.replace("{","").replace("}","");
                    int id=Integer.parseInt(obtenerValor(asignaturaJson,"id"));
                    String nombre = obtenerValor(asignaturaJson,"nombre");
                    crearTarjetaAsignatura(id,nombre,"0");
                }
            }

            
            
        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }

    private String obtenerValor(String texto,String campo){
        String[] partes = texto.split(",");
        for(String parte : partes){
            if(parte.contains("\"" + campo + "\"")){
                String[] valor= parte.split(":");
                return valor[1].replace("\"","").trim();
            }
        }
        
        
        return "";
    }


    //Esto se puede eliminar, era de ejemplo para ir probando el front, lo dejo por si en algun momento
    //se quiere rediseñar y sea mas facil probar sin tener que crear datos de nuevo
    private void crearTarjetaAsignatura(int id, String nombre, String cursos){

        VBox tarjeta = new VBox(15);
        tarjeta.getStyleClass().add("card");
        tarjeta.setPrefWidth(350);

        ArrayList<String> listaCursos = new ArrayList<>();
        listaCursos.add("1º ESO A");
        listaCursos.add("2º ESO B");
        listaCursos.add("3º ESO A");
        listaCursos.add("1º Bachillerato");

        Label tituloTarjeta = new Label("Asignatura:");
        tituloTarjeta.setStyle("-fx-text-fill: #1E3A8A; -fx-font-size:16px; -fx-font-weight: bold;");

        Button btnVer = new Button("Ver");
        btnVer.getStyleClass().add("btnEditar");
        btnVer.setPrefWidth(60);

        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btnEditar");
        btnEditar.setPrefWidth(70);

        Button btnBorrar = new Button("Borrar");
        btnBorrar.getStyleClass().add("btnEliminar");
        btnBorrar.setPrefWidth(70);

        HBox acciones = new HBox(10,btnVer,btnEditar,btnBorrar);

        tituloTarjeta.setPrefWidth(120);
        HBox cabecera = new HBox(10,tituloTarjeta,acciones);

        Label lblNombre = new Label(nombre);
        lblNombre.getStyleClass().add("titulo-principal");
        lblNombre.setWrapText(true);

        Label lblTexto = new Label("Impartida en:");
        lblTexto.getStyleClass().add("subtitulo");

        Label lblCursos = new Label(cursos + " curso(s)");
        lblCursos.getStyleClass().add("contadorAzul");

        
        btnVer.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                verCursosAsociados(listaCursos);
            }
        });
        
        
        btnEditar.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                editarAsignatura(id,lblNombre);
            }
        });

        
        
        btnBorrar.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                borrarAsignaturaBackend(id);
            }
        });

        tarjeta.getChildren().add(cabecera);
        tarjeta.getChildren().add(lblNombre);
        tarjeta.getChildren().add(lblTexto);
        tarjeta.getChildren().add(lblCursos);

        verAsignatura.getChildren().add(tarjeta);
  
    
    
    }


    @FXML
    private void abrirNuevaAsignatura(){
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nueva Asignatura");

        
        Label titulo = new Label("Nueva Asignatura");
        titulo.setStyle("-fx-text-fill: #1E3A8A;-fx-font-size:28px;-fx-font-weight: bold;");

        Label lblNombre = new Label("Nombre de la Asignatura");
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        
        
        TextField txtNombreAsig = new TextField();
        txtNombreAsig.setPromptText("Ej: Matemáticas");

        Label lblCurso = new Label("Curso");
        lblCurso.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        
        ComboBox<String> cmbCurso = new ComboBox<>();
        cmbCurso.setPromptText("Selecciona un curso");

        cargarCursosCombo(cmbCurso);

        VBox contenido = new VBox(15);
        contenido.setPrefWidth(400);
        contenido.setPrefHeight(200);
        contenido.setStyle("-fx-background-color: white");

        contenido.getChildren().add(titulo);
        contenido.getChildren().add(lblNombre);
        contenido.getChildren().add(txtNombreAsig);
        contenido.getChildren().add(lblCurso);
        contenido.getChildren().add(cmbCurso);

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnGuardar = new ButtonType("Guardar");
        ButtonType btnCancelar = new ButtonType("Cancelar");

        dialogo.getDialogPane().getButtonTypes().addAll(btnCancelar,btnGuardar);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if(resultado.isPresent() && resultado.get()== btnGuardar){
            guardarAsignaturaBackend(
                    txtNombreAsig.getText(),
                    cmbCurso.getValue()
            );
        }
    }
//Estructura igual que siempre se guarda y se busca el id 
    private void guardarAsignaturaBackend(String nombre,String nombreCurso){
        try{
            String json="{\"nombre\":\"" + nombre + "\"}";

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asignaturas"))
                    .header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            
            
            
            String idAsignatura=obtenerIdAsignatura(nombre);
            String idCurso=obtenerIdCurso(nombreCurso);

            asignarCursoAsignatura(idCurso,idAsignatura);

            
            if(respuesta.statusCode() == 200 || respuesta.statusCode() == 201){
                cargarAsignaturas();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }

    
    private String obtenerIdAsignatura(String nombreAsignatura){
        try{
            
        	HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion= HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asignaturas"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() != 200) return "";

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            
            
            if (json.trim().isEmpty()) return "";

            String[] asignaturas = json.split("\\},\\{");
            for(String asignaturaJson : asignaturas){
                asignaturaJson = asignaturaJson.replace("{","").replace("}","");
                String nombre = obtenerValor(asignaturaJson,"nombre");
                if(nombre.equals(nombreAsignatura)){
                    return obtenerValor(asignaturaJson,"id");
                }
            }

        } catch(Exception exception){
            exception.printStackTrace(); }
        return "";
    }

    private void asignarCursoAsignatura(String idCurso,String idAsignatura){
        try{
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/curso-asignaturas?idCurso=" + idCurso + "&idAsignatura=" + idAsignatura))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

        } catch (Exception exception){
            exception.printStackTrace();
        }
    }

    
    private void cargarCursosCombo(ComboBox<String>combo){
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
                    String nombre = obtenerValor(cursoJson,"nombre");
                    combo.getItems().add(nombre);
                }
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }

    // busco el id del curso por nombre para luego hacer la asignacion
    private String obtenerIdCurso(String nombreCurso){
        try{
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() != 200) return "";

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            if (json.trim().isEmpty()) return "";

            String[] cursos = json.split("\\},\\{");
            for(String cursoJson : cursos){
                cursoJson = cursoJson.replace("{","").replace("}","");
                String nombre = obtenerValor(cursoJson,"nombre");
                if(nombre.equals(nombreCurso)){
                    return obtenerValor(cursoJson,"id");
                }
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }

        return "";
    }

    private void editarAsignatura(int id, Label lblNombre){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Editar Asignatura");

        Label titulo = new Label("Editar Asignatura");
        titulo.setStyle("-fx-text-fill: #1E3A8A;-fx-font-size:28px;-fx-font-weight: bold;");

        Label texto = new Label("Nombre de la Asignatura");
        texto.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        TextField txtNombreAsig = new TextField();
        txtNombreAsig.setText(lblNombre.getText());

        VBox contenido = new VBox(15);
        contenido.setPrefWidth(400);
        contenido.setPrefHeight(200);
        contenido.setStyle("-fx-background-color: white");

        contenido.getChildren().add(titulo);
        contenido.getChildren().add(texto);
        contenido.getChildren().add(txtNombreAsig);

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnGuardar = new ButtonType("Guardar");
        ButtonType btnCancelar = new ButtonType("Cancelar");

        dialogo.getDialogPane().getButtonTypes().addAll(btnCancelar,btnGuardar);

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if(resultado.isPresent() && resultado.get() == btnGuardar){
            editarAsignaturaBackend(id,txtNombreAsig.getText());
        }
    }

    
    
    private void editarAsignaturaBackend(int id, String nombre){
        try{
            String json="{\"nombre\":\"" + nombre + "\"}";

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asignaturas/" + id))
                    .header("Content-Type","application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                cargarAsignaturas();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }

    private void borrarAsignaturaBackend(int id){
        try{
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asignaturas/" + id))
                    .DELETE()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200 || respuesta.statusCode() == 204){
                cargarAsignaturas();
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }
    }


    private void verCursosAsociados(ArrayList<String> listaCursos){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Cursos Asociados");
        VBox contenido = new VBox(15);
        contenido.setPrefWidth(500);
        contenido.setPrefHeight(300);
        contenido.setStyle("-fx-background-color: white");

        Label titulo = new Label("Cursos Asociados");
        titulo.setStyle("-fx-text-fill: #1E3A8A;-fx-font-size:28px;-fx-font-weight: bold;");
        contenido.getChildren().add(titulo);

       
        
        
        for(String curso : listaCursos){
            Label label = new Label("• " + curso);
            label.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
            contenido.getChildren().add(label);
        }

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnCerrar = new ButtonType("Cerrar");
        dialogo.getDialogPane().getButtonTypes().add(btnCerrar);

        
        dialogo.showAndWait();
    }
}
