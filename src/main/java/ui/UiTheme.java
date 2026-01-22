package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiTheme {
    private UiTheme() {}

    // Paleta Carbon Dark (Contraste Premium)
    public static final Color BG_DARK    = new Color(18, 18, 18);  // Fondo principal
    public static final Color SURFACE    = new Color(30, 30, 30);  // Tarjetas y Tablas
    public static final Color TEXT_MAIN  = new Color(224, 224, 224); // Texto nítido
    public static final Color ACCENT     = new Color(3, 218, 198);   // Teal (Cian) para acciones
    public static final Color BORDER     = new Color(50, 50, 50);    // Bordes discretos
    public static final Color DANGER     = new Color(207, 102, 121); // Rosa/Rojo suave para alertas

    public static void install() {
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception ignored) {}
        
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("Label.foreground", TEXT_MAIN);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT_MAIN);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", Color.BLACK);
        
        UIManager.put("TabbedPane.background", SURFACE);
        UIManager.put("TabbedPane.foreground", TEXT_MAIN);
        UIManager.put("TabbedPane.selected", ACCENT);
    }

    public static void styleTextField(JTextField f) {
        f.setBackground(SURFACE);
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    public static void centerTableCells(JTable t) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            if (t.getColumnClass(i) != Boolean.class) t.getColumnModel().getColumn(i).setCellRenderer(r);
        }
    }

    public static void forceTableHeaderStyle(JTable t) {
        JTableHeader h = t.getTableHeader();
        h.setBackground(Color.BLACK);
        h.setForeground(ACCENT);
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    // Botones con estilo moderno y contraste claro
    public static Component primary(String t) { return createBtn(t, ACCENT, Color.BLACK); }
    public static Component danger(String t) { return createBtn(t, DANGER, Color.BLACK); }
    public static Component neutral(String t) { return createBtn(t, BORDER, TEXT_MAIN); }

    private static JButton createBtn(String t, Color bg, Color fg) {
        JButton b = new JButton(t);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return b;
    }
}