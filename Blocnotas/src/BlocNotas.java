import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class BlocNotas extends Application {

    private TextArea textArea = new TextArea();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Mini Bloc de Notas");

        // Crear menú
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("Archivo");

        MenuItem nuevoItem = new MenuItem("Nuevo");
        MenuItem abrirItem = new MenuItem("Abrir");
        MenuItem guardarItem = new MenuItem("Guardar");
        MenuItem guardarComoItem = new MenuItem("Guardar como");

        fileMenu.getItems().addAll(nuevoItem, abrirItem, guardarItem, guardarComoItem);
        menuBar.getMenus().add(fileMenu);

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(textArea);

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Variables para manejar archivo actual
        final File[] archivoActual = {null};

        // Acciones de menú
        nuevoItem.setOnAction(e -> {
            textArea.clear();
            archivoActual[0] = null;
            primaryStage.setTitle("Mini Bloc de Notas");
        });

        abrirItem.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo de texto", "*.txt"));
            File file = fileChooser.showOpenDialog(primaryStage);
            if (file != null) {
                try {
                    String contenido = Files.readString(file.toPath());
                    textArea.setText(contenido);
                    archivoActual[0] = file;
                    primaryStage.setTitle("Mini Bloc de Notas - " + file.getName());
                } catch (IOException ex) {
                    showAlert("Error al abrir el archivo.");
                }
            }
        });

        guardarItem.setOnAction(e -> {
            if (archivoActual[0] != null) {
                try {
                    Files.writeString(archivoActual[0].toPath(), textArea.getText());
                } catch (IOException ex) {
                    showAlert("Error al guardar el archivo.");
                }
            } else {
                guardarComo(primaryStage, archivoActual);
            }
        });

        guardarComoItem.setOnAction(e -> guardarComo(primaryStage, archivoActual));
    }

    private void guardarComo(Stage stage, File[] archivoActual) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo de texto", "*.txt"));
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                Files.writeString(file.toPath(), textArea.getText());
                archivoActual[0] = file;
                stage.setTitle("Mini Bloc de Notas - " + file.getName());
            } catch (IOException ex) {
                showAlert("Error al guardar el archivo.");
            }
        }
    }

    private void showAlert(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
