import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import javax.imageio.ImageIO;
import java.io.IOException;
import javax.sound.sampled.*;

public class PandaAdventure extends JPanel implements ActionListener, KeyListener {

    // Game window
    final int WIDTH = 900;
    final int HEIGHT = 600;

    Timer timer;

    // Panda position and movement
    int pandaX = 80;
    int pandaY = 420;

    //backgrounds
    Image jungleBackground;
    Image mainBackground;
    Image mushroom;
    Image exit;

    //panda images
    Image pandaIdle;
    Image pandaRun;
    Image pandaJump;
    Image pandaFall;
    Image victoryBackground;

    int pandaWidth = 85;
    int pandaHeight = 100;

    double velocityY = 0;
    double gravity = 0.6;

    boolean left, right;
    boolean onGround = false;

    // Game status
    int score = 0;
    boolean gameOver = false;
    boolean won = false;
    Clip backgroundMusic;
    Clip homeBackgroundMusic;

    // Play sound
    public void playSound(String filename) {

        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/" + filename));

            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Background music
    public void playBackgroundMusic() {
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/background.wav"));

            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audio);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Home screen's background music
    public void playHomeBackgroundMusic() {
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/home.wav"));

            homeBackgroundMusic = AudioSystem.getClip();
            homeBackgroundMusic.open(audio);
            homeBackgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    boolean startScreen = true;
    boolean fireflyOn = true;

    int cameraX = 0;
    // Confetti
    int[] confettiX = new int[30];
    int[] confettiY = new int[30];

    //length of the game
    final int WORLD_WIDTH = 2500;

    //Mushroom
    ArrayList<Rectangle> coins = new ArrayList<>();

    // Platforms
    ArrayList<Rectangle> platforms = new ArrayList<>();



    // Obstacles
    ArrayList<Rectangle> spikes = new ArrayList<>();
    // Three surprise spikes
    Rectangle surpriseSpike1 = new Rectangle(1110, 490, 55, 30);
    Rectangle surpriseSpike2 = new Rectangle(2220, 490, 55, 30);
    Rectangle surpriseSpike3 = new Rectangle(1850, 490, 55, 30);

    boolean surpriseSpike1Added = false;
    boolean surpriseSpike2Added = false;
    boolean surpriseSpike3Added = false;

    public PandaAdventure() {

        try{
            jungleBackground = ImageIO.read(
                    getClass().getResource("/images/home.png"));
            pandaIdle = ImageIO.read(
                    getClass().getResource("/images/panda_idle.png"));

            pandaRun = ImageIO.read(
                    getClass().getResource("/images/panda_run.png"));

            pandaJump = ImageIO.read(
                    getClass().getResource("/images/panda_jump.png"));

            pandaFall = ImageIO.read(
                    getClass().getResource("/images/panda_fall.png"));
            mainBackground = ImageIO.read(
                    getClass().getResource("/images/main_bg.png"));
            victoryBackground = ImageIO.read(
                    getClass().getResource("/images/victory.png"));
            mushroom = ImageIO.read(
                    getClass().getResource("/images/mushroom.png"));
            exit = ImageIO.read(
                    getClass().getResource("/images/exit.png"));

        }catch(IOException e){
            e.printStackTrace();
        }

        playHomeBackgroundMusic();

        // Firefly blinking
        Timer t = new Timer(500, e -> {
            fireflyOn = !fireflyOn;
            repaint();
        });
        // Confetti positions
        for (int i = 0; i < 30; i++) {
            confettiX[i] = (int) (Math.random() * WIDTH);
            confettiY[i] = (int) (Math.random() * HEIGHT);
        }

        t.start();

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(120, 200, 255));

        setFocusable(true);
        addKeyListener(this);

        // Start button
        JButton startButton = new JButton("START");

        startButton.setFont(new Font("Garamond", Font.BOLD, 20));
        startButton.setBackground(new Color(120, 72, 35));
        startButton.setForeground(Color.WHITE);

        startButton.setOpaque(true);
        startButton.setContentAreaFilled(true);
        startButton.setFocusPainted(false);

        startButton.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 180, 100), 3
                )
        );
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        startButton.setBounds(360, 510, 200, 45);
        startButton.addActionListener(e -> {
            playSound("button.wav");
            startScreen = false;
            //stop home screen music
            if (homeBackgroundMusic != null) {
                homeBackgroundMusic.stop();
                homeBackgroundMusic.close();
            }
            playBackgroundMusic();
            startButton.setVisible(false);
            requestFocusInWindow();
            repaint();

        });
        setLayout(null);
        add(startButton);

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(120, 200, 255));

        setFocusable(true);
        addKeyListener(this);

        // Victory button clicks
        addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                int x = e.getX();
                int y = e.getY();

                if (won) {

                    // Play Again
                    if (x >= 200 && x <= 380 && y >= 510 && y <= 565) {
                        restartGame();
                        requestFocusInWindow();
                        playSound("button.wav");
                    }

                    // Exit
                    else if (x >= 520 && x <= 700 && y >= 510 && y <= 565) {
                        playSound("button.wav");
                        System.exit(0);
                    }
                }
            }
        });


        // Ground platforms
        platforms.add(new Rectangle(0, 520, 480, 80));
        platforms.add(new Rectangle(580, 520, 370, 80));
        platforms.add(new Rectangle(1080, 520, 370, 80));
        platforms.add(new Rectangle(1550, 520, 350, 80));

        //Extended ground
        platforms.add(new Rectangle(1900,520,600,80));

        // Floating platforms
        platforms.add(new Rectangle(340, 420, 130, 20));
        platforms.add(new Rectangle(700, 390, 140, 20));
        platforms.add(new Rectangle(1160, 420, 130, 20));
        platforms.add(new Rectangle(1510, 360, 140, 20));
        platforms.add(new Rectangle(1950, 420, 140, 20));

        // Mushrooms
        coins.add(new Rectangle(180, 455, 25, 25));
        coins.add(new Rectangle(390, 365, 25, 25));
        coins.add(new Rectangle(740, 335, 25, 25));
        coins.add(new Rectangle(850, 465, 25, 25));
        coins.add(new Rectangle(1200, 365, 25, 25));
        coins.add(new Rectangle(1550, 305, 25, 25));
        coins.add(new Rectangle(1700, 465, 25, 25));

        // Noemal Spikes
        spikes.add(new Rectangle(260, 490, 55, 30));
        spikes.add(new Rectangle(800, 490, 55, 30));
        spikes.add(new Rectangle(1300, 490, 55, 30));

        timer = new Timer(16, this);
        timer.start();

    }

    // Main game update
    public void actionPerformed(ActionEvent e) {

        if (!gameOver && !won && !startScreen) {
            movePanda();
            // First surprise spike
            if (pandaX > 1030 && !surpriseSpike1Added) {
                spikes.add(surpriseSpike1);
                surpriseSpike1Added = true;
            }

            // Second surprise spike near finish
            if (pandaX > 2100 && !surpriseSpike2Added) {
                spikes.add(surpriseSpike2);
                surpriseSpike2Added = true;
            }

            // Third surprise spike
            if (pandaX > 1820 && !surpriseSpike3Added) {
                spikes.add(surpriseSpike3);
                surpriseSpike3Added = true;
            }
            collectCoins();
            checkGameStatus();
        }

        repaint();
    }

    // Panda movement and jumping
    public void movePanda() {

        if (left) {
            pandaX -= 5;
        }

        if (right) {
            pandaX += 5;
        }

        if (pandaX < 0) {
            pandaX = 0;
        }

        // Gravity
        int previousY = pandaY;

        velocityY += gravity;
        pandaY += (int) velocityY;

        onGround = false;

        Rectangle panda = new Rectangle(
                pandaX + 5, pandaY, pandaWidth, pandaHeight
        );

        // Platform collision
        for (Rectangle platform : platforms) {

            if (pandaX + pandaWidth / 2 < platform.x + platform.width + 15
                    && pandaX + pandaWidth / 2 > platform.x - 15
                    && velocityY >= 0
                    && previousY + pandaHeight <= platform.y
                    && pandaY + pandaHeight >= platform.y) {

                pandaY = platform.y - pandaHeight;
                velocityY = 0;
                onGround = true;
            }
        }

        // Camera follows panda
        cameraX = pandaX - WIDTH / 2;

        if (cameraX < 0) {
            cameraX = 0;
        }

        if (cameraX > WORLD_WIDTH - WIDTH) {
            cameraX = WORLD_WIDTH - WIDTH;
        }
    }

    // Collect mushrooms
    public void collectCoins() {

        Rectangle panda = new Rectangle(
                pandaX, pandaY, pandaWidth, pandaHeight
        );

        Iterator<Rectangle> iterator = coins.iterator();

        while (iterator.hasNext()) {

            Rectangle coin = iterator.next();

            if (panda.intersects(coin)) {
                score += 10;
                iterator.remove();
                playSound("mushroom.wav");
            }
        }
    }

    // Check winning and losing
    public void checkGameStatus() {

        Rectangle panda = new Rectangle(
                pandaX + 12, pandaY + 15, 46, 65
        );

        for (Rectangle s : spikes) {

            for (int i = 0; i < s.width; i += 15) {

                int[] xPoints = {
                        s.x + i,
                        s.x + i + 7,
                        s.x + i + 15
                };

                int[] yPoints = {
                        s.y + s.height,
                        s.y,
                        s.y + s.height
                };

                Polygon spike = new Polygon(xPoints, yPoints, 3);

                if (spike.intersects(panda)) {
                    gameOver = true;
                    playSound("spike.wav");
                    break;
                }
            }

            if (pandaY > HEIGHT + 100) {
                gameOver = true;
                playSound("fall.wav");
            }

            //Finish line
            if (pandaX > 2350) {
                won = true;
                playSound("victory.wav");
            }
        }
    }

    // Draw everything
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        // Start screen
        if (startScreen) {
            g.drawImage(jungleBackground, 0, 0, WIDTH, HEIGHT, this);
            // Golden fireflies
            if (fireflyOn) {

                g.setColor(new Color(255, 215, 100, 100));

                g.fillOval(145, 195, 18, 18);
                g.fillOval(245, 345, 18, 18);
                g.fillOval(695, 175, 18, 18);
                g.fillOval(795, 395, 18, 18);
                g.fillOval(345, 145, 18, 18);
                g.fillOval(545, 250, 18, 18);
                g.fillOval(600, 420, 18, 18);
                g.fillOval(100, 400, 18, 18);
                g.fillOval(450, 380, 18, 18);
                g.fillOval(850, 300, 18, 18);
                g.fillOval(50, 50, 18, 18);
                g.fillOval(300, 70, 18, 18);
                g.fillOval(500, 45, 18, 18);
                g.fillOval(750, 65, 18, 18);
                g.fillOval(60, 530, 18, 18);
                g.fillOval(280, 550, 18, 18);
                g.fillOval(550, 535, 18, 18);
                g.fillOval(750, 545, 18, 18);

                // Bright centers
                g.setColor(new Color(255, 245, 190));

                g.fillOval(150, 200, 8, 8);
                g.fillOval(250, 350, 8, 8);
                g.fillOval(700, 180, 8, 8);
                g.fillOval(800, 400, 8, 8);
                g.fillOval(350, 150, 8, 8);
                g.fillOval(550, 255, 8, 8);
                g.fillOval(605, 425, 8, 8);
                g.fillOval(105, 405, 8, 8);
                g.fillOval(455, 385, 8, 8);
                g.fillOval(855, 305, 8, 8);
                g.fillOval(55, 55, 8, 8);
                g.fillOval(305, 75, 8, 8);
                g.fillOval(505, 50, 8, 8);
                g.fillOval(755, 70, 8, 8);
                g.fillOval(65, 535, 8, 8);
                g.fillOval(285, 555, 8, 8);
                g.fillOval(555, 540, 8, 8);
                g.fillOval(755, 550, 8, 8);
            }
            return;
        }

        // Victory screen
        if (won) {
            g.drawImage(victoryBackground, 0, 0, WIDTH, HEIGHT, this);
            // Confetti animation
            Color[] colors = {
                    Color.RED,
                    Color.BLUE,
                    Color.YELLOW,
                    Color.GREEN,
                    Color.ORANGE
            };

            for (int i = 0; i < 30; i++) {

                g.setColor(colors[i % 5]);

                g.fillRect(confettiX[i], confettiY[i], 6, 8);

                confettiY[i] += 3;

                if (confettiY[i] > HEIGHT) {
                    confettiY[i] = 0;
                    confettiX[i] = (int) (Math.random() * WIDTH);
                }
            }

            // Play Again button
            g.setColor(new Color(110, 75, 40));
            g.fillRoundRect(200, 510, 180, 55, 20, 20);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("PLAY AGAIN", 225, 545);

            // Exit button
            g.setColor(new Color(110, 75, 40));
            g.fillRoundRect(520, 510, 180, 55, 20, 20);

            g.setColor(Color.WHITE);
            g.drawString("EXIT GAME", 560, 545);

            return;
        }
            Graphics2D g2 = (Graphics2D) g;

        // Main Background
        g2.drawImage(mainBackground,0,0,WIDTH,HEIGHT,this);

        // Move camera
        g2.translate(-cameraX, 0);

        // Draw platforms
        for (Rectangle p : platforms) {

            g2.setColor(new Color(110, 70, 35));
            g2.fillRect(p.x, p.y, p.width, p.height);

            g2.setColor(new Color(65, 180, 65));
            g2.fillRect(p.x, p.y, p.width, 15);
        }

        // Draw spikes
        g2.setColor(Color.RED);

        for (Rectangle s : spikes) {

            for (int i = 0; i < s.width; i += 15) {

                int[] xPoints = {
                        s.x + i,
                        s.x + i + 7,
                        s.x + i + 15
                };

                int[] yPoints = {
                        s.y + s.height,
                        s.y,
                        s.y + s.height
                };

                g2.fillPolygon(xPoints, yPoints, 3);
            }
        }

        // Mushroom collectibles
        for (Rectangle coin : coins) {
            g2.drawImage(mushroom,coin.x,coin.y,35,40,this);
        }


        // Finish door
        g2.drawImage(exit, 2320, 370, 140, 160, this);

        // Draw panda
        drawPanda(g2);

        g2.translate(cameraX, 0);

        // Score
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 23));
        g2.drawString("Jungle Jinx", 25, 35);
        g2.drawString("Score: " + score, 735, 35);

        // Game over screen
        if (gameOver) {
            showMessage(g2, "GAME OVER! Press R to Restart");
        }

        // Winning screen
        if (won) {
            showMessage(g2, "YOU WIN! Press R to Play Again");
        }
    }

    // Draw panda's reactions
    public void drawPanda(Graphics2D g2) {
        Image currentPanda;
        if (velocityY < 0) {
            currentPanda = pandaJump;
        }

        else if (!onGround && velocityY > 0) {
            currentPanda = pandaFall;
        }

        else if (left || right) {
            currentPanda = pandaRun;
        }

        else {
            currentPanda = pandaIdle;
        }

        if (currentPanda != null) {
            g2.drawImage(currentPanda, pandaX - 7, pandaY, 85, 100, this);
        }
    }

    // Display messages
    public void showMessage(Graphics2D g2, String message) {

        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(150, 230, 600, 110);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 25));

        g2.drawString(message, 185, 290);
    }

    // Keyboard controls
    public void keyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            left = true;
        }

        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            right = true;
        }

        if ((key == KeyEvent.VK_SPACE
                || key == KeyEvent.VK_UP
                || key == KeyEvent.VK_W) && onGround) {

            velocityY = -15;
            onGround = false;
            playSound("jumping.wav");
        }

        if (key == KeyEvent.VK_R && (gameOver || won)) {
            restartGame();
        }
    }

    public void keyReleased(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
            left = false;
        }

        if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
            right = false;
        }
    }

    public void keyTyped(KeyEvent e) {
    }

    // Restart game
    public void restartGame() {

        pandaX = 80;
        pandaY = 420;

        velocityY = 0;

        score = 0;
        cameraX = 0;

        gameOver = false;
        won = false;

        // Remove surprise spikes
        spikes.remove(surpriseSpike1);
        spikes.remove(surpriseSpike2);
        spikes.remove(surpriseSpike3);

        surpriseSpike1Added = false;
        surpriseSpike2Added = false;
        surpriseSpike3Added = false;

        //Restore mushrooms

        coins.clear();

        coins.add(new Rectangle(180, 455, 25, 25));
        coins.add(new Rectangle(390, 365, 25, 25));
        coins.add(new Rectangle(740, 335, 25, 25));
        coins.add(new Rectangle(850, 465, 25, 25));
        coins.add(new Rectangle(1200, 365, 25, 25));
        coins.add(new Rectangle(1550, 305, 25, 25));
        coins.add(new Rectangle(1700, 465, 25, 25));

        left = false;
        right = false;
    }

    // Main method
    public static void main(String[] args) {

        JFrame frame = new JFrame("Jungle Jinx");

        PandaAdventure game = new PandaAdventure();

        frame.add(game);
        frame.pack();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);

        game.requestFocusInWindow();
    }
}