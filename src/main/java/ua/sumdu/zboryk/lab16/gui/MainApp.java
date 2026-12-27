package ua.sumdu.zboryk.lab16.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Графічний інтерфейс магазину одягу.
 */
public class MainApp extends Application {
    /**
     * Створює вміст вікна і показує його.
     *
     * @param stage головне вікно, яке передає JavaFX
     */
    @Override
    public void start(Stage stage) {
        Label title = new Label("Магазин одягу");
        VBox root = new VBox(10, title);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle("Магазин одягу");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Запускає графічний інтерфейс.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        launch(args);
    }
}