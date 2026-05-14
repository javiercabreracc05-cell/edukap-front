package com.edukap.front.controller;

import com.edukap.front.navegacion.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class LoginController {

    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField pwdContrasena;
    @FXML private Button btnEntrar;

    @FXML
    private void onClickEntrar() {
    	
    	//borrar el syso 
        System.out.println("Prueba de login:" + txtUsuario.getText());
        SceneManager.verPantallaPrincipal();
    }
}