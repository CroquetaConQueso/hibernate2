package ui;

import model.Cliente;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;

public class ClienteDialog extends JDialog {
    private boolean ok = false;
    private Cliente res;
    private final JTextField fId = new JTextField(15);
    private final JTextField fNom = new JTextField(15);
    private final JTextField fFec = new JTextField(15);

    public ClienteDialog(Window w, String t, Cliente c, ModoDialogo m) {
        super(w, t, ModalityType.APPLICATION_MODAL);
        setSize(500, 400); setLocationRelativeTo(w);
        setLayout(new BorderLayout());

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiTheme.BG_DARK);
        p.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10); g.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(fId); UiTheme.styleTextField(fNom); UiTheme.styleTextField(fFec);

        addF(p,g,0,"ID:", fId); addF(p,g,1,"Nombre:", fNom); addF(p,g,2,"Alta (yyyy-mm-dd):", fFec);

        JPanel bts = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bts.setBackground(UiTheme.BG_DARK);
        JButton btnG = UiTheme.primary("Guardar");
        JButton btnC = UiTheme.neutral("Cancelar");
        bts.add(btnG); bts.add(btnC);

        add(p, BorderLayout.CENTER); add(bts, BorderLayout.SOUTH);

        if(c != null) {
            fId.setText(""+c.getId()); fNom.setText(c.getNombre()); fFec.setText(""+c.getFechaAlta());
            if(m != ModoDialogo.NUEVO) fId.setEnabled(false);
        }
        if(m == ModoDialogo.VER) {
            fNom.setEditable(false); fFec.setEditable(false); btnG.setVisible(false);
        }

        btnC.addActionListener(e -> dispose());
        btnG.addActionListener(e -> {
            try {
                res = new Cliente(Integer.parseInt(fId.getText()), fNom.getText(), Date.valueOf(fFec.getText()));
                ok = true; dispose();
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Datos erróneos."); }
        });
    }

    private void addF(JPanel p, GridBagConstraints g, int r, String s, JComponent c) {
        g.gridy = r; g.gridx = 0; g.weightx = 0.3;
        JLabel l = new JLabel(s); l.setForeground(UiTheme.ACCENT); p.add(l, g);
        g.gridx = 1; g.weightx = 0.7; p.add(c, g);
    }
    public boolean isOk() { return ok; }
    public Cliente getCliente() { return res; }
}