import Controller.VendaController;
import View.TelaLogin;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            TelaLogin login = new TelaLogin(new VendaController());
            login.setVisible(true);
        });
    }
}