import java.util.concurrent.ThreadLocalRandom;
import java.awt.Point;
import java.awt.Rectangle;


public class GameLogic {

    static final int START_MS = 5600;
    static final int IDLE_MS = 3070;
    static final int AIM_MS = 3600;
    static final int EMPTY_MS = 3050;
    static final int DEATH_MS = 6210;
    static final int STATIC_MS = 1000;

    static final Rectangle PLAY_BOX   = new Rectangle(150, 145, 320, 100);
    static final Rectangle P1_BOX     = new Rectangle(205, 300, 224, 245);
    static final Rectangle P2_BOX     = new Rectangle(458, 300, 224, 245);
    static final Rectangle RANDOM_BOX = new Rectangle(705, 300, 157, 245);

    enum State { MENU, SELECT, BUSY, IDLE, WIN }

    private final Media media;

    private State state = State.BUSY;
    private int currentPlayer;
    private int bulletChamber;
    private int pullIndex;

    public GameLogic(Media media) {
        this.media = media;
    }

    public void onSpace() {
        if (state == State.MENU) {
            showSelect();
        } else if (state == State.IDLE) {
            state = State.BUSY;
            pullTrigger();
        } else if (state == State.WIN) {
            media.play("static", 0, STATIC_MS, () -> {
            showMenu();
            });
        }
    }

    public void onRestart() {
        if (state == State.WIN) showMenu();
    }

    public void showMenu() {
        state = State.MENU;
        media.showImage("menu");
    }

    private void showSelect() {
        state = State.BUSY;
        media.play("static", 0, STATIC_MS, () -> {
        state = State.SELECT;
        media.showImage("select");
        });
    }

    public void onClick(Point p) {
    if (state == State.MENU) {
        if (PLAY_BOX.contains(p)) showSelect();
    } else if (state == State.SELECT) {
        if (P1_BOX.contains(p)) startGame(1);
        else if (P2_BOX.contains(p)) startGame(2);
        else if (RANDOM_BOX.contains(p)) startGame(ThreadLocalRandom.current().nextInt(2) + 1);
    }
}
    public boolean isClickable(Point p) {
        if (state == State.MENU) return PLAY_BOX.contains(p);
        if (state == State.SELECT) {
        return P1_BOX.contains(p) || P2_BOX.contains(p) || RANDOM_BOX.contains(p);
        }
        return false;
}
    public void startGame(int firstPlayer) {
        state = State.BUSY;
        bulletChamber = ThreadLocalRandom.current().nextInt(6);
        pullIndex = 0;
        currentPlayer = firstPlayer;
        

    media.play("static", 0, STATIC_MS, () ->
        media.play("start", currentPlayer, START_MS, this::idle));
    }


    private void idle() {
        state = State.IDLE;
        media.play("idle", currentPlayer, IDLE_MS, this::idle);
    }

    private void pullTrigger() {
        boolean fires = (pullIndex == bulletChamber);
        pullIndex++;

        media.play("gungive_aim", currentPlayer, AIM_MS, () -> {
            if (fires) {
                die();
                System.out.println("Total pulls: " + pullIndex);
            } else {
                empty();
                System.out.println("pulls: " + pullIndex);
            }
        });
    }

    private void empty() {
        media.play("empty", currentPlayer, EMPTY_MS, () ->
            media.play("static", 0, STATIC_MS, () -> {
                currentPlayer = (currentPlayer == 1) ? 2 : 1;
                idle();
            }));
    }

    private void die() {
        int winner = (currentPlayer == 1) ? 2 : 1;
        media.play("death", currentPlayer, DEATH_MS, () ->
            media.play("static", 0, STATIC_MS, () -> showWinner(winner)));
    }

    private void showWinner(int winner) {
        state = State.WIN;
        media.showImage("win" + winner);
    }
}
