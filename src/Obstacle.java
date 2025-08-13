import java.awt.*;
import java.awt.image.BufferedImage;

public class Obstacle {
    public enum ObstacleType {
        ROCK(0.5, 0.5, 0, -15, 0.75, 400),
        LOG(0.5, 0.5, 30, 10, 0.85, 300),
        BUSH(0.6, 0.5, -20, 25, 0.90, 200);

        public final double widthFactor;
        public final double heightFactor;
        public final int offsetX;
        public final int offsetY;
        public final double heightRatio;
        public final int minDistance;

        ObstacleType(double w, double h, int ox, int oy, double hr, int dist) {
            this.widthFactor = w;
            this.heightFactor = h;
            this.offsetX = ox;
            this.offsetY = oy;
            this.heightRatio = hr;
            this.minDistance = dist;
        }
    }

    private BufferedImage image;
    private int x, y;
    private int width, height;
    private int speed;
    private boolean passed;
    private ObstacleType type;

    public Obstacle(BufferedImage image, int x, int y, int speed, ObstacleType type) {
        this.image = image;
        this.speed = speed;
        this.type = type;
        this.passed = false;
        
        this.width = (int)(image.getWidth() * type.widthFactor);
        this.height = (int)(image.getHeight() * type.heightFactor);
        this.x = x + type.offsetX;
        this.y = y - height + type.offsetY;
    }

    public void update() {
        x -= speed;
    }

    public void draw(Graphics2D g2d) {
        g2d.drawImage(image, x, y, width, height, null);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isOffScreen() {
        return x + width < 0;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public int getX() {
        return x;
    }

    public int getWidth() {
        return width;
    }

    public int getRightBound() {
        return x + width;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }
    
    public ObstacleType getType() {
    return type;
    }
}