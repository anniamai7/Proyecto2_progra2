/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import controlador.operacionControlador;
import java.util.List;
import modelo.Cuenta;
import java.math.BigDecimal;
/**
 *
 * @author UTN
 */
public class FrmPrincipal extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmPrincipal.class.getName());
    private final operacionControlador controlador = new controlador.operacionControlador();
    private javax.swing.table.DefaultTableModel modeloSolicitudes;
    /**
     * Creates new form FrmPrincipal
     */
    public FrmPrincipal() {
        initComponents();
        setLocationRelativeTo(null);
        inicializarModuloOperaciones();
    }
    
        private BigDecimal validarYLeerMonto() {
        BigDecimal monto;
        try {
            monto = new java.math.BigDecimal(txtMonto.getText().trim());
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.");
            return null;
        }
        if (monto.compareTo(java.math.BigDecimal.ZERO) <= 0 || monto.scale() > 2) {
            javax.swing.JOptionPane.showMessageDialog(this, "Monto inválido (debe ser mayor a 0 y máximo 2 decimales).");
            return null;
        }
        return monto;
    }

    private boolean validarCuentasSegunTipo(String tipo, modelo.Cuenta origen, modelo.Cuenta destino) {
        if ("DEPOSITO".equals(tipo) && destino == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Seleccione una cuenta de destino.");
            return false;
        }
        if ("RETIRO".equals(tipo) && origen == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Seleccione una cuenta de origen.");
            return false;
        }
        if ("TRANSFERENCIA".equals(tipo)) {
            if (origen == null || destino == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Seleccione cuenta de origen y destino.");
                return false;
            }
            if (origen.getIdCuenta() == destino.getIdCuenta()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Las cuentas de origen y destino deben ser diferentes.");
                return false;
            }
        }
        return true;
    }

    private void setControlesOperacionesHabilitados(boolean estado) {
        btnEjecutarOp.setEnabled(estado);
        btnAgregarSol.setEnabled(estado);
        btnQuitarSol.setEnabled(estado);
        btnIniciarProces.setEnabled(estado);
        cmbOperacion.setEnabled(estado);
        txtMonto.setEnabled(estado);
        tabs.setEnabledAt(0, estado);
        tabs.setEnabledAt(1, estado);
        tabs.setEnabledAt(2, estado);
        if (estado) {
            actualizarCamposSegunTipo();
        } else {
            cmbCuentOrigen.setEnabled(false);
            cmbCuentaDestino.setEnabled(false);
            cksimularerror.setEnabled(false);
        }
    }
    public void actualizarVistas() {
        // Aquí luego llamarás a los métodos de recarga de tu compañero
    }
    
    private void inicializarModuloOperaciones() {
        modeloSolicitudes = new javax.swing.table.DefaultTableModel(
            new Object[]{"ID", "Tipo", "Origen", "Destino", "Monto", "Estado", "Resultado", "Hilo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSolicitudes.setModel(modeloSolicitudes);
        cargarCuentasOperaciones();
        actualizarCamposSegunTipo();
    }

    public void cargarCuentasOperaciones() {
        try {
            List<Cuenta> cuentas = controlador.obtenerCuentasActivas();
            cmbCuentOrigen.removeAllItems();
            cmbCuentaDestino.removeAllItems();
            for (modelo.Cuenta c : cuentas) {
                cmbCuentOrigen.addItem(c);
                cmbCuentaDestino.addItem(c);
            }
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al cargar cuentas: " + ex.getMessage());
        }
    }

    private void actualizarCamposSegunTipo() {
        String tipo = cmbOperacion.getSelectedItem().toString();
        boolean esDeposito = "DEPOSITO".equals(tipo);
        boolean esRetiro = "RETIRO".equals(tipo);
        boolean esTransferencia = "TRANSFERENCIA".equals(tipo);

        cmbCuentOrigen.setEnabled(!esDeposito);
        cmbCuentaDestino.setEnabled(!esRetiro);
        cksimularerror.setEnabled(esTransferencia);
        if (!esTransferencia) {
            cksimularerror.setSelected(false);
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cmbOperacion = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cmbCuentOrigen = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        cmbCuentaDestino = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtMonto = new javax.swing.JTextField();
        cksimularerror = new javax.swing.JCheckBox();
        btnEjecutarOp = new javax.swing.JButton();
        btnAgregarSol = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSolicitudes = new javax.swing.JTable();
        btnQuitarSol = new javax.swing.JButton();
        btnIniciarProces = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setText("Sistema de gestión bancaria");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Banco Digital");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 819, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 403, Short.MAX_VALUE)
        );

        tabs.addTab("Clientes", jPanel1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 819, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 403, Short.MAX_VALUE)
        );

        tabs.addTab("Cuentas", jPanel2);

        jLabel3.setText("Tipo de operacion:");

        cmbOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "DEPOSITO", "RETIRO", "TRANSFERENCIA" }));
        cmbOperacion.addActionListener(this::cmbOperacionActionPerformed);

        jLabel4.setText("Cuenta Origen:");

        jLabel5.setText("Cuenta Destino: ");

        jLabel6.setText("Monto:");

        cksimularerror.setText("Simular Error transferencia");

        btnEjecutarOp.setText("Ejecutar operación");
        btnEjecutarOp.addActionListener(this::btnEjecutarOpActionPerformed);

        btnAgregarSol.setText("Agregar solicitud");
        btnAgregarSol.addActionListener(this::btnAgregarSolActionPerformed);

        tblSolicitudes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tipo", "Origen", "Destino", "Monto", "Estado", "Resultado", "Hilo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblSolicitudes);

        btnQuitarSol.setText("Quitar solicitud");
        btnQuitarSol.addActionListener(this::btnQuitarSolActionPerformed);

        btnIniciarProces.setText("Iniciar procesamiento");
        btnIniciarProces.addActionListener(this::btnIniciarProcesActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMonto))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(26, 26, 26)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(cmbCuentOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                        .addComponent(cmbCuentaDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(cksimularerror, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEjecutarOp, javax.swing.GroupLayout.DEFAULT_SIZE, 183, Short.MAX_VALUE)
                            .addComponent(btnAgregarSol, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(229, 229, 229)
                .addComponent(btnQuitarSol, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(68, 68, 68)
                .addComponent(btnIniciarProces, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(cmbCuentOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(cmbCuentaDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cksimularerror)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEjecutarOp)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAgregarSol)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnQuitarSol)
                    .addComponent(btnIniciarProces))
                .addContainerGap())
        );

        tabs.addTab("Operaciones", jPanel3);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 819, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 403, Short.MAX_VALUE)
        );

        tabs.addTab("Historial", jPanel4);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabs, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 639, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 257, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(21, 21, 21)
                .addComponent(tabs))
        );

        tabs.getAccessibleContext().setAccessibleName("clientes");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgregarSolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarSolActionPerformed
    String tipo = cmbOperacion.getSelectedItem().toString();
    modelo.Cuenta origen = "DEPOSITO".equals(tipo) ? null : (modelo.Cuenta) cmbCuentOrigen.getSelectedItem();
    modelo.Cuenta destino = "RETIRO".equals(tipo) ? null : (modelo.Cuenta) cmbCuentaDestino.getSelectedItem();
    java.math.BigDecimal monto = validarYLeerMonto();
    if (monto == null || !validarCuentasSegunTipo(tipo, origen, destino)) {
        return;
    }
    controlador.agregarSolicitud(tipo, origen, destino, monto, modeloSolicitudes);
    txtMonto.setText("");
    }//GEN-LAST:event_btnAgregarSolActionPerformed

    private void btnIniciarProcesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarProcesActionPerformed
    boolean iniciado = controlador.iniciarProcesamiento(
    modeloSolicitudes,
    () -> setControlesOperacionesHabilitados(false),
    () -> {
        setControlesOperacionesHabilitados(true);
        cargarCuentasOperaciones();
        actualizarVistas();
        javax.swing.JOptionPane.showMessageDialog(this, "Procesamiento automático finalizado.");
        }
    );
    if (!iniciado) {
        javax.swing.JOptionPane.showMessageDialog(this, "No hay solicitudes pendientes en la cola.");
    }
    }//GEN-LAST:event_btnIniciarProcesActionPerformed

    private void cmbOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionActionPerformed
    actualizarCamposSegunTipo();
    }//GEN-LAST:event_cmbOperacionActionPerformed

    private void btnEjecutarOpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEjecutarOpActionPerformed
    String tipo = cmbOperacion.getSelectedItem().toString();
    modelo.Cuenta origen = "DEPOSITO".equals(tipo) ? null : (modelo.Cuenta) cmbCuentOrigen.getSelectedItem();
    modelo.Cuenta destino = "RETIRO".equals(tipo) ? null : (modelo.Cuenta) cmbCuentaDestino.getSelectedItem();
    java.math.BigDecimal monto = validarYLeerMonto();
    if (monto == null || !validarCuentasSegunTipo(tipo, origen, destino)) {
        return;
    }

    try {
        String[] res = controlador.ejecutarIndividual(tipo, origen, destino, monto, cksimularerror.isSelected());
        javax.swing.JOptionPane.showMessageDialog(this, res[0] + ": " + res[1]);
        txtMonto.setText("");
        cargarCuentasOperaciones();
        actualizarVistas();
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "Transacción revertida (ROLLBACK): " + ex.getMessage());
        cargarCuentasOperaciones();
    }
    }//GEN-LAST:event_btnEjecutarOpActionPerformed

    private void btnQuitarSolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarSolActionPerformed
    int fila = tblSolicitudes.getSelectedRow();
    if (!controlador.quitarSolicitudPendiente(fila, modeloSolicitudes)) {
        javax.swing.JOptionPane.showMessageDialog(this, "Seleccione una solicitud en estado PENDIENTE para quitarla.");
    }
    }//GEN-LAST:event_btnQuitarSolActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarSol;
    private javax.swing.JButton btnEjecutarOp;
    private javax.swing.JButton btnIniciarProces;
    private javax.swing.JButton btnQuitarSol;
    private javax.swing.JCheckBox cksimularerror;
    private javax.swing.JComboBox<modelo.Cuenta> cmbCuentOrigen;
    private javax.swing.JComboBox<modelo.Cuenta> cmbCuentaDestino;
    private javax.swing.JComboBox<String> cmbOperacion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblSolicitudes;
    private javax.swing.JTextField txtMonto;
    // End of variables declaration//GEN-END:variables
}
