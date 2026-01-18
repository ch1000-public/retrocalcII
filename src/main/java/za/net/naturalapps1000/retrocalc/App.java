package za.net.naturalapps1000.retrocalc;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        // load custom font if present
        try (InputStream is = App.class.getResourceAsStream("/fonts/montserratmedium.ttf")) {
            if (is != null) {
                Font.loadFont(is, 12);
            } else {
                System.out.println("Font '/fonts/montserratmedium.ttf' not found; place a TTF/OTF in src/main/resources/fonts/");
            }
        }

        Parent root = FXMLLoader.load(getClass().getResource("primary.fxml")); // or create your layout in Java
        scene = new Scene(root);
        // apply app stylesheet (sets Montserrat as button font)
        scene.getStylesheets().add(App.class.getResource("/za/net/naturalapps1000/retrocalc/app.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Retro Time Calculator II");

        stage.show();

        // Ensure sizing runs after the window is shown so decorations/insets are accounted for
        Platform.runLater(() -> {
            stage.sizeToScene();
            stage.setResizable(false);
        });
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}