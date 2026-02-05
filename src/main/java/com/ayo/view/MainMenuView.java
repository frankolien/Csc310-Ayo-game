package com.ayo.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;

import java.util.Random;
import java.util.function.Consumer;

public class MainMenuView extends StackPane {
    private static final double BASE_WIDTH = 700;
    private static final double BASE_HEIGHT = 800;

    private Consumer<String> onMenuSelect;
    private final Scale scaleTransform;

    public MainMenuView() {
        getStyleClass().add("menu-view");

        VBox content = new VBox(15);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // Title with decorative seeds
        StackPane titleArea = createTitleArea();

        // Menu buttons
        VBox menuButtons = new VBox(12);
        menuButtons.setAlignment(Pos.CENTER);
        menuButtons.setPadding(new Insets(20, 50, 20, 50));

        Button onePlayerBtn = createMenuButton("ONE PLAYER");
        Button twoPlayerBtn = createMenuButton("TWO PLAYER");
        Button historyBtn = createMenuButton("HISTORY");
        Button optionsBtn = createMenuButton("OPTIONS");
        Button howToPlayBtn = createMenuButton("HOW TO PLAY");

        onePlayerBtn.setOnAction(e -> fireMenuSelect("one-player"));
        twoPlayerBtn.setOnAction(e -> fireMenuSelect("two-player"));
        historyBtn.setOnAction(e -> fireMenuSelect("history"));
        optionsBtn.setOnAction(e -> fireMenuSelect("options"));
        howToPlayBtn.setOnAction(e -> fireMenuSelect("how-to-play"));

        menuButtons.getChildren().addAll(onePlayerBtn, twoPlayerBtn, historyBtn, optionsBtn, howToPlayBtn);

        content.getChildren().addAll(titleArea, menuButtons);

        // Add decorative seeds around the menu
        Pane seedsLayer = createDecorativeSeeds();

        // Wrap in scalable group
        Group scalableGroup = new Group(content, seedsLayer);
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

    private StackPane createTitleArea() {
        StackPane titleArea = new StackPane();
        titleArea.setPadding(new Insets(20, 0, 30, 0));

        // Title text
        Label titleLabel = new Label("Ayo");
        titleLabel.getStyleClass().add("game-title");

        // Decorative seeds around title
        HBox titleWithSeeds = new HBox(15);
        titleWithSeeds.setAlignment(Pos.CENTER);

        VBox leftSeeds = createSeedCluster(4);
        VBox rightSeeds = createSeedCluster(4);

        titleWithSeeds.getChildren().addAll(leftSeeds, titleLabel, rightSeeds);
        titleArea.getChildren().add(titleWithSeeds);

        return titleArea;
    }

    private VBox createSeedCluster(int count) {
        VBox cluster = new VBox(5);
        cluster.setAlignment(Pos.CENTER);

        HBox row1 = new HBox(5);
        row1.setAlignment(Pos.CENTER);
        HBox row2 = new HBox(5);
        row2.setAlignment(Pos.CENTER);

        for (int i = 0; i < count; i++) {
            Circle seed = createSeed(12);
            if (i < count / 2) {
                row1.getChildren().add(seed);
            } else {
                row2.getChildren().add(seed);
            }
        }

        cluster.getChildren().addAll(row1, row2);
        return cluster;
    }

    private Circle createSeed(double radius) {
        Circle seed = new Circle(radius);
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#7cb69d")),
            new Stop(0.5, Color.web("#5a9a7f")),
            new Stop(1, Color.web("#3d7a5f"))
        );
        seed.setFill(gradient);
        seed.getStyleClass().add("seed");
        return seed;
    }

    private Pane createDecorativeSeeds() {
        Pane seedsPane = new Pane();
        seedsPane.setPickOnBounds(false);
        seedsPane.setPrefSize(BASE_WIDTH, BASE_HEIGHT);

        Random rand = new Random(42); // Fixed seed for consistent placement

        // Place seeds around the edges
        double[][] positions = {
            {50, 300}, {30, 400}, {60, 500}, {40, 600}, {55, 700},
            {650, 300}, {670, 400}, {640, 500}, {660, 600}, {645, 700},
            {100, 750}, {200, 760}, {500, 750}, {600, 760},
        };

        for (double[] pos : positions) {
            Circle seed = createSeed(10 + rand.nextDouble() * 5);
            seed.setLayoutX(pos[0]);
            seed.setLayoutY(pos[1]);
            seed.setRotate(rand.nextDouble() * 360);
            seedsPane.getChildren().add(seed);
        }

        return seedsPane;
    }

    private Button createMenuButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("menu-button");
        btn.setPrefWidth(400);
        btn.setPrefHeight(70);
        return btn;
    }

    private void fireMenuSelect(String selection) {
        if (onMenuSelect != null) {
            onMenuSelect.accept(selection);
        }
    }

    public void setOnMenuSelect(Consumer<String> handler) {
        this.onMenuSelect = handler;
    }
}
