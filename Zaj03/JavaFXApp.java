import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.animation.AnimationTimer;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

import java.util.ArrayList;
import java.util.List;

import java.util.Random;
import gp.Gp;
import gp.Gp_values;



class P_move {
    Gp_values pad_state;
    public P_move(Gp_values pad_state) { this.pad_state = pad_state; }
}

class G_task extends Task<P_move> {
    Gp gamepad;
    final int VENDOR_ID = 0x0810;

    @Override
    protected P_move call() throws Exception {
        gamepad = new Gp();
        int result = gamepad.gp_open(VENDOR_ID, 0x0001);

        while (!isCancelled()) {
            if (result != -1) {
                try {
                    updateValue(new P_move(gamepad.get_values()));
                } catch (Exception e) {
                    // Ignorujemy błędy odczytu
                }
            }
            Thread.sleep(16);
        }
        return null;
    }
}

class Game_service extends Service<P_move> {
    @Override
    protected Task<P_move> createTask() { return new G_task(); }
}

public class JavaFXApp extends Application {
    Game_service g_s;
    Pane root;
    Rectangle player;
    Rectangle target;
    Rectangle bullet;

    double rawLX = 0;
    double rawLY = 0;
    double rawRX = 0;
    double rawRY = 0;

    boolean btnShoot;

    boolean dpadLeft, dpadRight, dpadUp, dpadDown;
    boolean keyUp, keyDown, keyLeft, keyRight;

    Random random = new Random();

    List<Bullet> bullets = new ArrayList<>();
    long lastShootTime = 0;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        root = new Pane();
        root.setStyle("-fx-background-color: #222222;");

        player = new Rectangle(30, 30, Color.DODGERBLUE);
        player.setTranslateX(465);
        player.setTranslateY(285);

        target = new Rectangle(30, 30, Color.CRIMSON);
        respawnTarget();

        root.getChildren().addAll(player, target);

        Scene scene = new Scene(root, 960, 600);

        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case W: case UP: keyUp = true; break;
                case S: case DOWN: keyDown = true; break;
                case A: case LEFT: keyLeft = true; break;
                case D: case RIGHT: keyRight = true; break;
            }
        });

        scene.setOnKeyReleased(e -> {
            switch (e.getCode()) {
                case W: case UP: keyUp = false; break;
                case S: case DOWN: keyDown = false; break;
                case A: case LEFT: keyLeft = false; break;
                case D: case RIGHT: keyRight = false; break;
            }
        });



        stage.setScene(scene);
        stage.setTitle("Square Collector");
        stage.show();

        g_s = new Game_service();
        g_s.valueProperty().addListener((obs, oldV, newV) -> {
            Platform.runLater(() -> {
                if (newV != null && newV.pad_state != null) {

                    // Zapisujemy surowe wartości
                    rawLX = newV.pad_state.LX;
                    rawLY = newV.pad_state.LY;
                    rawRX = newV.pad_state.RX;
                    rawRY = newV.pad_state.RY;

                    // WYŚWIETL TO W KONSOLI, ABY ZOBACZYĆ CO NAPRAWDĘ ZWRACA C:
                    System.out.println("LX: " + rawLX + " LY: " + rawLY + " | RX: " + rawRX + " RY: " + rawRY);

                    dpadLeft = newV.pad_state.buttons[14];
                    dpadRight = newV.pad_state.buttons[12];
                    dpadUp = newV.pad_state.buttons[11];
                    dpadDown = newV.pad_state.buttons[13];

                    btnShoot = newV.pad_state.buttons[1];4
                }
            });
        });
        g_s.start();



        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateGame();
            }
        };
        timer.start();
    }

class Bullet {
    Rectangle shape;
    double speedX, speedY;

    public Bullet(double x, double y, double speedX, double speedY) {
        // Mały żółty pocisk
        shape = new Rectangle(8, 8, Color.YELLOW);
        shape.setTranslateX(x);
        shape.setTranslateY(y);
        this.speedX = speedX;
        this.speedY = speedY;
    }
}

private void updateGame() {
        double moveX = 0;
        double moveY = 0;


        //boolean shoot = false;

        // 1. Klawiatura ma najwyższy priorytet
        if (keyLeft) moveX = -1.0;
        if (keyRight) moveX = 1.0;
        if (keyUp) moveY = -1.0;
        if (keyDown) moveY = 1.0;

        // 2. D-Pad (krzyżak)
        if (dpadLeft) moveX = -1.0;
        if (dpadRight) moveX = 1.0;
        if (dpadUp) moveY = -1.0;
        if (dpadDown) moveY = 1.0;

        double bulletSpeedX = 0;
        double bulletSpeedY = 0;
        double rightDeadzone = 15.0;

        if (Math.abs(rawRX) > rightDeadzone) {
                bulletSpeedX = (rawRX / 128.0) * 10.0; // Prędkość 10.0 px/klatkę
            }
        if (Math.abs(rawRY) > rightDeadzone) {
               bulletSpeedY = (rawRY / 128.0) * 10.0;
            }

        boolean isAiming = (bulletSpeedX != 0 || bulletSpeedY != 0);

        // 1. Obsługa wystrzału pocisku (np. maksymalnie raz na 200 milisekund)
        long now = System.currentTimeMillis();
        if (btnShoot && (now - lastShootTime > 200)) {
            lastShootTime = now;

            if (!isAiming) {
                bulletSpeedX = 10.0;
                bulletSpeedY = 0.0;
            }


    // Tworzymy pocisk w centrum gracza (środek prostokąta gracza)
            double startX = player.getTranslateX() + 11;
            double startY = player.getTranslateY() + 11;

    // Domyślnie leci w prawo (lub w górę - do wyboru: speedX=8, speedY=0)
            Bullet b = new Bullet(startX, startY, bulletSpeedX, bulletSpeedY);
            bullets.add(b);
            root.getChildren().add(b.shape);
        }

// 2. Aktualizacja i ruch wszystkich pocisków na ekranie
        List<Bullet> toRemove = new ArrayList<>();
        for (Bullet b : bullets) {
            b.shape.setTranslateX(b.shape.getTranslateX() + b.speedX);
            b.shape.setTranslateY(b.shape.getTranslateY() + b.speedY);

    // Trafienie pocisku w cel (czerwony kwadrat)
            if (b.shape.getBoundsInParent().intersects(target.getBoundsInParent())) {
                System.out.println("Trafienie pociskiem!");
                respawnTarget();
                toRemove.add(b);
            }
    // Wylot poza ekran
            else if (b.shape.getTranslateX() > 960 || b.shape.getTranslateX() < 0 ||
                    b.shape.getTranslateY() > 600 || b.shape.getTranslateY() < 0) {
                toRemove.add(b);
            }
        }

// 3. Czyszczenie usuniętych pocisków z widoku i pamięci
        for (Bullet b : toRemove) {
            root.getChildren().remove(b.shape);
            bullets.remove(b);
        }

        // 3. Analog (uwzględniamy środek na poziomie 128 oraz strefę martwą)
        if (moveX == 0 && moveY == 0) {
            double deadzone = 15.0;
            //double centerOffset = 128.0; // Środek analoga to zazwyczaj 128 w skali 0-255

            //double adjustedLX = rawLX - centerOffset;
            //double adjustedLY = rawLY - centerOffset;

            if (Math.abs(rawLX) > deadzone) {
                moveX = rawLX / 128.0;
            }
            if (Math.abs(rawLY) > deadzone) {
                moveY = rawLY / 128.0;
            }
        }

        player.setTranslateX(player.getTranslateX() + (moveX * 3.0));
        player.setTranslateY(player.getTranslateY() + (moveY * 3.0));

        if (player.getTranslateX() < 0) player.setTranslateX(0);
        if (player.getTranslateX() > 930) player.setTranslateX(930);
        if (player.getTranslateY() < 0) player.setTranslateY(0);
        if (player.getTranslateY() > 570) player.setTranslateY(570);

        if (player.getBoundsInParent().intersects(target.getBoundsInParent())) {
            System.out.println("Punkt zebrany!");
            respawnTarget();
        }
    }

    private void respawnTarget() {
        double rx = random.nextInt(900) + 30;
        double ry = random.nextInt(540) + 30;
        target.setTranslateX(rx);
        target.setTranslateY(ry);
    }

    @Override
    public void stop() {
        if (g_s != null) g_s.cancel();
    }
}
