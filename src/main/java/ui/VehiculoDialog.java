package ui;

import model.Vehiculo;
import model.Cliente;
import persistence.ClienteDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;

public class VehiculoDialog extends JDialog {
    private boolean ok = false;
    private Vehiculo result;
    private final JComboBox<Cliente> comboCliente = new JComboBox<>();

    private final JTextField txtId = new JTextField(20);
    private final JTextField txtMatricula = new JTextField(20);
    private final JTextField txtModelo = new JTextField(20);
    private final JTextField txtFecha = new JTextField(20);

    private final JButton btnGuardar = (JButton) UiTheme.primary("Guardar");
    private final JButton btnCancelar = (JButton) UiTheme.neutral("Cancelar");

    public VehiculoDialog(Window owner, String title, Vehiculo v, ModoDialogo modo) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(500, 450);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(UiTheme.PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); gbc.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); UiTheme.styleTextField(txtMatricula); 
        UiTheme.styleTextField(txtModelo); UiTheme.styleTextField(txtFecha);

        // Carga de clientes para el selector
        new ClienteDAO().listarTodos().forEach(comboCliente::addItem);

        addFormField(form, gbc, 0, "ID Vehículo:", txtId);
        addFormField(form, gbc, 1, "Matrícula (1234-BBB):", txtMatricula);
        addFormField(form, gbc, 2, "Marca/Modelo:", txtModelo);
        addFormField(form, gbc, 3, "Fecha Compra:", txtFecha);
        addFormField(form, gbc, 4, "Dueño:", comboCliente);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btns.setBackground(UiTheme.PANEL);
        btns.add(btnGuardar); btns.add(btnCancelar);

        add(form, BorderLayout.CENTER); add(btns, BorderLayout.SOUTH);

        if (v != null) {
            txtId.setText(String.valueOf(v.getId()));
            txtMatricula.setText(v.getMatricula());
            txtModelo.setText(v.getMarcaModelo());
            txtFecha.setText(v.getFechaCompra().toString());
            comboCliente.setSelectedItem(v.getCliente());
            if (modo != ModoDialogo.NUEVO) txtId.setEnabled(false);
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
            result = new Vehiculo(
                Integer.parseInt(txtId.getText().trim()),
                txtMatricula.getText().trim().toUpperCase(),
                txtModelo.getText().trim(),
                Date.valueOf(txtFecha.getText().trim()),
                (Cliente) comboCliente.getSelectedItem()
            );
            ok = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de formato. Revise Matrícula e ID.");
        }
    }

    public boolean isOk() { return ok; }
    public Vehiculo getVehiculo() { return result; }
}