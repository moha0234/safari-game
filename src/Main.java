import controller.MenuController;
import javax.swing.SwingUtilities;
import model.GameModel;
import view.MenuView;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameModel gameModel = new GameModel();
            MenuView menuView = new MenuView();
            MenuController menuController = new MenuController(menuView, gameModel);
            menuView.setVisible(true);
            
        });
    }
} 
