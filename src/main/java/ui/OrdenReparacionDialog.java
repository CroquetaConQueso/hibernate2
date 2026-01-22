package ui;

import model.OrdenReparacion;
import model.Vehiculo;
import persistence.VehiculoDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;

public class OrdenReparacionDialog extends JDialog {
    private boolean ok = false;
    private OrdenReparacion result;

    private final JTextField txtId = new JTextField(20);
    private final JTextField txtDesc = new JTextField(20);
    private final JComboBox<String> comboEstado = new JComboBox<>(new String[]{"PENDIENTE", "EN_PROCESO", "FINALIZADA"});
    private final JTextField txtFecha = new JTextField(20);
    private final JComboBox<Vehiculo> comboVehiculo = new JComboBox<>();

    private final JButton btnGuardar = (JButton) UiTheme.primary("Guardar");
    private final JButton btnCancelar = (JButton) UiTheme.neutral("Cancelar");

    public OrdenReparacionDialog(Window owner, String title, OrdenReparacion o, ModoDialogo modo) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setSize(500, 480);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(UiTheme.BG_DARK); // Fondo Dark Mode
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); gbc.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); 
        UiTheme.styleTextField(txtDesc); 
        UiTheme.styleTextField(txtFecha);
        
        // Carga de vehículos
        new VehiculoDAO().listarTodos().forEach(comboVehiculo::addItem);

        // Añadimos campos con etiquetas en color ACCENT para legibilidad
        addFormField(form, gbc, 0, "ID Orden:", txtId);
        addFormField(form, gbc, 1, "Descripción:", txtDesc);
        addFormField(form, gbc, 2, "Estado:", comboEstado);
        addFormField(form, gbc, 3, "Fecha Entrada:", txtFecha);
        addFormField(form, gbc, 4, "Vehículo:", comboVehiculo);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        btns.setBackground(UiTheme.BG_DARK);
        btns.add(btnGuardar); btns.add(btnCancelar);

        add(form, BorderLayout.CENTER); add(btns, BorderLayout.SOUTH);

        if (o != null) {
            txtId.setText(String.valueOf(o.getId()));
            txtDesc.setText(o.getDescripcion());
            comboEstado.setSelectedItem(o.getEstado());
            txtFecha.setText(o.getFechaEntrada().toString());
            comboVehiculo.setSelectedItem(o.getVehiculo());
            if (modo != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> onGuardar());
    }

    private void addFormField(JPanel p, GridBagConstraints c, int row, String lbl, JComponent f) {
        c.gridy = row; c.gridx = 0; 
        JLabel label = new JLabel(lbl);
        label.setForeground(UiTheme.ACCENT); // Texto Cian sobre fondo Negro
        p.add(label, c);
        c.gridx = 1; p.add(f, c);
    }

    private void onGuardar() {
        try {
            // Utilizamos el constructor del modelo OrdenReparacion para asegurar la integridad
            result = new OrdenReparacion(
                Integer.parseInt(txtId.getText().trim()),
                txtDesc.getText().trim(),
                (String) comboEstado.getSelectedItem(),
                Date.valueOf(txtFecha.getText().trim()),
                (Vehiculo) comboVehiculo.getSelectedItem()
            );
            ok = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: Verifique ID (numérico) y Fecha (yyyy-mm-dd).", "Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isOk() { return ok; }
    public OrdenReparacion getOrden() { return result; }
}