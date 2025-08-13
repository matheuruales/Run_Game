import java.awt.*;
import java.awt.image.BufferedImage;

public class Background {
    private BufferedImage image;
    private int x1, x2;
    private int speed;
    private Dimension screenSize;

    public Background(Dimension screenSize) {
        this.screenSize = screenSize;
        image = Assets.background;
        
        double scaleFactor = (double)screenSize.height / image.getHeight();
        int newWidth = (int)(image.getWidth() * scaleFactor);
        int newHeight = screenSize.height;
        image = resizeImage(image, newWidth, newHeight);
        
        x1 = 0;
        x2 = image.getWidth();
        this.speed = 5;
    }

    private BufferedImage resizeImage(BufferedImage original, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, original.getType());
        Graphics2D g = resized.createGraphics();
        g.drawImage(original, 0, 0, width, height, null);
        g.dispose();
        return resized;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public void update() {
        x1 -= speed;
        x2 -= speed;

        if (x1 + image.getWidth() <= 0) x1 = x2 + image.getWidth();
        if (x2 + image.getWidth() <= 0) x2 = x1 + image.getWidth();
    }

    public void draw(Graphics2D g2d) {
        g2d.drawImage(image, x1, 0, null);
        g2d.drawImage(image, x2, 0, null);
    }
}