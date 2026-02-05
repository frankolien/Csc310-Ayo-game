package com.ayo.view;

import com.ayo.model.GameSettings;
import com.ayo.model.GameStats;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.transform.Scale;

public class HistoryView extends StackPane {
    private static final double BASE_WIDTH = 700;
    private static final double BASE_HEIGHT = 800;

    private final Scale scaleTransform;
    private Runnable onBack;

    public HistoryView() {
        getStyleClass().add("menu-view");

        VBox content = new VBox(25);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        GameStats stats = GameStats.getInstance();
        GameSettings settings = GameSettings.getInstance();

        // Title
        Label title = new Label("HISTORY");
        title.getStyleClass().add("screen-title");

        // VS AI Stats
        VBox aiStatsBox = createStatsSection("VS COMPUTER");
        HBox aiStats = new HBox(40);
        aiStats.setAlignment(Pos.CENTER);
        aiStats.getChildren().addAll(
            createStatItem("WINS", String.valueOf(stats.getPlayerWinsVsAi()), "stat-win"),
            createStatItem("LOSSES", String.valueOf(stats.getAiWins()), "stat-loss"),
            createStatItem("DRAWS", String.valueOf(stats.getDrawsVsAi()), "stat-draw")
        );
        Label aiTotal = new Label("Total Games: " + stats.getTotalGamesVsAi());
        aiTotal.getStyleClass().add("stat-total");
        aiStatsBox.getChildren().addAll(aiStats, aiTotal);

        // Local Multiplayer Stats
        VBox localStatsBox = createStatsSection("LOCAL MULTIPLAYER");
        HBox localStats = new HBox(30);
        localStats.setAlignment(Pos.CENTER);
        localStats.getChildren().addAll(
            createStatItem(settings.getPlayer1Name().toUpperCase(), String.valueOf(stats.getPlayer1WinsLocal()), "stat-p1"),
            createStatItem(settings.getPlayer2Name().toUpperCase(), String.valueOf(stats.getPlayer2WinsLocal()), "stat-p2"),
            createStatItem("DRAWS", String.valueOf(stats.getDrawsLocal()), "stat-draw")
        );
        Label localTotal = new Label("Total Games: " + stats.getTotalGamesLocal());
        localTotal.getStyleClass().add("stat-total");
        localStatsBox.getChildren().addAll(localStats, localTotal);

        // Overall
        VBox overallBox = new VBox(10);
        overallBox.setAlignment(Pos.CENTER);
        overallBox.setPadding(new Insets(20));
        overallBox.getStyleClass().add("stats-overall");
        Label overallLabel = new Label("TOTAL GAMES PLAYED");
        overallLabel.getStyleClass().add("stats-section-title");
        Label overallValue = new Label(String.valueOf(stats.getTotalGames()));
        overallValue.getStyleClass().add("stat-value-large");
        overallBox.getChildren().addAll(overallLabel, overallValue);

        // Reset button
        Button resetBtn = new Button("RESET STATS");
        resetBtn.getStyleClass().addAll("menu-button", "reset-button");
        resetBtn.setPrefWidth(200);
        resetBtn.setPrefHeight(40);
        resetBtn.setOnAction(e -> {
            stats.resetStats();
            refreshStats();
        });

        // Back button
        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("menu-button");
        backBtn.setPrefWidth(200);
        backBtn.setPrefHeight(50);
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);
        buttons.getChildren().addAll(resetBtn, backBtn);

        content.getChildren().addAll(title, aiStatsBox, localStatsBox, overallBox, buttons);

        // Wrap in scalable group
        Group scalableGroup = new Group(content);
        scaleTransform = new Scale(1, 1, BASE_WIDTH / 2, BASE_HEIGHT / 2);
        scalableGroup.getTransforms().add(scaleTransform);

        setAlignment(Pos.CENTER);
        getChildren().add(scalableGroup);

        widthProperty().addListener((obs, oldVal, newVal) -> updateScale());
        heightProperty().addListener((obs, oldVal, newVal) -> updateScale());
    }

    private void updateScale() {
        double availableWidth = getWidth();
        double availableHeight = getHeight();

        if (availableWidth <= 0 || availableHeight <= 0) return;

        double scaleX = availableWidth / BASE_WIDTH;
        double scaleY = availableHeight / BASE_HEIGHT;
        double scale = Math.min(scaleX, scaleY);

        scaleTransform.setX(scale);
        scaleTransform.setY(scale);
        scaleTransform.setPivotX(BASE_WIDTH / 2);
        scaleTransform.setPivotY(BASE_HEIGHT / 2);
    }

    private VBox createStatsSection(String titleText) {
        VBox section = new VBox(15);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(20));
        section.getStyleClass().add("stats-section");
        section.setMaxWidth(550);

        Label title = new Label(titleText);
        title.getStyleClass().add("stats-section-title");

        section.getChildren().add(title);
        return section;
    }

    private VBox createStatItem(String label, String value, String styleClass) {
        VBox item = new VBox(5);
        item.setAlignment(Pos.CENTER);
        item.getStyleClass().addAll("stat-item", styleClass);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        Label nameLabel = new Label(label);
        nameLabel.getStyleClass().add("stat-label");

        item.getChildren().addAll(valueLabel, nameLabel);
        return item;
    }

    private void refreshStats() {
        // Recreate the view to refresh stats
        getChildren().clear();
        new HistoryView().getChildren().forEach(child -> getChildren().add(child));
    }

    public void setOnBack(Runnable handler) {
        this.onBack = handler;
    }
}
