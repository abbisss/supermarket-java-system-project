import javax.swing.*;
import java.awt.*;

public class WindowHelper {
    public static Dimension lastSize = new Dimension(800, 600); // default size

    public static void apply(JFrame frame) {
        // Set frame to last size
        frame.setSize(lastSize);

        // Optional: center on screen
        frame.setLocationRelativeTo(null);

        // Update lastSize when user resizes
        frame.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                lastSize = frame.getSize();
            }
        });
    }
}
