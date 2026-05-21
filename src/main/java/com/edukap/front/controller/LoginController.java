package com.edukap.front.controller;

import com.edukap.front.navegacion.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
public class LoginController {

    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField pwdContrasena;
    @FXML private Button btnEntrar;
    @FXML private Label lblError;


    @FXML
    private void onClickEntrar() {
        String usuario = txtUsuario.getText();
        String contrasena = pwdContrasena.getText();

        try {
            // donde se crea el json 
            String json = "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}";

            // donde est la peticion 
            HttpClient cliente = HttpClient.newHttpClient();
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

           
            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            // si falla le manda de nuevo a poner a contraseña 
            System.out.println("Código: " + respuesta.statusCode());
            System.out.println("Respuesta backend: [" + respuesta.body() + "]");
            if (respuesta.statusCode() == 200 && respuesta.body().trim().equals("Login correcto")) {
                SceneManager.verPantallaPrincipal();
            } else {
              
            	
            	lblError.setText("Usuario o contraseña incorrectos");
            }
//Por si se olvida conectar va saltar el aviso
        } catch (Exception error) {
            
            lblError.setText("Error al conectar con el servidor");
        }
    }
}