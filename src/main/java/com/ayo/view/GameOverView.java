package com.ayo.view;

import com.ayo.controller.GameController.GameResult;
import com.ayo.model.GameSettings;
import com.ayo.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;

import java.util.function.Consumer;

public class GameOverView extends StackPane {
    private Runnable onPlayAgain;
    private Runnable onMainMenu;

    public GameOverView(GameResult result) {
        getStyleClass().add("game-over-overlay");

        GameSettings settings = GameSettings.getInstance();

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(40));
        content.getStyleClass().add("game-over-content");
        content.setMaxWidth(450);
        content.setMaxHeight(400);

        // Winner announcement
        String winnerText;
        String winnerStyle;

        if (result.winner() == null) {
            winnerText = "IT'S A DRAW!";
            winnerStyle = "draw";
        } else {
            String winnerName;
            if (result.mode() == com.ayo.controller.GameController.GameMode.VS_AI) {
                winnerName = result.winner() == Player.HUMAN ? settings.getPlayer1Name() : "Computer";
            } else {
                winnerName = result.winner() == Player.HUMAN ? settings.getPlayer1Name() : settings.getPlayer2Name();
            }
            winnerText = winnerName.toUpperCase() + " WINS!";
            winnerStyle = result.winner() == Player.HUMAN ? "p1-wins" : "p2-wins";
        }

        Label winnerLabel = new Label(winnerText);
        winnerLabel.getStyleClass().addAll("game-over-title", winnerStyle);

        // Score display
        HBox scoreBox = new HBox(30);
        scoreBox.setAlignment(Pos.CENTER);

        String p1Name = settings.getPlayer1Name();
        String p2Name = result.mode() == com.ayo.controller.GameController.GameMode.VS_AI ? "Computer" : settings.getPlayer2Name();

        VBox p1ScoreBox = createScoreBox(p1Name, result.player1Score(), result.winner() == Player.HUMAN);
        VBox p2ScoreBox = createScoreBox(p2Name, result.player2Score(), result.winner() == Player.AI);

        Label vsLabel = new Label("vs");
        vsLabel.getStyleClass().add("vs-label");

        scoreBox.getChildren().addAll(p1ScoreBox, vsLabel, p2ScoreBox);

        // Decorative seeds
        HBox seedRow = new HBox(8);
        seedRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < 5; i++) {
            seedRow.getChildren().add(createSeed());
        }

        // Buttons
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button playAgainBtn = new Button("PLAY AGAIN");
        playAgainBtn.getStyleClass().addAll("menu-button", "play-again-button");
        playAgainBtn.setPrefWidth(180);
        playAgainBtn.setPrefHeight(50);
        playAgainBtn.setOnAction(e -> {
            if (onPlayAgain != null) onPlayAgain.run();
        });

        Button menuBtn = new Button("MAIN MENU");
        menuBtn.getStyleClass().add("menu-button");
        menuBtn.setPrefWidth(180);
        menuBtn.setPrefHeight(50);
        menuBtn.setOnAction(e -> {
            if (onMainMenu != null) onMainMenu.run();
        });

        buttonBox.getChildren().addAll(playAgainBtn, menuBtn);

        content.getChildren().addAll(winnerLabel, scoreBox, seedRow, buttonBox);

        // Semi-transparent background
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");
        setAlignment(Pos.CENTER);
        getChildren().add(content);
    }

    private VBox createScoreBox(String name, int score, boolean isWinner) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("score-box");
        if (isWinner) {
            box.getStyleClass().add("winner-box");
        }

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("player-name-label");

        Label scoreLabel = new Label(String.valueOf(score));
        scoreLabel.getStyleClass().add("final-score-label");

        box.getChildren().addAll(scoreLabel, nameLabel);
        return box;
    }

    private Circle createSeed() {
        Circle seed = new Circle(10);
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.3, 0.3, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#7cb69d")),
            new Stop(0.5, Color.web("#5a9a7f")),
            new Stop(1, Color.web("#3d7a5f"))
        );
        seed.setFill(gradient);
        return seed;
    }

    public void setOnPlayAgain(Runnable handler) {
        this.onPlayAgain = handler;
    }

    public void setOnMainMenu(Runnable handler) {
        this.onMainMenu = handler;
    }
}
