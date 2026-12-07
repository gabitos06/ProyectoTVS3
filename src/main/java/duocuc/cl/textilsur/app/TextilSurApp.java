package duocuc.cl.textilsur.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class TextilSurApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/duocuc/cl/textilsur/view/main-view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        // Descomentar al final cuando agregues estilos.css:
        // scene.getStylesheets().add(getClass().getResource("/duocuc/cl/textilsur/css/estilos.css").toExternalForm());

        stage.setTitle("TextilSur — Sistema de Gestión Textil");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
