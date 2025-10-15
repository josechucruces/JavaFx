import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

public class PongController {

    @FXML
    private Canvas gameCanvas;

    private double width;
    private double height;

    private double paddleWidth = 10;
    private double paddleHeight = 50;

    private double playerY;
    private double aiY;

    private double ballX, ballY;
    private double ballRadius = 10;
    private double ballSpeedX = 4;
    private double ballSpeedY = 3;

    private boolean upPressed = false;
    private boolean downPressed = false;

    private int playerScore = 0;
    private int aiScore = 0;

    @FXML
    public void initialize() {
        width = gameCanvas.getWidth();
        height = gameCanvas.getHeight();

        playerY = height / 2 - paddleHeight / 2;
        aiY = height / 2 - paddleHeight / 2;
        ballX = width / 2;
        ballY = height / 2;

        GraphicsContext gc = gameCanvas.getGraphicsContext2D();

        gameCanvas.setFocusTraversable(true); // importante para recibir teclado
        gameCanvas.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.UP) upPressed = true;
            if (e.getCode() == KeyCode.DOWN) downPressed = true;
        });

        gameCanvas.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.UP) upPressed = false;
            if (e.getCode() == KeyCode.DOWN) downPressed = false;
        });

        // --- Crear botones dinámicamente ---
        Button increaseSizeButton = new Button("Aumentar tamaño");
        increaseSizeButton.setLayoutX(650);
        increaseSizeButton.setLayoutY(50);
        increaseSizeButton.setOnAction(e -> paddleHeight += 10);

        Button decreaseSizeButton = new Button("Disminuir tamaño");
        decreaseSizeButton.setLayoutX(650);
        decreaseSizeButton.setLayoutY(100);
        decreaseSizeButton.setOnAction(e -> paddleHeight = Math.max(20, paddleHeight - 10));

        ((AnchorPane) gameCanvas.getParent()).getChildren().addAll(increaseSizeButton, decreaseSizeButton);
        // --- Fin botones ---

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
                draw(gc);
            }
        };
        timer.start();
    }

    private void update() {
        // Movimiento del jugador
        if (upPressed && playerY > 0) playerY -= 5;
        if (downPressed && playerY < height - paddleHeight) playerY += 5;

        // IA simple
        if (aiY + paddleHeight / 2 < ballY) aiY += 4;
        if (aiY + paddleHeight / 2 > ballY) aiY -= 4;

        // Movimiento de la bola
        ballX += ballSpeedX;
        ballY += ballSpeedY;

        // Rebote en bordes
        if (ballY <= 0 || ballY >= height - ballRadius) ballSpeedY *= -1;

        // Colisiones con barras
        if (ballX <= paddleWidth && ballY + ballRadius >= playerY && ballY <= playerY + paddleHeight) {
            ballSpeedX *= -1;

            double relativeY = (ballY + ballRadius / 2) - (playerY + paddleHeight / 2);
            ballSpeedY = relativeY * 0.1;
        }

        if (ballX >= width - paddleWidth - ballRadius && ballY + ballRadius >= aiY && ballY <= aiY + paddleHeight)
            ballSpeedX *= -1;

        // Puntos
        if (ballX < 0) {
            aiScore++;
            resetBall();
        }
        if (ballX > width) {
            playerScore++;
            resetBall();
        }
    }

    private void draw(GraphicsContext gc) {
        gc.setFill(Color.ORANGE);
        gc.fillRect(0, 0, width, height);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, playerY, paddleWidth, paddleHeight);
        gc.fillRect(width - paddleWidth, aiY, paddleWidth, paddleHeight);
        gc.fillOval(ballX, ballY, ballRadius, ballRadius);

        gc.fillText("Josechu: " + playerScore + "   IA: " + aiScore, width / 2 - 60, 40);
    }

    private void resetBall() {
        ballX = width / 2;
        ballY = height / 2;
        ballSpeedX *= -1;
    }

}
