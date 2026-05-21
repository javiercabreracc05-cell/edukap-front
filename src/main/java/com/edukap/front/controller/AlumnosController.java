package com.edukap.front.controller;

import com.edukap.front.model.AlumnoTabla;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import java.util.ArrayList;
import java.util.Optional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
public class AlumnosController {

    @FXML private Label lblTotalAlumnos;
    @FXML private Label lblMediaGeneral;
    @FXML private Label lblAsistenciaMedia;
    @FXML private Label lblNecesitanApoyo;

    @FXML private Button btnAgregarAlumno;
    @FXML private ComboBox<String> comboCursos;
    @FXML private TextField txtBuscarAlumno;

    @FXML private TableView<AlumnoTabla> tablaAlumnos;
    @FXML private TableColumn<AlumnoTabla, String> colAlumno;
    @FXML private TableColumn<AlumnoTabla, String> colCurso;
    @FXML private TableColumn<AlumnoTabla, String> colAsignaturas;
    @FXML private TableColumn<AlumnoTabla, Double> colMedia;
    @FXML private TableColumn<AlumnoTabla, String> colAsistencia;
    @FXML private TableColumn<AlumnoTabla, Void> colAccion;

    private ObservableList<AlumnoTabla> listaAlumnos;

    //los cursos los pongo aqui para que los usen los dos combos  esto es combo box 
    private ArrayList<String> listaCursos = new ArrayList<>();


    @FXML
    public void initialize(){
    	cargarCursos();
    	prepararTabla();
    	alumnosBackend();

    	
    	
        btnAgregarAlumno.setOnAction(new EventHandler<ActionEvent>(){
            @Override
            public void handle(ActionEvent actionEvent){
                abrirNuevoAlumno();
            }
        });
    }

//Si nos fijamos usar kpis en panel y estrucura en toodo las otras paginas
    //aqui se cargn  los cursos que luego se usan  en el filtro y en la tabla 
    private void cargarCursos() {
        listaCursos.clear();
        comboCursos.getItems().clear();
        comboCursos.getItems().add("Todos los cursos");

        
        try {
            HttpClient cliente= HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .GET()
                    .build();

            
            
            HttpResponse<String> respuesta= cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200){
                String json = respuesta.body();
                json = json.replace("[","").replace("]","");

                if(json.trim().isEmpty())return;

                String[]cursos = json.split("\\},\\{");
                for(String cursoJson : cursos) {
                    cursoJson = cursoJson.replace("{","").replace("}","");
                    String nombreCurso = obtenerValor(cursoJson,"nombre");
                    listaCursos.add(nombreCurso);
                    comboCursos.getItems().add(nombreCurso);
                }
            }

        }
        catch (Exception exception) {
            exception.printStackTrace();
        }

        comboCursos.getSelectionModel().selectFirst();
    }


    
    
    private void prepararTabla(){

        colAlumno.setCellValueFactory(new PropertyValueFactory<>("alumno"));
        colCurso.setCellValueFactory(new PropertyValueFactory<>("curso"));
        colAsignaturas.setCellValueFactory(new PropertyValueFactory<>("asignaturas"));
        colMedia.setCellValueFactory(new PropertyValueFactory<>("media"));
        colAsistencia.setCellValueFactory(new PropertyValueFactory<>("asistencia"));

        //al no poder poner una alerta se busca una alternativa para que el usuario vea la nota de sus alumnos , basandose en color 
        
        colMedia.setCellFactory(columna -> new TableCell<AlumnoTabla, Double>(){
            public void updateItem(Double media, boolean empty){
                super.updateItem(media,empty);

                getStyleClass().removeAll("mediaAlta","mediaMedia","mediaBaja");

                if(empty || media == null){
                    setText(null);
                } else {
                    setText(String.format("%.1f",media));

                    if(media >= 8){
                        getStyleClass().add("mediaAlta");
                    
                    } else if(media >= 5){
                        getStyleClass().add("mediaMedia");
                    
                    } else {
                        getStyleClass().add("mediaBaja");
                    }
                }
            }
        });

        //solo el boton eliminar
        colAccion.setCellFactory(columna -> new TableCell<AlumnoTabla, Void>(){

            private final Button btnEliminar= new Button("Eliminar");

            {
                btnEliminar.getStyleClass().add("btnEliminar");

                btnEliminar.setOnAction(new EventHandler<ActionEvent>(){
                    @Override
                    public void handle(ActionEvent actionEvent){
                        AlumnoTabla alumno = getTableView().getItems().get(getIndex());
                        eliminarAlumno(alumno);
                    }
                });
            }

            public void updateItem(Void item, boolean empty){
                super.updateItem(item,empty);
                if(empty){
                    setGraphic(null);
                } else {
                    setGraphic(btnEliminar);
                }
            }
        });
    }

    

    private void alumnosBackend() {
        listaAlumnos= FXCollections.observableArrayList();

        try{
        	
            HttpClient cliente= HttpClient.newHttpClient();
            HttpRequest peticion= HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/alumnos"))
                    .GET()
                    .build();

            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if(respuesta.statusCode() == 200) {
                String json = respuesta.body();
                System.out.println(json);
                json = json.replace("[","").replace("]","");

                if(json.trim().isEmpty()) {
                    tablaAlumnos.setItems(listaAlumnos);
                    actualizarResumen();
                    return;
                }

                String[] alumnos = json.split("\\},\\{");

                for (String alumnoJson : alumnos) {
                    alumnoJson = alumnoJson.replace("{","").replace("}","");
                    String nombre = obtenerValor(alumnoJson,"nombre");
                    String apellido = obtenerValor(alumnoJson,"apellido");
                    String nombreCompleto=nombre + " " + apellido;

                    
                    
                    String curso="Sin curso";
                    if (alumnoJson.contains("\"curso\"")) {
                        String cursoJson = alumnoJson.substring(alumnoJson.indexOf("\"curso\""));
                        curso = obtenerValor(cursoJson,"nombre");
                    }

                    
                    
                    String asignaturas = obtenerAsignaturasPorCurso(curso);
                    String idAlumno = obtenerValor(alumnoJson,"id");

                    double mediaAlumno=obtenerMediaAlumno(idAlumno);
                    String asistenciaAlumno = obtenerAsistenciaAlumno(idAlumno);

                    AlumnoTabla alumnoTabla = new AlumnoTabla(
                            nombreCompleto,
                            curso,
                            asignaturas,
                            mediaAlumno,
                            asistenciaAlumno
                    );
                    listaAlumnos.add(alumnoTabla);
                }

                
                
                tablaAlumnos.setItems(listaAlumnos);
                actualizarResumen();
            }

            
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }


    private String obtenerAsistenciaAlumno(String idAlumno) {
        try {
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asistencias/alumno/" + idAlumno))
                    .GET()
                    .build();

            
            
            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() != 200) return "0%";

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            if (json.trim().isEmpty()) return "0%";

            String[] asistencias = json.split("\\},\\{");
            int total=0;
            int presentes=0;

            // esto recordad mirar con el backed es muy parecid o
            for (String asistenciaJson : asistencias) {
                asistenciaJson = asistenciaJson.replace("{","").replace("}","");
                if (asistenciaJson.contains("\"asistio\":true")) {
                    presentes++;
                }
                total++;
            }

            if (total == 0) return "0%";

            double porcentaje = ((double) presentes / total) * 100;
            return String.format("%.0f%%",porcentaje);

        } catch (Exception exception) {
            exception.printStackTrace();
            return "0%";
        }
    }

    
    
    
    
    private double obtenerMediaAlumno(String idAlumno) {
        try {
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/notas/resumen?idAlumno=" + idAlumno))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() != 200) return 0.0;

            String json = respuesta.body();
            json = json.replace("[","").replace("]","");

            if (json.trim().isEmpty()) return 0.0;

            String[] resumenes = json.split("\\},\\{");
            double suma=0.0;
            int contador = 0;

            for (String resumenJson : resumenes) {
                resumenJson = resumenJson.replace("{","").replace("}","");
                String mediaTexto = obtenerValor(resumenJson,"mediaFinal");
                if (mediaTexto.isEmpty() || mediaTexto.equals("null")) continue;
                double media = Double.parseDouble(mediaTexto);
                suma = suma + media;
                contador = contador + 1;
            }

            if (contador == 0) return 0.0;

            return suma / contador;

        } catch (Exception exception) {
            exception.printStackTrace();
            return 0.0;
        }
    }


    
    
    
    private String obtenerAsignaturasPorCurso(String nombreCurso) {
        try {
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticionCursos = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos"))
                    .GET()
                    .build();

            HttpResponse<String> respuestaCursos = cliente.send(peticionCursos,HttpResponse.BodyHandlers.ofString());

            if (respuestaCursos.statusCode() != 200) return "Sin asignaturas";

            String jsonCursos = respuestaCursos.body();
            jsonCursos = jsonCursos.replace("[","").replace("]","");

            String[] cursos = jsonCursos.split("\\},\\{");
            String idCurso="";

            // necesito el id del curso para luego pedir sus asignaturas
            for (String cursoJson : cursos) {
                cursoJson = cursoJson.replace("{","").replace("}","");
                String nombre = obtenerValor(cursoJson,"nombre");
                if (nombre.equals(nombreCurso)) {
                    idCurso = obtenerValor(cursoJson,"id");
                }
            }

            if (idCurso.isEmpty()) return "Sin asignaturas";

            HttpRequest peticionAsignaturas = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/cursos/" + idCurso + "/asignaturas"))
                    .GET()
                    .build();

            HttpResponse<String> respuestaAsignaturas = cliente.send(peticionAsignaturas,HttpResponse.BodyHandlers.ofString());

            if (respuestaAsignaturas.statusCode() != 200) return "Sin asignaturas";

            String jsonAsignaturas = respuestaAsignaturas.body();
            jsonAsignaturas = jsonAsignaturas.replace("[","").replace("]","");

            if (jsonAsignaturas.trim().isEmpty()) return "Sin asignaturas";

            String[] relaciones = jsonAsignaturas.split("\\},\\{");
            String textoAsignaturas="";

            for (String relacionJson : relaciones) {
                relacionJson = relacionJson.replace("{","").replace("}","");
                if (relacionJson.contains("\"asignatura\"")) {
                    String asignaturaJson = relacionJson.substring(relacionJson.indexOf("\"asignatura\""));
                    String nombreAsignatura = obtenerValor(asignaturaJson,"nombre");
                    if (textoAsignaturas.isEmpty()) {
                        textoAsignaturas = nombreAsignatura;
                    } else {
                        textoAsignaturas = textoAsignaturas + ", " + nombreAsignatura;
                    }
                }
            }

            if (textoAsignaturas.isEmpty()) return "Sin asignaturas";

            return textoAsignaturas;

        } catch (Exception exception) {
            exception.printStackTrace();
            return "Sin asignaturas";
        }
    }

    private String obtenerValor(String texto, String campo) {
        String[] partes = texto.split(",");

        for (String parte : partes) {
            if (parte.contains("\"" + campo + "\"")) {
                String[] valor = parte.split(":");
                return valor[1].replace("\"","").trim();
            }
        }

        return "";
    }


    @FXML
    private void buscarAlumno(){

        String busqueda = txtBuscarAlumno.getText().toLowerCase();
        String cursoSeleccionado = comboCursos.getValue();

        ArrayList<AlumnoTabla> listaFiltrada = new ArrayList<>();

        for(AlumnoTabla alumno : listaAlumnos){

            boolean coincideNombre = alumno.getAlumno().toLowerCase().contains(busqueda);

            boolean coincideCurso=false;
            if(cursoSeleccionado == null){
                coincideCurso = true;
                
            } else if(cursoSeleccionado.equals("Todos los cursos")){
                coincideCurso = true;
                
            } else if(alumno.getCurso().equals(cursoSeleccionado)){
                coincideCurso = true;
            }

            if(coincideNombre){
                if(coincideCurso){
                    listaFiltrada.add(alumno);
                }
            }
        }

        tablaAlumnos.setItems(FXCollections.observableArrayList(listaFiltrada));
    }


    //ventana para agregar nuevo alumno
    private void abrirNuevoAlumno(){

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo Alumno");

        Label lblNombre = new Label("Nombre");
        lblNombre.getStyleClass().add("subtitulo");
        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre");

        Label lblApellido = new Label("Apellido");
        lblApellido.getStyleClass().add("subtitulo");
        TextField txtApellido = new TextField();
        txtApellido.setPromptText("Apellido");

        Label lblCurso = new Label("Curso");
        lblCurso.getStyleClass().add("subtitulo");
        ComboBox<String> cmbCurso = new ComboBox<>();
        cmbCurso.setPromptText("Selecciona un curso");
        for(String curso : listaCursos){
            cmbCurso.getItems().add(curso);
        }

        
        
        VBox contenido = new VBox(25);
        contenido.getChildren().add(lblNombre);
        contenido.getChildren().add(txtNombre);
        contenido.getChildren().add(lblApellido);
        contenido.getChildren().add(txtApellido);
        contenido.getChildren().add(lblCurso);
        contenido.getChildren().add(cmbCurso);

        dialogo.getDialogPane().setContent(contenido);

        ButtonType btnGuardar = new ButtonType("Guardar");
        ButtonType btnCancelar = new ButtonType("Cancelar");
        dialogo.getDialogPane().getButtonTypes().addAll(btnGuardar,btnCancelar);

        Optional<ButtonType> resultado = dialogo.showAndWait();
        if(resultado.isPresent() && resultado.get() == btnGuardar){
            guardarAlumnoBackend(
                    txtNombre.getText(),
                    txtApellido.getText(),
                    cmbCurso.getValue()
            );
        }
    }

    private void guardarAlumnoBackend(String nombre, String apellido, String curso) {
        try {
            String json="{\"nombre\":\"" + nombre + "\",\"apellido\":\"" + apellido + "\",\"curso\":{\"nombre\":\"" + curso + "\"}}";

            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/alumnos"))
                    .header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion,HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 200 || respuesta.statusCode() == 201) {
                alumnosBackend();
            }

        } catch (Exception exception) {
            exception.printStackTrace();
        }
        
    }

    private void eliminarAlumno(AlumnoTabla alumno){
        listaAlumnos.remove(alumno);
        tablaAlumnos.setItems(listaAlumnos);
        actualizarResumen();
    }

    
    
    
    
    

    private void actualizarResumen(){

        lblTotalAlumnos.setText(String.valueOf(listaAlumnos.size()));

        double sumaMedias=0.0;
        int necesitanApoyo = 0;

        for(AlumnoTabla alumno : listaAlumnos){
        	
            sumaMedias= sumaMedias + alumno.getMedia();
            if(alumno.getMedia() < 5){
            	
                necesitanApoyo = necesitanApoyo + 1;
            }
        }

        double mediaGeneral = 0.0;
        if(listaAlumnos.size() > 0){
            mediaGeneral = sumaMedias / listaAlumnos.size();
        }

        lblMediaGeneral.setText(String.format("%.1f",mediaGeneral));
        lblAsistenciaMedia.setText(obtenerAsistenciaPromedioCentro());
        lblNecesitanApoyo.setText(String.valueOf(necesitanApoyo));
    }

    
    
    // llama al backend para sacar el porcentaje 
    private String obtenerAsistenciaPromedioCentro() {

        try {

            HttpClient cliente = HttpClient.newHttpClient();

            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/asistencias/promedio"))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(
                    peticion,
                    HttpResponse.BodyHandlers.ofString()
            );

            if(respuesta.statusCode() != 200){
                return "0%";
            }

            double promedio = Double.parseDouble(respuesta.body());

            return String.format("%.0f%%",promedio);

        } catch (Exception exception){

            exception.printStackTrace();
            return "0";
        }
    }



}
