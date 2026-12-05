package cl.audionorte;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        //label temporal 
        Label mensaje = new Label("AudioNorte EFT - Entorno JavaFX inicializado");
        Scene scene = new Scene(new StackPane(mensaje), 500, 300);

        stage.setTitle("AudioNorte – Gestión de Producción Sonora");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}