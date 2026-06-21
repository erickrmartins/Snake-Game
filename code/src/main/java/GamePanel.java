import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    static final int  WIDTH = 600;
    static final int HEIGHT = 600;
    static final int UNIT_SIZE = 25;
    static final int GAME_UNITS = ((WIDTH *  HEIGHT) / UNIT_SIZE);
    static final int DELAY = 65;
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int applesEaten;
    int inicialBodyParts = 5;
    int bodyParts = inicialBodyParts;
    int appleX;
    int appleY;
    Direction direction = Direction.RIGHT;
    static boolean moved = false;
    static boolean gameOver = false;
    static boolean gameWon = false;
    boolean running = false;
    Timer timer;
    Random random;

    public GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        start();
    }

    public void start() {
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    public void restart() {
        timer.stop();
        gameOver = false;
        running = false;

        //Reset stats
        bodyParts = inicialBodyParts;
        applesEaten = 0;
        direction = Direction.RIGHT;

        //Start position of the snake
        for (int i = 0; i < GAME_UNITS; i++) {
            x[i] = 0;
            y[i] = 0;
        }

        start();
    }

    public void paint(Graphics g) {
        super.paint(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            /*
            //Draw grid
            for (int i = 0; i < HEIGHT/UNIT_SIZE; i++) {
                g.drawLine(i*UNIT_SIZE, 0, i*UNIT_SIZE, HEIGHT);
                g.drawLine(0, i*UNIT_SIZE, WIDTH, i*UNIT_SIZE);
            }
             */

            //Draw apple
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            //Draw snake
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.white);
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
                else {
                    g.setColor(Color.gray);
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }

            //Draw score
            g.setColor(Color.red);
            g.setFont(new Font("Arial", Font.BOLD, 25));
            FontMetrics metrics = getFontMetrics(g.getFont());
            String text = "Score: " + applesEaten;
            g.drawString(text, (WIDTH - metrics.stringWidth(text)) / 2, g.getFont().getSize());
        }
        else {
            if (gameWon) {
                gameWon(g);
            }
            else {
                gameOver(g);
            }
        }
    }

    public void newApple() {
        boolean ready = true;
        int randomX = 0;
        int randomY = 0;
        while(ready) {
            ready = false;
            randomX = random.nextInt((int) (WIDTH / UNIT_SIZE)) * UNIT_SIZE;
            randomY = random.nextInt((int) (HEIGHT / UNIT_SIZE)) * UNIT_SIZE;

            // checks if apple is inside the snake's body
            for (int i = bodyParts; i > 0; i--) {
                if (randomX == x[i] && randomY == y[i]) {
                    ready = true;
                }
            }
        }
        appleX = randomX;
        appleY = randomY;
    }

    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i-1];
            y[i] = y[i-1];
        }

         switch (direction) {
            case UP:
                y[0] = y[0] - UNIT_SIZE;
                break;
             case DOWN:
                 y[0] = y[0] + UNIT_SIZE;
                 break;
             case RIGHT:
                 x[0] = x[0] + UNIT_SIZE;
                 break;
             case LEFT:
                 x[0] = x[0] - UNIT_SIZE;
                 break;
         }
    }

    public void checkWin() {
        if (applesEaten == GAME_UNITS) {
            gameWon = true;
            running = false;
            timer.stop();
        }
    }

    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            applesEaten++;
            checkWin();
            bodyParts++;
            newApple();
        }
    }

    public void checkCollisions() {
        //CHECKS IF HEAD COLLIDES WITH BODY
        for (int i = bodyParts; i > 0; i--) {
             if (x[0] == x[i] && y[0] == y[i]) {
                 running = false;
             }
        }

        //CHECK IF HEAD COLLIDES WITH BORDERS
        if (x[0] < 0 || x[0] >= WIDTH || y[0] < 0 || y[0] >= HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    public void gameWon(Graphics g) {
        // Score text
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        String textScore = "Score: " + applesEaten;
        g.drawString(textScore, (WIDTH - metrics1.stringWidth(textScore)) / 2, HEIGHT / 3);

        // Game win text
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        String textGameOver = "You Won!!!";
        g.drawString(textGameOver, (WIDTH - metrics2.stringWidth(textGameOver)) / 2, HEIGHT  / 2);

        // Draw retry text
        g.setColor(Color.lightGray);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        String textRetry = "Press any key to restart";
        g.drawString(textRetry, (WIDTH - metrics3.stringWidth(textRetry)) / 2, HEIGHT  / 3 * 2);
    }

    public void gameOver(Graphics g) {
        gameOver = true;

        // Score text
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        String textScore = "Score: " + applesEaten;
        g.drawString(textScore, (WIDTH - metrics1.stringWidth(textScore)) / 2, HEIGHT / 3);

        // Game over text
        g.setColor(Color.red);
        g.setFont(new Font("Arial", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        String textGameOver = "Game Over";
        g.drawString(textGameOver, (WIDTH - metrics2.stringWidth(textGameOver)) / 2, HEIGHT  / 2);

        // Draw retry text
        g.setColor(Color.lightGray);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        String textRetry = "Press any key to restart";
        g.drawString(textRetry, (WIDTH - metrics3.stringWidth(textRetry)) / 2, HEIGHT  / 3 * 2);

    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
            moved = false;
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        public void keyPressed(KeyEvent e) {
            if (!gameOver) {
                if (!moved) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_LEFT:
                            if (direction != Direction.RIGHT) {
                                direction = Direction.LEFT;
                                moved = true;
                            }
                            break;
                        case KeyEvent.VK_RIGHT:
                            if (direction != Direction.LEFT) {
                                direction = Direction.RIGHT;
                                moved = true;
                            }
                            break;
                        case KeyEvent.VK_UP:
                            if (direction != Direction.DOWN) {
                                direction = Direction.UP;
                                moved = true;
                            }
                            break;
                        case KeyEvent.VK_DOWN:
                            if (direction != Direction.UP) {
                                direction = Direction.DOWN;
                                moved = true;
                            }
                            break;
                    }
                }
            }
            else {
                restart();
            }
        }
    }
}
