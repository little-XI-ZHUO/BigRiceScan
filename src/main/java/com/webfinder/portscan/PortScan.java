package com.webfinder.portscan;

import java.net.URL;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class PortScan
extends Application {
    public void start(Stage stage) throws Exception {
        URL location = ((Object)(this)).getClass().getResource("/FXMLDocument.fxml");
        Parent root = (Parent)FXMLLoader.load((URL)location);
        stage.setTitle("webfinder-next 1.0");
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
        stage.setOnCloseRequest((EventHandler)new EventHandler<WindowEvent>(){

            public void handle(WindowEvent event) {
                try {
                    System.out.println("exit");
                }
                finally {
                    System.exit(0);
                }
            }
        });
    }

    public static void main(String[] args) {
        PortScan.launch((String[])args);
    }
}

