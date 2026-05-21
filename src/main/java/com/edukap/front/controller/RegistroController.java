package com.edukap.front.controller;

import com.edukap.front.model.Alumno;
import com.edukap.front.model.Asistencia;
import javafx.fxml.FXML;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import java.time.LocalDate;
import java.util.ArrayList;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RegistroController {

    @FXML private ComboBox<String> comboCursoNotas;
    @FXML private ComboBox<String> comboAlumnoNotas;
    @FXML private ComboBox<String> comboAsignaturaNotas;

    @FXML private ComboBox<String> comboCursoAsistencia;
    @FXML private ComboBox<String> comboAlumnoAsistencia;
    @FXML private DatePicker dateFechaAsistencia;

    @FXML private Button btnAsistio;
    @FXML private Button btnNoAsistio;

    @FXML private TextField nota1Eval1;
    @FXML private TextField nota2Eval1;
    @FXML private TextField nota3Eval1;
    @FXML private TextField nota4Eval1;
    @FXML private TextField nota5Eval1;
    @FXML private TextField nota6Eval1;
    @FXML private TextField nota7Eval1;

    @FXML private TextField nota1Eval2;
    @FXML private TextField nota2Eval2;
    @FXML private TextField nota3Eval2;
    @FXML private TextField nota4Eval2;
    @FXML private TextField nota5Eval2;
    @FXML private TextField nota6Eval2;
    @FXML private TextField nota7Eval2;

    @FXML private TextField nota1Eval3;
    @FXML private TextField nota2Eval3;
    @FXML private TextField nota3Eval3;
    @FXML private TextField nota4Eval3;
    @FXML private TextField nota5Eval3;
    @FXML private TextField nota6Eval3;
    @FXML private TextField nota7Eval3;

    @FXML private Label mediaEval1;
    @FXML private Label mediaEval2;
    @FXML private Label mediaEval3;

    
    @FXML private TableView<Asistencia> tablaAsistencias;
    @FXML private TableColumn<Asistencia, String> colFecha;
    @FXML private TableColumn<Asistencia, String> colAlumnoAsistencia;
    @FXML private TableColumn<Asistencia, String> colEstado;

    
    
    @FXML private VBox panelNotas;
    @FXML private VBox panelAsistencia;
    @FXML private VBox panelEditarNotas;

    
    
    private ObservableList<Asistencia> listaAsistencias = FXCollections.observableArrayList();
    private boolean asistio=true;


    
    
    @FXML
    public void initialize(){
        cargarCombos();

        panelNotas.setVisible(true);
        panelAsistencia.setVisible(false);
        panelAsistencia.setManaged(false);

        
        
        panelEditarNotas.setVisible(false);
        panelEditarNotas.setManaged(false);
//recuerda lo de la fecha del backend 
        dateFechaAsistencia.setValue(LocalDate.now());

        //mirarse otra vez cellFactory xCode
        colFecha.setCellFactory(columna -> new TableCell<Asistencia, String>(){
            public void updateItem(String item, boolean empty){
                
            	super.updateItem(item,empty);
                if(empty || getTableRow().getItem() == null){
                    setText(null);
                } else{
                    Asistencia asistencia=(Asistencia) getTableRow().getItem();
                    setText(asistencia.getFecha().toString());
                
                }
            }
            });

        colAlumnoAsistencia.setCellFactory(columna -> new TableCell<Asistencia, String>(){
            public void updateItem(String item, boolean empty){
            	
                super.updateItem(item,empty);
                if(empty || getTableRow().getItem() == null){
                	
                    setText(null);
                } else {
                    Asistencia asistencia=(Asistencia) getTableRow().getItem();
                    setText(asistencia.getAlumno().getNombreCompleto());
                }
            }
            });

        
        
        
        colEstado.setCellFactory(columna -> new TableCell<Asistencia, String>(){
            public void updateItem(String item, boolean empty){
                super.updateItem(item,empty);
                if(empty || getTableRow().getItem() == null){
                    setText(null);
                } else {
                    Asistencia asistencia=(Asistencia) getTableRow().getItem();
                    if(asistencia.isAsistio()){
                        setText("Asistió");
                    } else {
                        setText("No asistió");
                    }
                }
            }});

        
        
        tablaAsistencias.setItems(listaAsistencias);

        
        
        
        btnAsistio.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                asistio=true;
                btnAsistio.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white;");
                btnNoAsistio.setStyle("");
            }
        });

        
        
        btnNoAsistio.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                asistio=false;
                btnNoAsistio.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white;");
                btnAsistio.setStyle("");
            }
        });

        
        
        comboCursoNotas.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                cargarAlumnosNotas();
                cargarAsignaturasNotas();
            }
        });

        
        
        comboCursoAsistencia.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                cargarAlumnosAsistencia();
            }
        });
    }

 //Misma estructura que siempre y guardar casi lo mismo    
    
    private void cargarAlumnosNotas(){
        comboAlumnoNotas.getItems().clear();

        try{
        	
            String nombreCurso = comboCursoNotas.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/alumnos"))
                    .GET()
                    .build();

            
            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");

                
                if (json.trim().isEmpty()) return;

                String[] alumnos = json.split("\\},\\{");
                for(String alumnoJson : alumnos){
                    alumnoJson = alumnoJson.replace("{","").replace("}","");
                    String nombre = obtenerValor(alumnoJson,"nombre");
                    String apellido = obtenerValor(alumnoJson,"apellido");
                    comboAlumnoNotas.getItems().add(nombre + " " + apellido);
                }
            }

        } 
        
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }

    private void cargarAlumnosAsistencia(){
        comboAlumnoAsistencia.getItems().clear();

        try{
            String nombreCurso = comboCursoAsistencia.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/alumnos"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");

                if (json.trim().isEmpty()) return;

                String[] alumnos = json.split("\\},\\{");
                for(String alumnoJson : alumnos){
                    alumnoJson = alumnoJson.replace("{","").replace("}","");
                    String nombre = obtenerValor(alumnoJson,"nombre");
                    String apellido = obtenerValor(alumnoJson,"apellido");
                    comboAlumnoAsistencia.getItems().add(nombre + " " + apellido);
                }
            }

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }}

    
    
    
    
    private void cargarAsignaturasNotas(){
        comboAsignaturaNotas.getItems().clear();

        try{
            String nombreCurso = comboCursoNotas.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/asignaturas"))
                    .GET()
                    .build();

            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            
            
            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");

                if (json.trim().isEmpty()) return;
                String[] relaciones = json.split("\\},\\{");
                for(String relacionJson : relaciones){
                    relacionJson = relacionJson.replace("{","").replace("}","");
                    if(relacionJson.contains("\"asignatura\"")){
                    	
                        String asignaturaJson = relacionJson.substring(relacionJson.indexOf("\"asignatura\""));
                        String nombreAsignatura = obtenerValor(asignaturaJson,"nombre");
                        comboAsignaturaNotas.getItems().add(nombreAsignatura);
                    }
                }
            }

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }

    // esto es importante , lo voy a necesitar varias veces
    private String obtenerIdCurso(String nombreCurso){
        try{
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .GET()
                    .build();

            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode()!=200) return "";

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

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }

        return "";
    }

    
    private void cargarCombos(){
        comboCursoNotas.getItems().clear();
        comboCursoAsistencia.getItems().clear();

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
                    String nombreCurso = obtenerValor(cursoJson,"nombre");
                    comboCursoNotas.getItems().add(nombreCurso);
                    comboCursoAsistencia.getItems().add(nombreCurso);
                }
            }

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }

        
        comboCursoNotas.getSelectionModel().selectFirst();
        comboCursoAsistencia.getSelectionModel().selectFirst();
    }

    
    
    
    private String obtenerValor(String texto,String campo){
        String[] partes = texto.split(",");
        for(String parte : partes){
        	
            if(parte.contains("\"" + campo + "\"")){
                String[] valor = parte.split(":");
                return valor[1].replace("\"","").trim();
            }
            }
        return "";
    }

    
    
    
    
    @FXML
    private void mostrarNotas(){
        panelNotas.setVisible(true);
        panelNotas.setManaged(true);
        panelAsistencia.setVisible(false);
        panelAsistencia.setManaged(false);
    }

    @FXML
    private void mostrarAsistencia(){
        panelAsistencia.setVisible(true);
        panelAsistencia.setManaged(true);
        panelNotas.setVisible(false);
        panelNotas.setManaged(false);
    }

    @FXML
    private void buscarFichaNotas(){
        panelEditarNotas.setVisible(true);
        panelEditarNotas.setManaged(true);
    }

    // lo hice aparte para no repetir el mismo calculo 3 veces, una por evaluacion
    private void calcularMedia(ArrayList<TextField> notas, Label label){
        double suma=0.0;
        int contador=0;

        for(TextField campo : notas){
            if(campo.getText() != null && !campo.getText().equals("")){
                try{
                    double nota = Double.parseDouble(campo.getText());
                    suma = suma + nota;
                    contador = contador + 1;
                } catch(NumberFormatException excepcion){
                    excepcion.printStackTrace();
                }
            }
        }

        if(contador > 0){
            label.setText("Media: " + String.format("%.1f",suma / contador));
        }
    }

    @FXML
    private void guardarNotas(){

        ArrayList<TextField> eval1 = new ArrayList<>();
        eval1.add(nota1Eval1);
        eval1.add(nota2Eval1);
        eval1.add(nota3Eval1);
        eval1.add(nota4Eval1);
        eval1.add(nota5Eval1);
        eval1.add(nota6Eval1);
        eval1.add(nota7Eval1);
        calcularMedia(eval1,mediaEval1);

        ArrayList<TextField> eval2 = new ArrayList<>();
        eval2.add(nota1Eval2);
        eval2.add(nota2Eval2);
        eval2.add(nota3Eval2);
        eval2.add(nota4Eval2);
        eval2.add(nota5Eval2);
        eval2.add(nota6Eval2);
        eval2.add(nota7Eval2);
        calcularMedia(eval2,mediaEval2);

        ArrayList<TextField> eval3 = new ArrayList<>();
        eval3.add(nota1Eval3);
        eval3.add(nota2Eval3);
        eval3.add(nota3Eval3);
        eval3.add(nota4Eval3);
        eval3.add(nota5Eval3);
        eval3.add(nota6Eval3);
        eval3.add(nota7Eval3);
        calcularMedia(eval3,mediaEval3);

        
        try{
            String nombreAlumno= comboAlumnoNotas.getValue();
            String nombreAsignatura = comboAsignaturaNotas.getValue();
            String idAlumno=obtenerIdAlumnoNotas(nombreAlumno);
            String idAsignatura=obtenerIdAsignaturaDelCurso(nombreAsignatura);

            String json = "{"
                    + "\"nota1ev\":" + obtenerNota(nota1Eval1) + ","
                    + "\"nota1ev2\":" + obtenerNota(nota2Eval1) + ","
                    + "\"nota1ev3\":" + obtenerNota(nota3Eval1) + ","
                    + "\"nota1ev4\":" + obtenerNota(nota4Eval1) + ","
                    + "\"nota1ev5\":" + obtenerNota(nota5Eval1) + ","
                    + "\"nota1ev6\":" + obtenerNota(nota6Eval1) + ","
                    + "\"nota1ev7\":" + obtenerNota(nota7Eval1) + ","
                    + "\"nota2ev\":" + obtenerNota(nota1Eval2) + ","
                    + "\"nota2ev2\":" + obtenerNota(nota2Eval2) + ","
                    + "\"nota2ev3\":" + obtenerNota(nota3Eval2) + ","
                    + "\"nota2ev4\":" + obtenerNota(nota4Eval2) + ","
                    + "\"nota2ev5\":" + obtenerNota(nota5Eval2) + ","
                    + "\"nota2ev6\":" + obtenerNota(nota6Eval2) + ","
                    + "\"nota2ev7\":" + obtenerNota(nota7Eval2) + ","
                    + "\"nota3ev\":" + obtenerNota(nota1Eval3) + ","
                    + "\"nota3ev2\":" + obtenerNota(nota2Eval3) + ","
                    + "\"nota3ev3\":" + obtenerNota(nota3Eval3) + ","
                    + "\"nota3ev4\":" + obtenerNota(nota4Eval3) + ","
                    + "\"nota3ev5\":" + obtenerNota(nota5Eval3) + ","
                    + "\"nota3ev6\":" + obtenerNota(nota6Eval3) + ","
                    + "\"nota3ev7\":" + obtenerNota(nota7Eval3)
                    + "}";

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/notas?idAlumno=" + idAlumno + "&idAsignatura=" + idAsignatura))
                    .header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

        } 
        
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }
    
    
    
    

    private String obtenerIdAsignaturaDelCurso(String nombreAsignatura){
        try{
            String nombreCurso = comboCursoNotas.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/asignaturas"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() != 200) return "";

            String json = respuesta.body();

            String[] relaciones = json.split("\"asignatura\":");

            for(String relacion : relaciones){
                if(relacion.contains("\"nombre\":\"" + nombreAsignatura + "\"")){
                    String[] partes = relacion.split(",");
                    for(String parte : partes){
                        if(parte.contains("\"id\"")){
                            return parte
                                    .replace("{","")
                                    .replace("}","")
                                    .replace("\"id\":","")
                                    .trim();
                        }
                    }
                }
            }

        } catch(Exception exception){
            exception.printStackTrace();
        }

        return "";
    }

    private String obtenerNota(TextField campo){
        if(campo.getText().isEmpty()){
            return "0";
        }
        return campo.getText();
    }

    
    
    
    @FXML
    private void guardarAsistencia(){
        try{
            String nombreAlumno = comboAlumnoAsistencia.getValue();
            LocalDate fecha = dateFechaAsistencia.getValue();
            String idAlumno=obtenerIdAlumno(nombreAlumno);

            
            
            String url="http://localhost:8080/api/asistencias?idAlumno=" + idAlumno + "&fecha=" + fecha + "&asistio=" + asistio;

            
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());
            if(respuesta.statusCode() == 200 || respuesta.statusCode() == 201){
                cargarTablaAsistencias();
            }

        } 
        
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }

    
    
    
    
    private void cargarTablaAsistencias(){
        listaAsistencias.clear();

        try{
            String nombreAlumno = comboAlumnoAsistencia.getValue();
            String idAlumno=obtenerIdAlumno(nombreAlumno);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asistencias/alumno/" + idAlumno))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());
            if(respuesta.statusCode() != 200)return;

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            
            if (json.trim().isEmpty())return;

            
            
            String[] asistencias = json.split("\\},\\{");
            for(String asistenciaJson : asistencias){
                asistenciaJson = asistenciaJson.replace("{","").replace("}","");
                boolean presente = asistenciaJson.contains("\"asistio\":true");
                String fechaTexto=obtenerValor(asistenciaJson,"fecha");
                LocalDate fecha = LocalDate.parse(fechaTexto);

                
                Alumno alumno = new Alumno();
                alumno.setNombre(nombreAlumno);

                Asistencia asistencia = new Asistencia(alumno,fecha,presente);
                listaAsistencias.add(asistencia);
            }
            tablaAsistencias.setItems(listaAsistencias);

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }
    }

    
    
    private String obtenerIdAlumno(String nombreCompleto){
        try{
            String nombreCurso = comboCursoAsistencia.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/alumnos"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() != 200) return "";

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            if (json.trim().isEmpty()) return "";

            String[] alumnos = json.split("\\},\\{");
            for(String alumnoJson : alumnos){
                alumnoJson = alumnoJson.replace("{","").replace("}","");
                String nombre = obtenerValor(alumnoJson,"nombre");
                String apellido = obtenerValor(alumnoJson,"apellido");
                if((nombre + " " + apellido).equals(nombreCompleto)){
                    return obtenerValor(alumnoJson,"id");
                }
            }

        } 
        
        
        catch(Exception exception){
            exception.printStackTrace();
        }
        return "";
    }

    
    
    
    // se crea porque daba error al tener el de asistencias también 
    private String obtenerIdAlumnoNotas(String nombreCompleto){
        try{
            String nombreCurso = comboCursoNotas.getValue();
            String idCurso=obtenerIdCurso(nombreCurso);

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/alumnos"))
                    .GET()
                    .build();

            
            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() != 200) return "";

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            
            if (json.trim().isEmpty()) return "";

            String[] alumnos = json.split("\\},\\{");
            for(String alumnoJson : alumnos){
                alumnoJson = alumnoJson.replace("{","").replace("}","");
                String nombre = obtenerValor(alumnoJson,"nombre");
                String apellido = obtenerValor(alumnoJson,"apellido");
                if((nombre + " " + apellido).equals(nombreCompleto)){
                    return obtenerValor(alumnoJson,"id");
                }
            }

        } 
        
        catch(Exception exception){
            exception.printStackTrace();
        }

        
        return "";
    }
}
