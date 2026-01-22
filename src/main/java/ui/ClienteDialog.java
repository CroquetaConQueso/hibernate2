package ui;

import model.Cliente;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;

public class ClienteDialog extends JDialog {
    private boolean ok = false;
    private Cliente result;

    private final JTextField txtId = new JTextField(20);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtFecha = new JTextField(20);

    public ClienteDialog(Window owner, String title, Cliente c, ModoDialogo modo) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(450, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 20));
        form.setBorder(new EmptyBorder(30, 30, 30, 30));
        form.setBackground(UiTheme.BG_DARK);

        UiTheme.styleTextField(txtId); 
        UiTheme.styleTextField(txtNombre); 
        UiTheme.styleTextField(txtFecha);

        JLabel l1 = new JLabel("ID Cliente:"); l1.setForeground(UiTheme.ACCENT);
        JLabel l2 = new JLabel("Nombre Completo:"); l2.setForeground(UiTheme.ACCENT);
        JLabel l3 = new JLabel("Fecha Alta (yyyy-mm-dd):"); l3.setForeground(UiTheme.ACCENT);

        form.add(l1); form.add(txtId);
        form.add(l2); form.add(txtNombre);
        form.add(l3); form.add(txtFecha);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        btns.setBackground(UiTheme.BG_DARK);
        
        JButton btnG = (JButton) UiTheme.primary("Guardar");
        JButton btnC = (JButton) UiTheme.neutral("Cancelar");
        btns.add(btnG); btns.add(btnC);

        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        if (c != null) {
            txtId.setText(String.valueOf(c.getId()));
            txtNombre.setText(c.getNombre());
            txtFecha.setText(c.getFechaAlta().toString());
            if (modo != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }

        btnC.addActionListener(e -> dispose());
        btnG.addActionListener(e -> {
            try {
                result = new Cliente(Integer.parseInt(txtId.getText().trim()), txtNombre.getText().trim(), Date.valueOf(txtFecha.getText().trim()));
                ok = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Datos inválidos. Formato fecha: yyyy-mm-dd", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public boolean isOk() { return ok; }
    public Cliente getCliente() { return result; }
}