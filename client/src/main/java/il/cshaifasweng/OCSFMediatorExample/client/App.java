package il.cshaifasweng.OCSFMediatorExample.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App. Shows the Tic-Tac-Toe screen. The connection itself is opened
 * from the screen (the Connect button), as required ("GUI to start the connection").
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("primary"), 360, 500);
        stage.setTitle("Tic-Tac-Toe");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    @Override
    public void stop() throws Exception {
        try {
            SimpleClient c = SimpleClient.getClient();
            if (c != null && c.isConnected()) {
                c.sendToServer("remove client");
                c.closeConnection();
            }
        } catch (Exception ignored) {
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch();
    }
}