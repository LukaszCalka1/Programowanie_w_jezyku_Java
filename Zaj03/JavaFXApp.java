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

    double rawLX = 0;
    double rawLY = 0;

    boolean btnShoot;
    boolean keyShoot;

    boolean dpadLeft, dpadRight, dpadUp, dpadDown;
    boolean aimUp, aimRight, aimDown, aimLeft;
    boolean keyAimUp, keyAimRight, keyAimDown, keyAimLeft;
    boolean keyUp, keyDown, keyLeft, keyRight;

    Random random = new Random();

    List<Bullet> bullets = new ArrayList<>();
    long lastShootTime = 0;
    // Ostatni kierunek celowania (start: w prawo)
    double lastAimX = 10.0;
    double lastAimY = 0.0;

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

        // WASD = ruch, strzałki = kierunek strzału
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case W: keyUp = true; break;
                case S: keyDown = true; break;
                case A: keyLeft = true; break;
                case D: keyRight = true; break;
                case UP: keyAimUp = true; break;
                case DOWN: keyAimDown = true; break;
                case LEFT: keyAimLeft = true; break;
                case RIGHT: keyAimRight = true; break;
                case SPACE: keyShoot = true; break;
            }
        });

        scene.setOnKeyReleased(e -> {
            switch (e.getCode()) {
                case W: keyUp = false; break;
                case S: keyDown = false; break;
                case A: keyLeft = false; break;
                case D: keyRight = false; break;
                case UP: keyAimUp = false; break;
                case DOWN: keyAimDown = false; break;
                case LEFT: keyAimLeft = false; break;
                case RIGHT: keyAimRight = false; break;
                case SPACE: keyShoot = false; break;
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

                    dpadLeft = newV.pad_state.buttons[14];
                    dpadRight = newV.pad_state.buttons[12];
                    dpadUp = newV.pad_state.buttons[11];
                    dpadDown = newV.pad_state.buttons[13];

                    aimUp = newV.pad_state.buttons[7];     // 1 = N
                    aimRight = newV.pad_state.buttons[8];  // 2 = E
                    aimDown = newV.pad_state.buttons[9];   // 3 = S
                    aimLeft = newV.pad_state.buttons[10];  // 4 = W

                    btnShoot = newV.pad_state.buttons[1];  // TR = spust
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

        // Kierunek strzału: pad 1–4 + strzałki 
        final double bulletSpeed = 10.0;
        double dirX = 0;
        double dirY = 0;
        if (aimLeft || keyAimLeft) dirX -= 1;
        if (aimRight || keyAimRight) dirX += 1;
        if (aimUp || keyAimUp) dirY -= 1;
        if (aimDown || keyAimDown) dirY += 1;

        double bulletSpeedX;
        double bulletSpeedY;
        if (dirX != 0 || dirY != 0) {
            double len = Math.sqrt(dirX * dirX + dirY * dirY);
            bulletSpeedX = (dirX / len) * bulletSpeed;
            bulletSpeedY = (dirY / len) * bulletSpeed;
            lastAimX = bulletSpeedX;
            lastAimY = bulletSpeedY;
        } else {
            // Brak wciśniętego kierunku - ostatni znany kierunek
            bulletSpeedX = lastAimX;
            bulletSpeedY = lastAimY;
        }

        // Obsługa wystrzału (TR lub spacja, cooldown 200 ms)
        long now = System.currentTimeMillis();
        if ((btnShoot || keyShoot) && (now - lastShootTime > 200)) {
            lastShootTime = now;

            double startX = player.getTranslateX() + 11;
            double startY = player.getTranslateY() + 11;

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
