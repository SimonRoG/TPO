import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

class Ball {

    private Component canvas;
    private static final int XSIZE = 20;
    private static final int YSIZE = 20;
    private int x = 0;
    private int y = 0;
    private int dx = 2;
    private int dy = 2;
    private Color color;

    static final int POCKET_R = 25;

    public Ball(Component c) {
        this(c, Color.darkGray);
    }

    public Ball(Component c, Color color) {
        this.canvas = c;
        this.color = color;
        if (Math.random() < 0.5) {
            x = new Random().nextInt(this.canvas.getWidth());
            y = 0;
        } else {
            x = 0;
            y = new Random().nextInt(this.canvas.getHeight());
        }
    }

    public Ball(Component c, Color color, int x, int y, int dx, int dy) {
        this.canvas = c;
        this.color = color;
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x, y, XSIZE, YSIZE));
    }

    public boolean move() {
        x += dx;
        y += dy;
        int cx = x + XSIZE / 2,
            cy = y + YSIZE / 2;
        int w = this.canvas.getWidth(),
            h = this.canvas.getHeight();
        if (dist(cx, cy, 0, 0) < POCKET_R || dist(cx, cy, w, 0) < POCKET_R || dist(cx, cy, 0, h) < POCKET_R || dist(cx, cy, w, h) < POCKET_R) {
            return false;
        }
        if (x < 0) {
            x = 0;
            dx = -dx;
        }
        if (x + XSIZE >= this.canvas.getWidth()) {
            x = this.canvas.getWidth() - XSIZE;
            dx = -dx;
        }
        if (y < 0) {
            y = 0;
            dy = -dy;
        }
        if (y + YSIZE >= this.canvas.getHeight()) {
            y = this.canvas.getHeight() - YSIZE;
            dy = -dy;
        }
        this.canvas.repaint();
        return true;
    }

    private static double dist(int x1, int y1, int x2, int y2) {
        int a = x1 - x2,
            b = y1 - y2;
        return Math.sqrt(a * a + b * b);
    }
}
