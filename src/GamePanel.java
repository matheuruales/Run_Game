import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private Timer timer;
    private Player player;
    private Background background;
    private ArrayList<Obstacle> obstacles;
    private Random random;
    private int tickCount;
    private int score;
    private int highScore;
    private boolean gameOver;
    private Font scoreFont;
    
    private int obstacleFrequency = 90;
    private Dimension screenSize;
    private int lastObstacleX = Integer.MAX_VALUE;
    
    private float baseSpeed = 5f;
    private float currentSpeed = baseSpeed;
    private float speedIncreasePerPoint = 0.1f;
    private int lastScore = 0;

    public GamePanel() {
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setPreferredSize(screenSize);
        
        Assets.init();
        player = new Player(screenSize.width/6, (int)(screenSize.height * 0.8));
        background = new Background(screenSize);
        
        this.random = new Random();
        this.obstacles = new ArrayList<>();
        this.score = 0;
        this.highScore = 0;
        this.gameOver = false;
        this.scoreFont = new Font("Arial", Font.BOLD, 24);
        
        setFocusable(true);
        addKeyListener(this);
    }

    public void startGame() {
        timer = new Timer(16, this);
        timer.start();
    }

    private void spawnObstacle() {
        if (tickCount % obstacleFrequency == 0) {
            Obstacle.ObstacleType type = getRandomObstacleType();
            BufferedImage img = getImageForType(type);
            
            int minX = lastObstacleX + type.minDistance;
            int spawnX = Math.max(screenSize.width, minX);
            
            Obstacle newObstacle = new Obstacle(img, spawnX, (int)(screenSize.height * 0.8), (int)currentSpeed, type);
            
            if (!willCollideWithExisting(newObstacle)) {
                obstacles.add(newObstacle);
                lastObstacleX = newObstacle.getRightBound();
                updateObstacleFrequency(type);
            }
        }
    }

    private Obstacle.ObstacleType getRandomObstacleType() {
        double rand = random.nextDouble();
        if (rand < 0.5) return Obstacle.ObstacleType.BUSH;
        if (rand < 0.8) return Obstacle.ObstacleType.LOG;
        return Obstacle.ObstacleType.ROCK;
    }

    private BufferedImage getImageForType(Obstacle.ObstacleType type) {
        return switch(type) {
            case ROCK -> Assets.rockImage;
            case LOG -> Assets.logImage;
            case BUSH -> Assets.bushImage;
        };
    }

    private boolean willCollideWithExisting(Obstacle newObstacle) {
        for (Obstacle existing : obstacles) {
            int requiredDistance = (newObstacle.getType().minDistance + existing.getType().minDistance) / 2;
            if (newObstacle.getX() - existing.getRightBound() < requiredDistance) {
                return true;
            }
        }
        return false;
    }

    private void updateObstacleFrequency(Obstacle.ObstacleType type) {
        obstacleFrequency = switch(type) {
            case ROCK -> (int)(120 * (5/currentSpeed));
            case LOG -> 90;
            case BUSH -> 60;
        };
    }

    private void updateObstacles() {
        for (int i = 0; i < obstacles.size(); i++) {
            Obstacle obstacle = obstacles.get(i);
            obstacle.update();
            
            if (obstacle.getBounds().intersects(player.getBounds())) {
                gameOver = true;
                return;
            }
            
            if (!obstacle.isPassed() && player.getX() > obstacle.getRightBound()) {
                obstacle.setPassed(true);
                score++;
                highScore = Math.max(score, highScore);
                updateGameSpeed();
            }
            
            if (obstacle.isOffScreen()) {
                obstacles.remove(i);
                i--;
            }
        }
    }

    private void updateGameSpeed() {
        if (score > lastScore) {
            currentSpeed = baseSpeed + (score * speedIncreasePerPoint);
            lastScore = score;
            
            for (Obstacle o : obstacles) {
                o.setSpeed((int)currentSpeed);
            }
            
            background.setSpeed((int)currentSpeed);
        }
    }

    private void resetGame() {
        player = new Player(screenSize.width/6, (int)(screenSize.height * 0.8));
        obstacles.clear();
        score = 0;
        lastScore = 0;
        currentSpeed = baseSpeed;
        gameOver = false;
        tickCount = 0;
        lastObstacleX = Integer.MAX_VALUE;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        background.draw(g2d);
        
        // Dibujar suelo
        g2d.setColor(new Color(100, 65, 43));
        g2d.fillRect(0, (int)(screenSize.height * 0.8), screenSize.width, screenSize.height);
        
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2d);
        }
        
        player.draw(g2d);
        
        g2d.setFont(scoreFont);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Puntaje: " + score, 20, 30);
        g2d.drawString("Récord: " + highScore, 20, 60);
        g2d.drawString(String.format("Velocidad: %.1f", currentSpeed), 20, 90);
        
        if (gameOver) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 48));
            
            String gameOverText = "GAME OVER";
            g2d.drawString(gameOverText, 
                getWidth()/2 - g2d.getFontMetrics().stringWidth(gameOverText)/2, 
                getHeight()/2 - 50);
            
            g2d.setFont(new Font("Arial", Font.PLAIN, 24));
            String restartText = "Presiona ESPACIO o R para reiniciar";
            g2d.drawString(restartText, 
                getWidth()/2 - g2d.getFontMetrics().stringWidth(restartText)/2, 
                getHeight()/2 + 20);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            tickCount++;
            background.update();
            player.update(tickCount);
            spawnObstacle();
            updateObstacles();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        player.keyPressed(e);
        if (gameOver && (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_R)) {
            resetGame();
        }
    }

    @Override 
    public void keyReleased(KeyEvent e) {
        player.keyReleased(e);
    }

    @Override 
    public void keyTyped(KeyEvent e) {}
}