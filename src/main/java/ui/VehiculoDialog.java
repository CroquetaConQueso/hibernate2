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
    private final JTextField txtId = new JTextField(20), txtMat = new JTextField(20), txtMod = new JTextField(20), txtFec = new JTextField(20);

    public VehiculoDialog(Window owner, String title, Vehiculo v, ModoDialogo modo) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(500, 450); setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(UiTheme.BG_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); gbc.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); UiTheme.styleTextField(txtMat); 
        UiTheme.styleTextField(txtMod); UiTheme.styleTextField(txtFec);

        new ClienteDAO().listarTodos().forEach(comboCliente::addItem);

        addFormField(form, gbc, 0, "ID Vehículo:", txtId);
        addFormField(form, gbc, 1, "Matrícula:", txtMat);
        addFormField(form, gbc, 2, "Marca/Modelo:", txtMod);
        addFormField(form, gbc, 3, "Fecha Compra:", txtFec);
        addFormField(form, gbc, 4, "Propietario:", comboCliente);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        btns.setBackground(UiTheme.BG_DARK);
        JButton btnG = (JButton) UiTheme.primary("Guardar");
        JButton btnC = (JButton) UiTheme.neutral("Cancelar");
        btns.add(btnG); btns.add(btnC);

        add(form, BorderLayout.CENTER); add(btns, BorderLayout.SOUTH);

        if (v != null) {
            txtId.setText(String.valueOf(v.getId()));
            txtMat.setText(v.getMatricula());
            txtMod.setText(v.getMarcaModelo());
            txtFec.setText(v.getFechaCompra().toString());
            comboCliente.setSelectedItem(v.getCliente());
            if (modo != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }

        btnC.addActionListener(e -> dispose());
        btnG.addActionListener(e -> {
            try {
                result = new Vehiculo(Integer.parseInt(txtId.getText().trim()), txtMat.getText().trim(), txtMod.getText().trim(), Date.valueOf(txtFec.getText().trim()), (Cliente) comboCliente.getSelectedItem());
                ok = true; dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Datos inválidos."); }
        });
    }

    private void addFormField(JPanel p, GridBagConstraints c, int row, String lbl, JComponent f) {
        c.gridy = row; c.gridx = 0; 
        JLabel label = new JLabel(lbl); label.setForeground(UiTheme.ACCENT);
        p.add(label, c);
        c.gridx = 1; p.add(f, c);
    }

    public boolean isOk() { return ok; }
    public Vehiculo getVehiculo() { return result; }
}