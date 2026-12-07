import java.io.Serializable;

public class P_move implements Serializable {
    private static final long serialVersionUID = 1L;

    public int x;
    public int y;
    public String type; // "SHOT", "HIT", "MISS"

    public P_move(int x, int y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }
}