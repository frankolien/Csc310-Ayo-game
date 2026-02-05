package com.ayo.view;

import com.ayo.model.Board;
import com.ayo.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;

import java.util.List;
import java.util.function.IntConsumer;

public class BoardView extends StackPane {
    // Base dimensions (designed for 700x450 window)
    private static final double BASE_WIDTH = 700;
    private static final double BASE_HEIGHT = 450;
    private static final double PIT_SIZE = 90;
    private static final double SEED_RADIUS = 12;
    private static final double PIT_SPACING = 10;

    private final StackPane[] pitNodes = new StackPane[Board.TOTAL_PITS];
    private final Pane[] seedContainers = new Pane[Board.TOTAL_PITS];
    private final Label turnLabel;
    private final VBox content;
    private final Scale scaleTransform;

    private IntConsumer onPitClick;
    private String humanName = "YOU";
    private String aiName = "COMPUTER";
    private int[] currentPits;

    public BoardView() {
        getStyleClass().add("board-view");

        // Create the main content container
        content = new VBox();
        content.setAlignment(Pos.CENTER);
        content.setSpacing(0);
        content.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMinSize(BASE_WIDTH, BASE_HEIGHT);
        content.setMaxSize(BASE_WIDTH, BASE_HEIGHT);

        // === HEADER BAR ===
        HBox header = createHeader();

        // === TURN INDICATOR ===
        turnLabel = new Label("YOUR TURN - CLICK A PIT TO PLAY");
        turnLabel.getStyleClass().add("turn-label");
        HBox turnBox = new HBox(turnLabel);
        turnBox.setAlignment(Pos.CENTER);
        turnBox.setPadding(new Insets(10));
        turnBox.getStyleClass().add("turn-bar");

        // === GAME BOARD ===
        VBox boardContainer = createBoard();

        // Rebuild header with actual labels
        header.getChildren().clear();
        header.getChildren().addAll(createHeaderContent());

        content.getChildren().addAll(header, turnBox, boardContainer);

        // Wrap content in a Group for scaling
        Group scalableGroup = new Group(content);
        scaleTransform = new Scale(1, 1, BASE_WIDTH / 2, BASE_HEIGHT / 2);
        scalableGroup.getTransforms().add(scaleTransform);

        // Center the scaled content
        setAlignment(Pos.CENTER);
        getChildren().add(scalableGroup);

        // Listen for size changes to update scale
        widthProperty().addListener((obs, oldVal, newVal) -> updateScale());
        heightProperty().addListener((obs, oldVal, newVal) -> updateScale());
    }

    private void updateScale() {
        double availableWidth = getWidth();
        double availableHeight = getHeight();

        if (availableWidth <= 0 || availableHeight <= 0) return;

        // Calculate scale to fit while maintaining aspect ratio
        double scaleX = availableWidth / BASE_WIDTH;
        double scaleY = availableHeight / BASE_HEIGHT;
        double scale = Math.min(scaleX, scaleY);

        scaleTransform.setX(scale);
        scaleTransform.setY(scale);
        scaleTransform.setPivotX(BASE_WIDTH / 2);
        scaleTransform.setPivotY(BASE_HEIGHT / 2);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15, 30, 15, 30));
        header.getStyleClass().add("header-bar");
        return header;
    }

    private HBox createHeaderContent() {
        // Human player info
        VBox humanInfo = new VBox(2);
        humanInfo.setAlignment(Pos.CENTER_LEFT);
        Label humanNameLabel = new Label(humanName);
        humanNameLabel.getStyleClass().add("player-name-human");
        Label aiNameLabel2 = new Label(aiName);
        aiNameLabel2.getStyleClass().add("player-name-ai-small");
        humanInfo.getChildren().addAll(humanNameLabel, aiNameLabel2);

        // Seed count display
        HBox seedCount = new HBox(5);
        seedCount.setAlignment(Pos.CENTER);
        Circle seedIcon = createSeedCircle(15);
        VBox seedScores = new VBox(0);
        Label humanSeedLabel = new Label("x0");
        humanSeedLabel.getStyleClass().add("score-value");
        Label aiSeedLabel = new Label("x0");
        aiSeedLabel.getStyleClass().add("score-value-small");
        seedScores.getChildren().addAll(humanSeedLabel, aiSeedLabel);
        seedCount.getChildren().addAll(seedIcon, seedScores);

        // Captured count display (bowl icon represented by rectangle)
        HBox capturedCount = new HBox(5);
        capturedCount.setAlignment(Pos.CENTER);
        StackPane bowlIcon = createBowlIcon();
        VBox capturedScores = new VBox(0);
        Label humanCapLabel = new Label("x0");
        humanCapLabel.getStyleClass().add("score-value");
        Label aiCapLabel = new Label("x0");
        aiCapLabel.getStyleClass().add("score-value-small");
        capturedScores.getChildren().addAll(humanCapLabel, aiCapLabel);
        capturedCount.getChildren().addAll(bowlIcon, capturedScores);

        HBox contentBox = new HBox(40);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.getChildren().addAll(humanInfo, seedCount, capturedCount);

        return contentBox;
    }

    private VBox createBoard() {
        VBox board = new VBox(5);
        board.setAlignment(Pos.CENTER);
        board.setPadding(new Insets(20, 30, 20, 30));
        board.getStyleClass().add("game-board");

        // AI row labels (6, 5, 4, 3, 2, 1 from left to right)
        HBox aiLabels = new HBox(PIT_SPACING);
        aiLabels.setAlignment(Pos.CENTER);
        for (int i = 6; i >= 1; i--) {
            Label label = new Label(String.valueOf(i));
            label.setPrefWidth(PIT_SIZE);
            label.setAlignment(Pos.CENTER);
            label.getStyleClass().add("pit-label");
            aiLabels.getChildren().add(label);
        }

        // AI row pits (indices 11-6, displayed as 6,5,4,3,2,1)
        HBox aiRow = createPitRow(11, 6, true);
        aiRow.getStyleClass().add("pit-row-ai");

        // Human row pits (indices 0-5, displayed as 7,8,9,10,11,12)
        HBox humanRow = createPitRow(0, 5, true);
        humanRow.getStyleClass().add("pit-row-human");

        // Human row labels (7, 8, 9, 10, 11, 12)
        HBox humanLabels = new HBox(PIT_SPACING);
        humanLabels.setAlignment(Pos.CENTER);
        for (int i = 7; i <= 12; i++) {
            Label label = new Label(String.valueOf(i));
            label.setPrefWidth(PIT_SIZE);
            label.setAlignment(Pos.CENTER);
            label.getStyleClass().add("pit-label");
            humanLabels.getChildren().add(label);
        }

        board.getChildren().addAll(aiLabels, aiRow, humanRow, humanLabels);
        return board;
    }

    private HBox createPitRow(int start, int end, boolean clickable) {
        HBox row = new HBox(PIT_SPACING);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(5));

        int step = start <= end ? 1 : -1;
        for (int i = start; step > 0 ? i <= end : i >= end; i += step) {
            StackPane pit = createPit(i, clickable);
            pitNodes[i] = pit;
            row.getChildren().add(pit);
        }

        return row;
    }

    private StackPane createPit(int index, boolean clickable) {
        // Outer pit (wooden hole)
        Circle outerCircle = new Circle(PIT_SIZE / 2);
        outerCircle.getStyleClass().add("pit-outer");

        // Inner pit (dark interior)
        Circle innerCircle = new Circle(PIT_SIZE / 2 - 8);
        RadialGradient gradient = new RadialGradient(
            0, 0, 0.5, 0.5, 0.8, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#2d1810")),
            new Stop(0.7, Color.web("#1a0f0a")),
            new Stop(1, Color.web("#0d0705"))
        );
        innerCircle.setFill(gradient);

        // Container for seeds
        Pane seedContainer = new Pane();
        seedContainer.setPrefSize(PIT_SIZE - 20, PIT_SIZE - 20);
        seedContainer.setMaxSize(PIT_SIZE - 20, PIT_SIZE - 20);
        seedContainers[index] = seedContainer;

        // Add initial seeds
        updateSeedsInPit(index, Board.INITIAL_SEEDS);

        StackPane pit = new StackPane(outerCircle, innerCircle, seedContainer);
        pit.setAlignment(Pos.CENTER);
        pit.setPrefSize(PIT_SIZE, PIT_SIZE);

        if (clickable) {
            pit.getStyleClass().add("pit-clickable");
            pit.setOnMouseClicked(e -> {
                if (onPitClick != null) {
                    onPitClick.accept(index);
                }
            });
            pit.setOnMouseEntered(e -> outerCircle.getStyleClass().add("pit-hover"));
            pit.setOnMouseExited(e -> outerCircle.getStyleClass().remove("pit-hover"));
        }

        return pit;
    }

    private void updateSeedsInPit(int pitIndex, int seedCount) {
        Pane container = seedContainers[pitIndex];
        if (container == null) return;

        container.getChildren().clear();

        if (seedCount == 0) return;

        double containerSize = PIT_SIZE - 20;
        double centerX = containerSize / 2;
        double centerY = containerSize / 2;

        // Arrange seeds based on count
        double[][] positions = getSeedPositions(seedCount, centerX, centerY);

        for (int i = 0; i < Math.min(seedCount, positions.length); i++) {
            Circle seed = createSeedCircle(SEED_RADIUS);
            seed.setLayoutX(positions[i][0]);
            seed.setLayoutY(positions[i][1]);
            container.getChildren().add(seed);
        }

        // If more seeds than positions, show count
        if (seedCount > 12) {
            Label countLabel = new Label("+" + (seedCount - 12));
            countLabel.getStyleClass().add("seed-overflow");
            countLabel.setLayoutX(centerX - 10);
            countLabel.setLayoutY(centerY - 8);
            container.getChildren().add(countLabel);
        }
    }

    private double[][] getSeedPositions(int count, double cx, double cy) {
        double spacing = SEED_RADIUS * 2.2;

        return switch (count) {
            case 1 -> new double[][]{{cx, cy}};
            case 2 -> new double[][]{{cx - spacing/2, cy}, {cx + spacing/2, cy}};
            case 3 -> new double[][]{
                {cx, cy - spacing/2},
                {cx - spacing/2, cy + spacing/3},
                {cx + spacing/2, cy + spacing/3}
            };
            case 4 -> new double[][]{
                {cx - spacing/2, cy - spacing/2},
                {cx + spacing/2, cy - spacing/2},
                {cx - spacing/2, cy + spacing/2},
                {cx + spacing/2, cy + spacing/2}
            };
            case 5 -> new double[][]{
                {cx - spacing/2, cy - spacing/2},
                {cx + spacing/2, cy - spacing/2},
                {cx, cy},
                {cx - spacing/2, cy + spacing/2},
                {cx + spacing/2, cy + spacing/2}
            };
            case 6 -> new double[][]{
                {cx - spacing/2, cy - spacing},
                {cx + spacing/2, cy - spacing},
                {cx - spacing/2, cy},
                {cx + spacing/2, cy},
                {cx - spacing/2, cy + spacing},
                {cx + spacing/2, cy + spacing}
            };
            default -> getCircularPositions(Math.min(count, 12), cx, cy, spacing);
        };
    }

    private double[][] getCircularPositions(int count, double cx, double cy, double radius) {
        double[][] positions = new double[count][2];
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count - Math.PI / 2;
            positions[i][0] = cx + radius * Math.cos(angle);
            positions[i][1] = cy + radius * Math.sin(angle);
        }
        return positions;
    }

    private Circle createSeedCircle(double radius) {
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

    private StackPane createBowlIcon() {
        Rectangle bowl = new Rectangle(30, 20);
        bowl.setArcWidth(10);
        bowl.setArcHeight(10);
        bowl.getStyleClass().add("bowl-icon");
        StackPane pane = new StackPane(bowl);
        return pane;
    }

    public void setOnPitClick(IntConsumer handler) {
        this.onPitClick = handler;
    }

    public void update(Board board) {
        int[] pits = board.getPits();
        currentPits = pits.clone();

        for (int i = 0; i < Board.TOTAL_PITS; i++) {
            updateSeedsInPit(i, pits[i]);
        }

        // Update turn label based on current player
        if (board.getCurrentPlayer() == Player.HUMAN) {
            turnLabel.setText("YOUR TURN - CLICK A PIT TO PLAY");
            turnLabel.getStyleClass().remove("turn-ai");
            turnLabel.getStyleClass().add("turn-human");
        } else {
            turnLabel.setText("COMPUTER'S TURN");
            turnLabel.getStyleClass().remove("turn-human");
            turnLabel.getStyleClass().add("turn-ai");
        }
    }

    public void highlightValidMoves(List<Integer> validMoves) {
        // Clear all highlights first
        for (int i = 0; i < Board.TOTAL_PITS; i++) {
            if (pitNodes[i] != null) {
                Circle outerCircle = (Circle) pitNodes[i].getChildren().get(0);
                outerCircle.getStyleClass().remove("pit-valid");
                outerCircle.getStyleClass().remove("pit-invalid");
            }
        }
        // Add highlights to valid moves
        for (int pit : validMoves) {
            Circle outerCircle = (Circle) pitNodes[pit].getChildren().get(0);
            outerCircle.getStyleClass().add("pit-valid");
        }
    }

    public void clearHighlights() {
        for (int i = 0; i < Board.TOTAL_PITS; i++) {
            if (pitNodes[i] != null) {
                Circle outerCircle = (Circle) pitNodes[i].getChildren().get(0);
                outerCircle.getStyleClass().remove("pit-valid");
                outerCircle.getStyleClass().remove("pit-invalid");
                outerCircle.getStyleClass().remove("pit-hover");
            }
        }
    }

    public void setStatus(String status) {
        if (status.toLowerCase().contains("ai") || status.toLowerCase().contains("computer")) {
            turnLabel.setText(status.toUpperCase());
        } else if (status.toLowerCase().contains("win") || status.toLowerCase().contains("draw")) {
            turnLabel.setText(status.toUpperCase());
            turnLabel.getStyleClass().add("game-over");
        } else {
            turnLabel.setText(status.toUpperCase());
        }
    }

    public void setEnabled(boolean enabled) {
        for (int i = 0; i < Board.TOTAL_PITS; i++) {
            if (pitNodes[i] != null) {
                pitNodes[i].setDisable(!enabled);
                pitNodes[i].setOpacity(enabled ? 1.0 : 0.8);
            }
        }
    }
}
