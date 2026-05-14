package com.edukap.front;

import com.edukap.front.navegacion.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        
        SceneManager.inicio(stage);

        
        SceneManager.verLogin();
    }

    
    public static void main(String[] args) {
        launch();
    
    }
}