package com.edukap.front.navegacion;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
public class PantallasManager {
    private static StackPane contenedorPrincipal;
    
    //Va llamar al contenedor que hemos creado 
    public static void setContenedorPrincipal(StackPane contenedorPrin) {
        contenedorPrincipal = contenedorPrin;
    }
    
    
    //Carga el fxml (fijate bien si esta bien escrito porque da error cuando te de el erro) 
    public static void cargarPantalla(String fxml) {
        try {
            
        	
            Parent pantalla = FXMLLoader.load(
                PantallasManager.class.getResource("/fxml/" + fxml));
            
            
            contenedorPrincipal.getChildren().clear();
            contenedorPrincipal.getChildren().add(pantalla);
        }
        catch (IOException error){
            error.printStackTrace();
        }
    }
}