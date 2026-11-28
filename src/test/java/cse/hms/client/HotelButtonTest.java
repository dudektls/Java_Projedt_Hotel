package cse.hms.client;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class HotelButtonTest {
    @Test
    void buttonKeepsDarkBackgroundAndLightTextWithSystemLookAndFeel() throws Exception {
        AtomicInteger background = new AtomicInteger();
        AtomicInteger lightPixels = new AtomicInteger();
        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception error) {
                throw new AssertionError(error);
            }
            HotelApp.SolidButton button = new HotelApp.SolidButton("고객");
            button.setBackground(new Color(24, 35, 57));
            button.setForeground(Color.WHITE);
            button.setSize(180, 44);
            BufferedImage image = new BufferedImage(180, 44, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            button.paint(graphics);
            graphics.dispose();
            background.set(image.getRGB(8, 8) & 0xffffff);
            for (int y = 8; y < 36; y++) {
                for (int x = 50; x < 130; x++) {
                    Color pixel = new Color(image.getRGB(x, y));
                    if (pixel.getRed() > 190 && pixel.getGreen() > 190
                            && pixel.getBlue() > 190) lightPixels.incrementAndGet();
                }
            }
        });
        assertEquals(new Color(24, 35, 57).getRGB() & 0xffffff, background.get());
        assertTrue(lightPixels.get() > 10, "버튼 글자가 밝게 표시되어야 합니다.");
    }
}
