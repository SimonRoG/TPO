import java.awt.*;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;

public class BallCanvas extends JPanel {

    private ArrayList<Ball> balls = new ArrayList<>();
    private final AtomicInteger pocketCount = new AtomicInteger();
    private JLabel pocketLabel;

    public void setPocketLabel(JLabel label) {
        this.pocketLabel = label;
    }

    public synchronized void add(Ball b) {
        this.balls.add(b);
    }

    public synchronized void remove(Ball b) {
        this.balls.remove(b);
        int n = pocketCount.incrementAndGet();
        if (pocketLabel != null) SwingUtilities.invokeLater(() -> pocketLabel.setText("In pocket: " + n));
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int r = Ball.POCKET_R;
        g2.setColor(Color.BLACK);
        g2.fillOval(-r, -r, 2 * r, 2 * r);
        g2.fillOval(getWidth() - r, -r, 2 * r, 2 * r);
        g2.fillOval(-r, getHeight() - r, 2 * r, 2 * r);
        g2.fillOval(getWidth() - r, getHeight() - r, 2 * r, 2 * r);
        ArrayList<Ball> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(balls);
        }
        for (int i = 0; i < snapshot.size(); i++) {
            Ball b = snapshot.get(i);
            b.draw(g2);
        }
    }
}
