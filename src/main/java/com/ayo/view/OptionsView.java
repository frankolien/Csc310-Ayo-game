package com.ayo.view;

import com.ayo.model.GameSettings;
import com.ayo.model.GameSettings.Difficulty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.transform.Scale;

public class OptionsView extends StackPane {
    private static final double BASE_WIDTH = 700;
    private static final double BASE_HEIGHT = 800;

    private final Scale scaleTransform;
    private Runnable onBack;

    public OptionsView() {
        getStyleClass().add("menu-view");

        GameSettings settings = GameSettings.getInstance();

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // Title
        Label title = new Label("OPTIONS");
        title.getStyleClass().add("screen-title");

        // Options container
        VBox optionsBox = new VBox(25);
        optionsBox.setAlignment(Pos.CENTER);
        optionsBox.setPadding(new Insets(30));
        optionsBox.getStyleClass().add("options-container");
        optionsBox.setMaxWidth(500);

        // Player 1 Name
        VBox player1Box = createOptionGroup("PLAYER 1 NAME");
        TextField player1Field = new TextField(settings.getPlayer1Name());
        player1Field.getStyleClass().add("option-text-field");
        player1Field.setMaxWidth(300);
        player1Field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.trim().isEmpty()) {
                settings.setPlayer1Name(newVal.trim());
            }
        });
        player1Box.getChildren().add(player1Field);

        // Player 2 Name
        VBox player2Box = createOptionGroup("PLAYER 2 NAME");
        TextField player2Field = new TextField(settings.getPlayer2Name());
        player2Field.getStyleClass().add("option-text-field");
        player2Field.setMaxWidth(300);
        player2Field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.trim().isEmpty()) {
                settings.setPlayer2Name(newVal.trim());
            }
        });
        player2Box.getChildren().add(player2Field);

        // AI Difficulty
        VBox difficultyBox = createOptionGroup("AI DIFFICULTY");
        HBox difficultyButtons = new HBox(10);
        difficultyButtons.setAlignment(Pos.CENTER);

        ToggleGroup difficultyGroup = new ToggleGroup();
        ToggleButton easyBtn = createDifficultyButton("EASY", difficultyGroup);
        ToggleButton mediumBtn = createDifficultyButton("MEDIUM", difficultyGroup);
        ToggleButton hardBtn = createDifficultyButton("HARD", difficultyGroup);

        // Set current selection
        switch (settings.getAiDifficulty()) {
            case EASY -> easyBtn.setSelected(true);
            case MEDIUM -> mediumBtn.setSelected(true);
            case HARD -> hardBtn.setSelected(true);
        }

        difficultyGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == easyBtn) settings.setAiDifficulty(Difficulty.EASY);
            else if (newVal == mediumBtn) settings.setAiDifficulty(Difficulty.MEDIUM);
            else if (newVal == hardBtn) settings.setAiDifficulty(Difficulty.HARD);
        });

        difficultyButtons.getChildren().addAll(easyBtn, mediumBtn, hardBtn);
        difficultyBox.getChildren().add(difficultyButtons);

        // Sound Settings
        VBox soundBox = createOptionGroup("SOUND");
        HBox soundControls = new HBox(30);
        soundControls.setAlignment(Pos.CENTER);

        CheckBox soundCheck = new CheckBox("Sound Effects");
        soundCheck.getStyleClass().add("option-checkbox");
        soundCheck.setSelected(settings.isSoundEnabled());
        soundCheck.selectedProperty().addListener((obs, oldVal, newVal) -> settings.setSoundEnabled(newVal));

        CheckBox musicCheck = new CheckBox("Music");
        musicCheck.getStyleClass().add("option-checkbox");
        musicCheck.setSelected(settings.isMusicEnabled());
        musicCheck.selectedProperty().addListener((obs, oldVal, newVal) -> settings.setMusicEnabled(newVal));

        soundControls.getChildren().addAll(soundCheck, musicCheck);
        soundBox.getChildren().add(soundControls);

        optionsBox.getChildren().addAll(player1Box, player2Box, difficultyBox, soundBox);

        // Back button
        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("menu-button");
        backBtn.setPrefWidth(200);
        backBtn.setPrefHeight(50);
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        content.getChildren().addAll(title, optionsBox, backBtn);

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

    private VBox createOptionGroup(String labelText) {
        VBox group = new VBox(8);
        group.setAlignment(Pos.CENTER);

        Label label = new Label(labelText);
        label.getStyleClass().add("option-label");

        group.getChildren().add(label);
        return group;
    }

    private ToggleButton createDifficultyButton(String text, ToggleGroup group) {
        ToggleButton btn = new ToggleButton(text);
        btn.getStyleClass().add("difficulty-button");
        btn.setToggleGroup(group);
        btn.setPrefWidth(120);
        btn.setPrefHeight(40);
        return btn;
    }

    public void setOnBack(Runnable handler) {
        this.onBack = handler;
    }
}
