package vista;

import java.io.File;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        URL fxml = MainApp.class.getResource("juego.fxml");
        if (fxml == null) {
            fxml = new File("src/vista/juego.fxml").toURI().toURL();
        }
        Parent raiz = new FXMLLoader(fxml).load();
        stage.setTitle("Bloques de Memoria");
        stage.setScene(new Scene(raiz));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}