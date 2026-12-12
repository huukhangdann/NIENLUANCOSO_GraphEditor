
package com.example.nienluancoso_grapheditor;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("PJ_structure.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        String layoutCss = getClass().getResource("css/app-layout2.css").toExternalForm();
        String graphCSS = getClass().getResource("css/graph.css").toExternalForm();
        scene.getStylesheets().addAll(layoutCss, graphCSS);

        stage.setTitle("Graph Editor");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("img/app-icon.png")));
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
