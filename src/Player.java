import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class Player {
    private int x, y;
    private int width, height;
    private int currentSpriteIndex;
    private BufferedImage[] runSprites;
    private int animationSpeed = 10;
    
    private boolean isJumping = false;
    private float jumpVelocity = 10;
    private final float GRAVITY = 0.23f;
    private final float JUMP_FORCE = -14f;
    private int groundY;

    public Player(int x, int groundY) {
        this.groundY = groundY;
        this.currentSpriteIndex = 0;
        loadSprites();
        
        this.width = (int)(runSprites[0].getWidth() * 0.4);
        this.height = (int)(runSprites[0].getHeight() * 0.4);
        
        this.x = x;
        this.y = groundY - height;
    }

    private void loadSprites() {
        runSprites = new BufferedImage[3];
        runSprites[0] = Assets.pichu1;
        runSprites[1] = Assets.pichu2;
        runSprites[2] = Assets.pichu3;
    }

    public void jump() {
        if (!isJumping) {
            isJumping = true;
            jumpVelocity = JUMP_FORCE;
        }
    }

    public void update(int tickCount) {
        if (isJumping) {
            y += jumpVelocity;
            jumpVelocity += GRAVITY;
            
            if (y >= groundY - height) {
                y = groundY - height;
                isJumping = false;
                jumpVelocity = 0;
            }
        }
        
        if (tickCount % animationSpeed == 0) {
            currentSpriteIndex = (currentSpriteIndex + 1) % 3;
        }
    }

    public void draw(Graphics2D g2d) {
        g2d.drawImage(runSprites[currentSpriteIndex], x, y, width, height, null);
    }

    public Rectangle getBounds() {
        return new Rectangle(x + 10, y + 10, width - 20, height - 10);
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_UP) {
            jump();
        }
    }

    public void keyReleased(KeyEvent e) {
        // Puedes añadir lógica adicional si es necesario
    }
    
    public int getX() {
        return x;
    }

    public int getWidth() {
        return width;
    }
}