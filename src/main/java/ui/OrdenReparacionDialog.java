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

    private final JTextField txtId = new JTextField(15);
    private final JTextField txtDesc = new JTextField(15);
    private final JComboBox<String> cbEstado = new JComboBox<>(new String[]{"PENDIENTE", "EN_PROCESO", "FINALIZADA"});
    private final JTextField txtFec = new JTextField(15);
    private final JComboBox<Vehiculo> cbVeh = new JComboBox<>();

    public OrdenReparacionDialog(Window w, String t, OrdenReparacion o, ModoDialogo m) {
        super(w, t, ModalityType.APPLICATION_MODAL);
        setSize(550, 450); setLocationRelativeTo(w);
        setLayout(new BorderLayout());

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiTheme.BG_DARK);
        p.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10); g.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); UiTheme.styleTextField(txtDesc); UiTheme.styleTextField(txtFec);
        
        // Cargar vehículos
        try { new VehiculoDAO().listarTodos().forEach(cbVeh::addItem); } catch(Exception e){}

        addF(p,g,0,"ID Orden:", txtId);
        addF(p,g,1,"Descripción:", txtDesc);
        addF(p,g,2,"Estado:", cbEstado);
        addF(p,g,3,"Fecha (yyyy-mm-dd):", txtFec);
        addF(p,g,4,"Vehículo:", cbVeh);

        JPanel bts = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bts.setBackground(UiTheme.BG_DARK);
        JButton btnG = UiTheme.primary("Guardar");
        JButton btnC = UiTheme.neutral("Cancelar");
        bts.add(btnG); bts.add(btnC);

        add(p, BorderLayout.CENTER); add(bts, BorderLayout.SOUTH);

        if(o != null) {
            txtId.setText(""+o.getId()); txtDesc.setText(o.getDescripcion());
            cbEstado.setSelectedItem(o.getEstado()); txtFec.setText(""+o.getFechaEntrada());
            cbVeh.setSelectedItem(o.getVehiculo());
            if(m != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }

        btnC.addActionListener(e -> dispose());
        btnG.addActionListener(e -> {
            try {
                result = new OrdenReparacion(
                    Integer.parseInt(txtId.getText()), 
                    txtDesc.getText(), 
                    (String)cbEstado.getSelectedItem(), 
                    Date.valueOf(txtFec.getText()), 
                    (Vehiculo)cbVeh.getSelectedItem()
                );
                ok = true; dispose();
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Error en datos: " + ex.getMessage()); }
        });
    }

    private void addF(JPanel p, GridBagConstraints g, int r, String s, JComponent c) {
        g.gridy = r; g.gridx = 0; g.weightx = 0.3;
        JLabel l = new JLabel(s); l.setForeground(UiTheme.ACCENT); p.add(l, g);
        g.gridx = 1; g.weightx = 0.7; p.add(c, g);
    }
    public boolean isOk() { return ok; }
    public OrdenReparacion getOrden() { return result; }
}