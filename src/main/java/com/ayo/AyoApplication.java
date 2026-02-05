package com.ayo;

import com.ayo.controller.GameController;
import com.ayo.controller.GameController.GameMode;
import com.ayo.controller.GameController.GameResult;
import com.ayo.view.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class AyoApplication extends Application {
    private Stage primaryStage;
    private Scene scene;
    private StackPane root;
    private GameController controller;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        root = new StackPane();
        scene = new Scene(root, 700, 600);

        String css = getClass().getResource("/styles.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle("Ayo");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(500);
        primaryStage.setMinHeight(400);

        primaryStage.setFullScreenExitKeyCombination(KeyCombination.keyCombination("Escape"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F11) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
            }
        });

        showMainMenu();
        primaryStage.show();
    }

    private void showMainMenu() {
        if (controller != null) {
            controller.shutdown();
            controller = null;
        }

        MainMenuView menuView = new MainMenuView();
        menuView.setOnMenuSelect(this::handleMenuSelection);

        root.getChildren().clear();
        root.getChildren().add(menuView);
    }

    private void handleMenuSelection(String selection) {
        switch (selection) {
            case "one-player" -> startGame(GameMode.VS_AI);
            case "two-player" -> startGame(GameMode.TWO_PLAYER);
            case "history" -> showHistory();
            case "options" -> showOptions();
            case "how-to-play" -> showHowToPlay();
        }
    }

    private void startGame(GameMode mode) {
        BoardView boardView = new BoardView();
        controller = new GameController(boardView, mode);

        controller.setOnGameOver(result -> showGameOver(result, boardView));

        root.getChildren().clear();
        root.getChildren().add(boardView);
    }

    private void showGameOver(GameResult result, BoardView boardView) {
        GameOverView gameOverView = new GameOverView(result);

        gameOverView.setOnPlayAgain(() -> {
            root.getChildren().remove(gameOverView);
            controller.newGame();
        });

        gameOverView.setOnMainMenu(() -> {
            showMainMenu();
        });

        root.getChildren().add(gameOverView);
    }

    private void showHistory() {
        HistoryView historyView = new HistoryView();
        historyView.setOnBack(this::showMainMenu);

        root.getChildren().clear();
        root.getChildren().add(historyView);
    }

    private void showOptions() {
        OptionsView optionsView = new OptionsView();
        optionsView.setOnBack(this::showMainMenu);

        root.getChildren().clear();
        root.getChildren().add(optionsView);
    }

    private void showHowToPlay() {
        HowToPlayView howToPlayView = new HowToPlayView();
        howToPlayView.setOnBack(this::showMainMenu);

        root.getChildren().clear();
        root.getChildren().add(howToPlayView);
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
