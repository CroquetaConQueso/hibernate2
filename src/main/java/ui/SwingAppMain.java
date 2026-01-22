package ui;

import javax.swing.SwingUtilities;

public class SwingAppMain {
    public static void main(String[] args) {
        // Instalación del LookAndFeel y Temas de NovaGest
        UiTheme.install();
        
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}