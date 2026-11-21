import javafx.concurrent.Task;
import gp.Gp_values;

public class G_task extends Task<P_move> {
    public G_task() {}

    @Override
    protected P_move call() throws Exception {
        System.out.println("G_task started (SIMULATION MODE)");

        while(!isCancelled()) {
            // Symulujemy puste dane z pada, by sprawdzić czy JavaFX wyrenderuje okno
            Gp_values curr_v = new Gp_values();
            // Inicjalizacja tablic dla pewności
            curr_v.buttons = new boolean[21];
            P_move move = new P_move(curr_v);
            updateValue(move);

            try {
                Thread.sleep(16);
            } catch (InterruptedException ex) {
                if (isCancelled()) {
                    break;
                }
            }
        }
        return null;
    }
}
