package GUI.Board.Support;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

public class PieceSprites {


    static final int rows = 2;
    static final int cols = 6;
    InputStream is = getClass().getResourceAsStream("/GUI/Board/Support/Pieces.png");

    private final BufferedImage[] sprites;


    /**
     * Constructor for PieceSprites
     * @throws Exception error loading file
     */
    public PieceSprites() throws Exception {
        // init our sprites
        sprites = new BufferedImage[rows*cols];
        // Loading file
        this.load();
    }

    /**
     * Load sprites given in the spriteFile
     * @throws Exception error loading file
     */
     void load() throws Exception {
        // Load image
        BufferedImage sprite = ImageIO.read(is);
        // Computing the width and the height of each piece in the sprite
        int width = sprite.getWidth() / cols;
        int height = sprite.getHeight() / rows;
        // Inserting the images into our buffered image array
        int index = 0;
        // For each item load the subimage into our buffered image array
        for (int y = 0; y < rows; y++)
            for (int x = 0; x < cols; x++)
                this.sprites[index++] = sprite.getSubimage(x*width, y*height, width, height);
    }

    public BufferedImage getPiece(int index){
        return this.sprites[index];
    }

}
