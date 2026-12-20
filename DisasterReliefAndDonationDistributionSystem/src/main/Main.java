package main;
import javax.swing.SwingUtilities;
import ui.ReliefManagementGUI;

public class Main {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
            new ReliefManagementGUI();
        });

	}

}
