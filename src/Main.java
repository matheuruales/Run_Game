import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Pichu Run");
        GamePanel gamePanel = new GamePanel();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(gamePanel);
        frame.pack();  // Ajusta al tamaño preferido del panel
        frame.setLocationRelativeTo(null);  // Centra en pantalla
        frame.setVisible(true);

        gamePanel.startGame();
    }
}