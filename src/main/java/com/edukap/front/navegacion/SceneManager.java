package com.edukap.front.navegacion;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SceneManager {

    private static Stage vistaPrincipal;

    // Lo que va llamar al contenedor principal
    public static void inicio(Stage escenario){
        vistaPrincipal = escenario;
        System.out.println("EDUKAP iniciado correctamente");
    }

    
    
    public static void verLogin(){
        cambiarEscena("/fxml/login.fxml",420,320);
    }

    public static void verPantallaPrincipal(){
        cambiarEscena("/fxml/mainLayout.fxml",1200,800);
    }

    
    private static void cambiarEscena(String ruta,int ancho,int alto){
      
    	
    	
    	try {
            Parent vista = FXMLLoader.load(SceneManager.class.getResource(ruta));
            Scene escena = new Scene(vista, ancho, alto);

            
            
            
            escena.getStylesheets().add(
                SceneManager.class.getResource("/css/style.css").toExternalForm()
            );
            vistaPrincipal.setScene(escena);
            vistaPrincipal.show();

        } catch (IOException error){
            error.printStackTrace();
        }
    }
}