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
    
    private final JTextField txtId = new JTextField(15);
    private final JTextField txtMat = new JTextField(15);
    private final JTextField txtMod = new JTextField(15);
    private final JTextField txtFec = new JTextField(15);
    private final JComboBox<Cliente> cbCli = new JComboBox<>();

    public VehiculoDialog(Window w, String t, Vehiculo v, ModoDialogo m) {
        super(w, t, ModalityType.APPLICATION_MODAL);
        setSize(550, 450); setLocationRelativeTo(w);
        setLayout(new BorderLayout());

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiTheme.BG_DARK);
        p.setBorder(new EmptyBorder(20, 40, 20, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10); g.fill = GridBagConstraints.HORIZONTAL;

        UiTheme.styleTextField(txtId); UiTheme.styleTextField(txtMat);
        UiTheme.styleTextField(txtMod); UiTheme.styleTextField(txtFec);

        // Cargar clientes
        try { new ClienteDAO().listarTodos().forEach(cbCli::addItem); } catch(Exception e){}

        addF(p,g,0,"ID Vehículo:", txtId);
        addF(p,g,1,"Matrícula:", txtMat);
        addF(p,g,2,"Marca/Modelo:", txtMod);
        addF(p,g,3,"Fecha (yyyy-mm-dd):", txtFec);
        addF(p,g,4,"Dueño:", cbCli);

        JPanel bts = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bts.setBackground(UiTheme.BG_DARK);
        JButton btnG = UiTheme.primary("Guardar");
        JButton btnC = UiTheme.neutral("Cancelar");
        bts.add(btnG); bts.add(btnC);

        add(p, BorderLayout.CENTER); add(bts, BorderLayout.SOUTH);

        if(v != null) {
            txtId.setText(""+v.getId()); txtMat.setText(v.getMatricula());
            txtMod.setText(v.getMarcaModelo()); txtFec.setText(""+v.getFechaCompra());
            cbCli.setSelectedItem(v.getCliente());
            if(m != ModoDialogo.NUEVO) txtId.setEnabled(false);
        }
        if(m == ModoDialogo.VER) {
            txtMat.setEditable(false); txtMod.setEditable(false); txtFec.setEditable(false);
            cbCli.setEnabled(false); btnG.setVisible(false);
        }

        btnC.addActionListener(e -> dispose());
        btnG.addActionListener(e -> {
            try {
                result = new Vehiculo(Integer.parseInt(txtId.getText()), txtMat.getText(), txtMod.getText(), Date.valueOf(txtFec.getText()), (Cliente)cbCli.getSelectedItem());
                ok = true; dispose();
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Datos inválidos: " + ex.getMessage()); }
        });
    }

    private void addF(JPanel p, GridBagConstraints g, int r, String s, JComponent c) {
        g.gridy = r; g.gridx = 0; g.weightx = 0.3;
        JLabel l = new JLabel(s); l.setForeground(UiTheme.ACCENT); p.add(l, g);
        g.gridx = 1; g.weightx = 0.7; p.add(c, g);
    }
    public boolean isOk() { return ok; }
    public Vehiculo getVehiculo() { return result; }
}