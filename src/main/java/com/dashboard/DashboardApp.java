package com.dashboard;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Timer;
import java.util.TimerTask;

public class DashboardApp extends Application {

    private static final String ESP32_IP = "10.144.178.109";
    private Esp32Client client;
    private Timer timer;

    private final Label tempLabel = new Label("-- °C");
    private final Label humLabel = new Label("-- %");
    private final Label doorStatus = new Label("CONNECTING...");
    private final Label fanStatus = new Label("--");

    @Override
    public void start(Stage primaryStage) {
        client = new Esp32Client(ESP32_IP);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(25));
        grid.setVgap(15);
        grid.setHgap(15);
        grid.setStyle("-fx-background-color: #121214;");

        grid.add(createCard("Temperature Sensor", tempLabel, "#ff4757"), 0, 0);
        grid.add(createCard("Humidity Sensor", humLabel, "#2ed573"), 1, 0);
        grid.add(createCard("Security Access Pin", doorStatus, "#ffa502"), 0, 1);
        grid.add(createCard("Relay Dynamic Fan", fanStatus, "#1e90ff"), 1, 1);

        Scene scene = new Scene(grid, 480, 320);
        primaryStage.setTitle("ESP32 Local Network UI Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();

        // 1-second interval refresh polling loop
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    SensorData data = client.fetchData();
                    Platform.runLater(() -> updateDashboard(data));
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        tempLabel.setText("OFFLINE");
                        humLabel.setText("OFFLINE");
                        doorStatus.setText("DISCONNECTED");
                        doorStatus.setStyle("-fx-text-fill: #ff4757; -fx-font-size: 18px; -fx-font-weight: bold;");
                        fanStatus.setText("UNKNOWN");
                    });
                }
            }
        }, 0, 1000);
    }

    private VBox createCard(String title, Label valLabel, String accentColor) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(15));
        box.setPrefSize(210, 110);
        box.setStyle("-fx-background-color: #1a1a1e; -fx-background-radius: 10px; -fx-border-color: " + accentColor + "; -fx-border-width: 1.5px; -fx-border-radius: 8px;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #8f8f94; -fx-font-size: 13px; -fx-font-weight: bold;");
        valLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");

        box.getChildren().addAll(titleLabel, valLabel);
        return box;
    }

    private void updateDashboard(SensorData data) {
        tempLabel.setText(String.format("%.1f °C", data.temperature()));
        humLabel.setText(String.format("%.0f %%", data.humidity()));

        if (data.isDoorOpen()) {
            doorStatus.setText("WARNING: OPEN");
            doorStatus.setStyle("-fx-text-fill: #ff4757; -fx-font-size: 18px; -fx-font-weight: bold;");
        } else {
            doorStatus.setText("SECURED");
            doorStatus.setStyle("-fx-text-fill: #2ed573; -fx-font-size: 18px; -fx-font-weight: bold;");
        }

        fanStatus.setText(data.isFanOn() ? "ACTIVE (COOLING)" : "IDLE");
        fanStatus.setStyle("-fx-text-fill: " + (data.isFanOn() ? "#1e90ff" : "#8f8f94") + "; -fx-font-size: 18px; -fx-font-weight: bold;");
    }

    @Override
    public void stop() {
        if (timer != null) timer.cancel();
    }
}