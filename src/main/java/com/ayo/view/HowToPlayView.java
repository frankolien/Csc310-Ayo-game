package com.ayo.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.transform.Scale;

public class HowToPlayView extends StackPane {
    private static final double BASE_WIDTH = 700;
    private static final double BASE_HEIGHT = 800;

    private final Scale scaleTransform;
    private Runnable onBack;

    public HowToPlayView() {
        getStyleClass().add("menu-view");

        VBox content = new VBox(20);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(40));
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // Title
        Label title = new Label("HOW TO PLAY");
        title.getStyleClass().add("screen-title");

        // Instructions container
        VBox instructionsBox = new VBox(15);
        instructionsBox.setAlignment(Pos.TOP_LEFT);
        instructionsBox.setPadding(new Insets(25));
        instructionsBox.getStyleClass().add("instructions-container");
        instructionsBox.setMaxWidth(600);

        // Game overview
        Label overviewTitle = createSectionTitle("ABOUT AYO");
        Label overviewText = createParagraph(
            "Ayo (also known as Oware or Mancala) is a traditional African " +
            "strategy board game. The goal is to capture more seeds than your opponent."
        );

        // Setup
        Label setupTitle = createSectionTitle("SETUP");
        Label setupText = createParagraph(
            "The board has 12 pits (6 per player) and 48 seeds total. " +
            "Each pit starts with 4 seeds. Your pits are numbered 7-12 (bottom row)."
        );

        // How to play
        Label howToTitle = createSectionTitle("GAMEPLAY");
        Label howToText = createParagraph(
            "1. On your turn, click one of your pits that contains seeds.\n\n" +
            "2. All seeds from that pit are distributed counter-clockwise, " +
            "one seed per pit.\n\n" +
            "3. If your last seed lands in an opponent's pit and makes it " +
            "contain 2 or 3 seeds, you capture those seeds.\n\n" +
            "4. Continue capturing from consecutive pits moving backwards " +
            "if they also contain 2 or 3 seeds."
        );

        // Winning
        Label winTitle = createSectionTitle("WINNING");
        Label winText = createParagraph(
            "The game ends when one player cannot move (no seeds on their side). " +
            "The player with the most captured seeds wins!"
        );

        // Tips
        Label tipsTitle = createSectionTitle("TIPS");
        Label tipsText = createParagraph(
            "- Try to keep seeds on your side to maintain options.\n" +
            "- Look for opportunities to capture multiple pits.\n" +
            "- Watch out for leaving your opponent with no moves!"
        );

        instructionsBox.getChildren().addAll(
            overviewTitle, overviewText,
            setupTitle, setupText,
            howToTitle, howToText,
            winTitle, winText,
            tipsTitle, tipsText
        );

        ScrollPane scrollPane = new ScrollPane(instructionsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("instructions-scroll");
        scrollPane.setPrefHeight(550);
        scrollPane.setMaxWidth(620);

        // Back button
        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("menu-button");
        backBtn.setPrefWidth(200);
        backBtn.setPrefHeight(50);
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        content.getChildren().addAll(title, scrollPane, backBtn);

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

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("instruction-section-title");
        return label;
    }

    private Label createParagraph(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("instruction-text");
        label.setWrapText(true);
        return label;
    }

    public void setOnBack(Runnable handler) {
        this.onBack = handler;
    }
}
