import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.KeyStroke;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/** The window: 1080x810 footage layer, CRT overlay on top, and key bindings. */
public class GameWindow {

    static final int W = 1080, H = 810;

    private final JFrame frame = new JFrame("Russian Roulette");

    public GameWindow(JLabel footage, GameLogic logic) {
        JLayeredPane layers = new JLayeredPane();
        layers.setPreferredSize(new Dimension(W, H));
        layers.addMouseListener(new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) { logic.onClick(e.getPoint()); }
    });
        layers.addMouseMotionListener(new MouseMotionAdapter() {
        @Override
    public void mouseMoved(MouseEvent e) {
        layers.setCursor(logic.isClickable(e.getPoint())
            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            : Cursor.getDefaultCursor());
    }
});

        footage.setBounds(0, 0, W, H);

        JLabel crt = new JLabel(new ImageIcon(Media.ASSETS + "crt_overlay.png"));
        crt.setBounds(0, 0, W, H);

        layers.add(footage, JLayeredPane.DEFAULT_LAYER);
        layers.add(crt, JLayeredPane.PALETTE_LAYER);   // always on top

        frame.add(layers);
        frame.setResizable(false);
        frame.pack();                                   // content area = 1080x810
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setupKeys(logic);
    }

    public void open() {
        frame.setVisible(true);
    }

    private void setupKeys(GameLogic logic) {
        JComponent root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "space");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");

        root.getActionMap().put("space", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { logic.onSpace(); }
        });
        root.getActionMap().put("restart", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { logic.onRestart(); }
        });
    }
}
