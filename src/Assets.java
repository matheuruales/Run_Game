import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Assets {
    public static BufferedImage background;
    public static BufferedImage pichu1, pichu2, pichu3;
    public static BufferedImage rockImage, logImage, bushImage;

    public static void init() {
        try {
            background = load("/res/background.png");
            pichu1 = load("/res/pichu1.png");
            pichu2 = load("/res/pichu2.png");
            pichu3 = load("/res/pichu3.png");

            rockImage = load("/res/rock.png");
            logImage = load("/res/log.png");
            bushImage = load("/res/bush.png");
        } catch (IOException e) {
            System.err.println("❌ Error cargando imágenes: " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("❌ No se encontró una imagen. Revisa las rutas.");
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static BufferedImage load(String path) throws IOException {
        var url = Assets.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("Archivo no encontrado: " + path);
        }
        return ImageIO.read(url);
    }
}