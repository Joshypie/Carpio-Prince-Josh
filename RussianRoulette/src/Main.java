import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Media media = new Media();
            media.loadAll();
            media.startHum();           

            GameLogic logic = new GameLogic(media);
            GameWindow window = new GameWindow(media.getView(), logic);
            window.open();

            logic.showMenu();
        });
    }
}
