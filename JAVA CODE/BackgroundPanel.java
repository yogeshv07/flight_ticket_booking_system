package flight;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {
    private Image backgroundImage;
    private boolean stretch;

    public BackgroundPanel(String imagePath, boolean stretch) {
        this.stretch = stretch;
        ImageIcon icon = new ImageIcon(imagePath);
        backgroundImage = icon.getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            if (stretch) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.drawImage(backgroundImage, 0, 0, this);
            }
        }
    }
}
