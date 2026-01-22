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

    private final JButton btnGuardar = (JButton) UiTheme.primary("Guardar");
    private final JButton btnCancelar = (JButton) UiTheme.neutral("Cancelar");

    public ClienteDialog(Window owner, String title, Cliente c, ModoDialogo modo) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(450, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(UiTheme.PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); gbc.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); UiTheme.styleTextField(txtNombre); UiTheme.styleTextField(txtFecha);

        addFormField(form, gbc, 0, "ID Cliente:", txtId);
        addFormField(form, gbc, 1, "Nombre:", txtNombre);
        addFormField(form, gbc, 2, "Fecha Alta (yyyy-mm-dd):", txtFecha);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btns.setBackground(UiTheme.PANEL);
        btns.add(btnGuardar); btns.add(btnCancelar);

        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        if (c != null) {
            txtId.setText(String.valueOf(c.getId()));
            txtNombre.setText(c.getNombre());
            txtFecha.setText(c.getFechaAlta().toString());
            if (modo != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }

        if (modo == ModoDialogo.VER) {
            txtNombre.setEditable(false); txtFecha.setEditable(false);
            btnGuardar.setVisible(false);
        }

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> onGuardar());
    }

    private void addFormField(JPanel p, GridBagConstraints c, int row, String lbl, JComponent f) {
        c.gridy = row; c.gridx = 0; p.add(new JLabel(lbl), c);
        c.gridx = 1; p.add(f, c);
    }

    private void onGuardar() {
        try {
            result = new Cliente(
                Integer.parseInt(txtId.getText().trim()),
                txtNombre.getText().trim(),
                Date.valueOf(txtFecha.getText().trim())
            );
            ok = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: Verifique el formato de ID (número) y Fecha (yyyy-mm-dd).");
        }
    }

    public boolean isOk() { return ok; }
    public Cliente getCliente() { return result; }
}