// Game_service.java
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class Game_service extends Service<P_move> {
    @Override
    protected Task<P_move> createTask() {
        return new G_task();
    }
}
