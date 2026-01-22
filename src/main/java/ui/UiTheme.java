package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiTheme {
    private UiTheme() {}

    // Paleta Carbon High-Contrast
    public static final Color BG_DARK    = new Color(15, 15, 15);     // Fondo negro mate
    public static final Color SURFACE    = new Color(30, 30, 30);     // Gris oscuro para paneles
    public static final Color TEXT_MAIN  = new Color(240, 240, 240);  // Blanco brillante
    public static final Color ACCENT     = new Color(0, 255, 204);    // Cian Neón (Focos/Bordes)
    public static final Color DANGER     = new Color(255, 60, 60);    // Rojo Intenso
    public static final Color NEUTRAL    = new Color(255, 255, 0);    // Amarillo Neón

    public static void install() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
        
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("Label.foreground", TEXT_MAIN);
        UIManager.put("Label.font", new Font("Segoe UI", Font.BOLD, 12));
        
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT_MAIN);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", Color.BLACK);
        UIManager.put("Table.gridColor", Color.GRAY);
        
        UIManager.put("CheckBox.background", BG_DARK);
        UIManager.put("CheckBox.foreground", ACCENT);
        UIManager.put("CheckBox.focus", ACCENT);
        
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT_MAIN);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.BLACK);
        
        UIManager.put("TabbedPane.background", SURFACE);
        UIManager.put("TabbedPane.foreground", TEXT_MAIN);
        UIManager.put("TabbedPane.selected", ACCENT);
        
        UIManager.put("OptionPane.background", BG_DARK);
        UIManager.put("OptionPane.messageForeground", TEXT_MAIN);
    }

    public static void styleTextField(JTextField f) {
        f.setBackground(new Color(45, 45, 45));
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("Consolas", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    public static void centerTableCells(JTable t) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            if (t.getColumnClass(i) != Boolean.class) {
                t.getColumnModel().getColumn(i).setCellRenderer(r);
            }
        }
    }

    public static void forceTableHeaderStyle(JTable t) {
        JTableHeader h = t.getTableHeader();
        h.setBackground(Color.BLACK);
        h.setForeground(ACCENT);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
    }

    // Botones con texto forzado a Negro/Blanco para contraste absoluto
    public static JButton primary(String t) { return createBtn(t, ACCENT, Color.BLACK); }
    public static JButton danger(String t) { return createBtn(t, DANGER, Color.WHITE); }
    public static JButton neutral(String t) { return createBtn(t, NEUTRAL, Color.BLACK); }

    private static JButton createBtn(String t, Color bg, Color fg) {
        JButton b = new JButton(t);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}