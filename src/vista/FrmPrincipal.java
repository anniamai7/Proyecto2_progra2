/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

//----------------------------Parte de Dario inicio -------------------------//
import controlador.ClienteControlador;
import controlador.CuentaControlador;
import controlador.HistorialControlador;
import modelo.Clientes;
import modelo.Movimiento;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.text.NumberFormat;
import java.util.Locale;
//----------------------------Parte de Dario FIN------------------------------//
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

//----------------------------Parte de Dario inicio -------------------------//
        private final ClienteControlador clienteControlador
                = new ClienteControlador();
        private final CuentaControlador cuentaControlador
                = new CuentaControlador();
        private final HistorialControlador historialControlador
                = new HistorialControlador();
        private DefaultTableModel modeloClientes;
        private DefaultTableModel modeloCuentas;
        private DefaultTableModel modeloHistorial;

        private int idClienteSeleccionado = 0;

        private final NumberFormat moneda
                = NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("es-CR"));
//----------------------------Parte de Dario FIN------------------------------//

        
        /**
         * Creates new form FrmPrincipal
         */
        public FrmPrincipal() {
            initComponents();
            setLocationRelativeTo(null);
            inicializarModuloOperaciones();

            inicializarModuloClientes();
            inicializarModuloCuentas();
            inicializarModuloHistorial();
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
            BigDecimal montoMaximo =
        new BigDecimal("9999999999999.99");
            if (monto.compareTo(montoMaximo) > 0) {
                JOptionPane.showMessageDialog(this,"El monto supera el límite permitido.");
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
            cargarCuentas(null);
            cargarHistorial();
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
//----------------------------Parte de Dario Inicio------------------------------//

        private void inicializarModuloClientes() {
            modeloClientes = new DefaultTableModel(new Object[]{"ID", "Identificación",
                "Nombre", "Teléfono", "Correo"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tblClientes.setModel(modeloClientes);
            tblClientes.getColumnModel().removeColumn(
                    tblClientes.getColumnModel().getColumn(0));
            cargarClientes();
        }

        public void cargarClientes() {
            try {
                List<Clientes> clientes
                        = clienteControlador.listar(txtbuscar.getText().trim());
                modeloClientes.setRowCount(0);
                idClienteSeleccionado = 0;

                for (Clientes c : clientes) {
                    modeloClientes.addRow(new Object[]{
                        c.getIdCliente(),
                        c.getIdentificacion(),
                        c.getNombre(),
                        c.getTelefono(),
                        c.getCorreo()
                    });
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al cargar clientes: "
                        + ex.getMessage());
            }
        }

        private Clientes obtenerCliente() {

            return new Clientes(
                    idClienteSeleccionado,
                    txtIdentificacion.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );
        }

        private void limpiarClientes() {

            idClienteSeleccionado = 0;

            txtIdentificacion.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");
            txtCorreo.setText("");

            tblClientes.clearSelection();

            txtIdentificacion.requestFocus();
        }

        private void inicializarModuloCuentas() {

            modeloCuentas = new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Número de cuenta",
                        "Propietario",
                        "Saldo",
                        "Fecha de apertura",
                        "Estado"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tblCuentas.setModel(modeloCuentas);

            tblCuentas.getColumnModel().removeColumn(
                    tblCuentas.getColumnModel().getColumn(0));

            cargarComboClientes();
            cargarCuentas(null);
        }

        private void inicializarModuloHistorial() {

            modeloHistorial = new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Fecha",
                        "Tipo",
                        "Origen",
                        "Destino",
                        "Monto",
                        "Estado",
                        "Detalle"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            tblHistorial.setModel(modeloHistorial);

            cargarHistorial();
        }

        public void cargarComboClientes() {

            try {

                List<Clientes> clientes
                        = cuentaControlador.listarClientes();

                cmbClientes.removeAllItems();

                for (Clientes c : clientes) {
                    cmbClientes.addItem(c);
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(this,
                        "Error al cargar clientes: "
                        + ex.getMessage());
            }
        }

        public void cargarCuentas(Integer idCliente) {

            try {

                List<Cuenta> cuentas
                        = cuentaControlador.listarCuentas(idCliente);

                modeloCuentas.setRowCount(0);

                for (Cuenta c : cuentas) {

                    modeloCuentas.addRow(new Object[]{
                        c.getIdCuenta(),
                        c.getNumeroCuenta(),
                        c.getNombreCliente(),
                        moneda.format(c.getSaldo()),
                        c.getFechaApertura(),
                        c.getEstado()
                    });
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(this,
                        "Error al cargar cuentas: "
                        + ex.getMessage());
            }
        }

        public void cargarHistorial() {

            try {

                List<Movimiento> movimientos
                        = historialControlador.listar(
                                txtBuscarH.getText().trim());

                modeloHistorial.setRowCount(0);

                for (Movimiento m : movimientos) {

                    modeloHistorial.addRow(new Object[]{
                        m.getIdMovimiento(),
                        m.getFecha(),
                        m.getTipo(),
                        m.getNumeroCuentaOrigen() == null
                        ? "—" : m.getNumeroCuentaOrigen(),
                        m.getNumeroCuentaDestino() == null
                        ? "—" : m.getNumeroCuentaDestino(),
                        moneda.format(m.getMonto()),
                        m.getEstado(),
                        m.getDetalle()
                    });
                }

            } catch (SQLException ex) {

                JOptionPane.showMessageDialog(this,
                        "Error al cargar historial: "
                        + ex.getMessage());
            }
        }
//----------------------------Parte de Dario FIN------------------------------//

        /**
         * This method is called from within the constructor to initialize the
         * form. WARNING: Do NOT modify this code. The content of this method is
         * always regenerated by the Form Editor.
         */
        @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        txtIdentificacion = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        txtCorreo = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        txtbuscar = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        cmbClientes = new javax.swing.JComboBox<>();
        btnCrearaCuenta = new javax.swing.JButton();
        btnCerrarCuenta = new javax.swing.JButton();
        btnMostrarTodas = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblCuentas = new javax.swing.JTable();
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
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        txtBuscarH = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        btnBuscarH = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblHistorial = new javax.swing.JTable();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setText("Sistema de gestión bancaria");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel1.setText("Banco Digital");

        jLabel7.setBackground(new java.awt.Color(0, 0, 204));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel7.setText("Gestion de clientes");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Identificacion");

        txtIdentificacion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Nombre Completo");

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setText("Teléfono");

        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Correo");

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);

        btnModificar.setText("Modificar");
        btnModificar.addActionListener(this::btnModificarActionPerformed);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnRegistrar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnModificar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEliminar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnModificar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        txtbuscar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtbuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtbuscarKeyReleased(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setText("Buscar por identificaion o nombre");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(txtTelefono, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 366, Short.MAX_VALUE)
                                .addComponent(txtIdentificacion, javax.swing.GroupLayout.Alignment.LEADING))
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, 356, Short.MAX_VALUE)
                                .addComponent(txtNombre)
                                .addComponent(txtCorreo))))
                    .addComponent(txtbuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 366, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 366, Short.MAX_VALUE)))
                .addContainerGap(55, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel9)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtIdentificacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtbuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        tblClientes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Identificacion", "Nombre", "Teléfono", "Correo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblClientes);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 801, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        tabs.addTab("Clientes", jPanel1);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel13.setText("Gestión de cuentas bancarias");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel14.setText("Seleccionar Cliente");

        cmbClientes.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbClientes.addActionListener(this::cmbClientesActionPerformed);

        btnCrearaCuenta.setText("+ Crear Cuenta");
        btnCrearaCuenta.addActionListener(this::btnCrearaCuentaActionPerformed);

        btnCerrarCuenta.setText("Cerrar Cuenta");
        btnCerrarCuenta.addActionListener(this::btnCerrarCuentaActionPerformed);

        btnMostrarTodas.setText("Mostrar Todas");
        btnMostrarTodas.addActionListener(this::btnMostrarTodasActionPerformed);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addComponent(btnCrearaCuenta)
                        .addGap(18, 18, 18)
                        .addComponent(btnCerrarCuenta)
                        .addGap(18, 18, 18)
                        .addComponent(btnMostrarTodas))
                    .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(cmbClientes, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 475, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCrearaCuenta)
                    .addComponent(btnCerrarCuenta)
                    .addComponent(btnMostrarTodas))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tblCuentas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblCuentas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Número de cuenta", "Propietario", "Saldo", "Fecha de apertura", "Estado "
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tblCuentas);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 795, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 219, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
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
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(cksimularerror, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnEjecutarOp, javax.swing.GroupLayout.DEFAULT_SIZE, 183, Short.MAX_VALUE)
                            .addComponent(btnAgregarSol, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(0, 35, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(cmbCuentOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbCuentaDestino, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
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

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel15.setText("Historial de movimientos");

        txtBuscarH.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarH.addActionListener(this::txtBuscarHActionPerformed);

        jLabel16.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel16.setText("Filtrar por número de cuenta");

        btnBuscarH.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBuscarH.setText("Buscar");
        btnBuscarH.addActionListener(this::btnBuscarHActionPerformed);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel16, javax.swing.GroupLayout.DEFAULT_SIZE, 301, Short.MAX_VALUE)
                            .addComponent(txtBuscarH))
                        .addGap(18, 18, 18)
                        .addComponent(btnBuscarH)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscarH, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscarH))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID de movimiento", "Fecha y hora", "Tipo", "Cuenta de origen", "Cuenta de destino", "Monto", "Estado", "Detalle"
            }
        ));
        jScrollPane5.setViewportView(tblHistorial);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 795, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 249, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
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

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        // TODO add your handling code here:
        try {
            Clientes cliente = obtenerCliente();
            cliente.setIdCliente(0);

            if (clienteControlador.registrar(cliente)) {
                JOptionPane.showMessageDialog(this,
                        "Cliente registrado correctamente.");
                limpiarClientes();
                cargarClientes();
                cargarComboClientes();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo registrar el cliente.");
            }
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage());
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        // TODO add your handling code here:
        int fila = tblClientes.getSelectedRow();

        if (fila != -1) {

            fila = tblClientes.convertRowIndexToModel(fila);

            idClienteSeleccionado
                    = (int) modeloClientes.getValueAt(fila, 0);

            txtIdentificacion.setText(
                    modeloClientes.getValueAt(fila, 1).toString());

            txtNombre.setText(
                    modeloClientes.getValueAt(fila, 2).toString());

            txtTelefono.setText(
                    modeloClientes.getValueAt(fila, 3).toString());

            txtCorreo.setText(
                    modeloClientes.getValueAt(fila, 4).toString());
        }
    }//GEN-LAST:event_tblClientesMouseClicked

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        // TODO add your handling code here:
        try {
            if (idClienteSeleccionado == 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla.");
                return;
            }
            Clientes cliente = obtenerCliente();

            if (clienteControlador.modificar(cliente)) {
                JOptionPane.showMessageDialog(this, "Cliente modificado correctamente.");

                limpiarClientes();
                cargarClientes();
                cargarComboClientes();
                cargarCuentasOperaciones();

            } else {
                JOptionPane.showMessageDialog(this, "No se pudo modificar el cliente.");
            }
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        if (idClienteSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar este cliente?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                if (clienteControlador.eliminar(
                        idClienteSeleccionado)) {

                    JOptionPane.showMessageDialog(this,
                            "Cliente eliminado correctamente.");

                    limpiarClientes();
                    cargarClientes();
                    cargarComboClientes();

                } else {
                    JOptionPane.showMessageDialog(this, "No se puede eliminar el cliente"
                            + "porque tiene cuentas asociadas "
                            + "o ya no existe.");
                }

            } catch (SQLException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarClientes();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnMostrarTodasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMostrarTodasActionPerformed
        // TODO add your handling code here:
        cargarCuentas(null);
    }//GEN-LAST:event_btnMostrarTodasActionPerformed

    private void btnBuscarHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarHActionPerformed
        // TODO add your handling code here:
        cargarHistorial();
    }//GEN-LAST:event_btnBuscarHActionPerformed

    private void txtBuscarHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarHActionPerformed
        // TODO add your handling code here:
        cargarHistorial();
    }//GEN-LAST:event_txtBuscarHActionPerformed

    private void cmbClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClientesActionPerformed
        // TODO add your handling code here:
        Clientes cliente = (Clientes) cmbClientes.getSelectedItem();

        if (cliente != null && modeloCuentas != null) {

            cargarCuentas(cliente.getIdCliente());
        }
    }//GEN-LAST:event_cmbClientesActionPerformed

    private void btnCrearaCuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearaCuentaActionPerformed
        // TODO add your handling code here:
        try {

            Clientes cliente
                    = (Clientes) cmbClientes.getSelectedItem();

            int idCuenta
                    = cuentaControlador.crearCuenta(cliente);

            cargarCuentas(cliente.getIdCliente());

            cargarCuentasOperaciones();

            JOptionPane.showMessageDialog(this,
                    "Cuenta creada correctamente. ID: " + idCuenta);

        } catch (SQLException | IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage());

        }
    }//GEN-LAST:event_btnCrearaCuentaActionPerformed

    private void btnCerrarCuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarCuentaActionPerformed
        // TODO add your handling code here:
        int fila = tblCuentas.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(this,
            "Seleccione una cuenta.");
    return;
}

fila = tblCuentas.convertRowIndexToModel(fila);

int idCuenta =
        (int) modeloCuentas.getValueAt(fila, 0);

int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Desea cerrar esta cuenta?",
        "Confirmar cierre",
        JOptionPane.YES_NO_OPTION);

if (respuesta != JOptionPane.YES_OPTION) {
    return;
}

try {

    if (cuentaControlador.cerrarCuenta(idCuenta)) {

        cargarCuentas(null);
        cargarCuentasOperaciones();

        JOptionPane.showMessageDialog(this,
                "Cuenta cerrada correctamente.");

    } else {

        JOptionPane.showMessageDialog(this,
                "La cuenta debe estar activa "
                + "y tener saldo de cero colones.");
    }

} catch (SQLException | IllegalArgumentException ex) {

    JOptionPane.showMessageDialog(this,
            ex.getMessage());
}
    }//GEN-LAST:event_btnCerrarCuentaActionPerformed

    private void txtbuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtbuscarKeyReleased
        // TODO add your handling code here:
         cargarClientes();
    }//GEN-LAST:event_txtbuscarKeyReleased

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
    private javax.swing.JButton btnBuscarH;
    private javax.swing.JButton btnCerrarCuenta;
    private javax.swing.JButton btnCrearaCuenta;
    private javax.swing.JButton btnEjecutarOp;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnIniciarProces;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnMostrarTodas;
    private javax.swing.JButton btnQuitarSol;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JCheckBox cksimularerror;
    private javax.swing.JComboBox<Clientes> cmbClientes;
    private javax.swing.JComboBox<modelo.Cuenta> cmbCuentOrigen;
    private javax.swing.JComboBox<modelo.Cuenta> cmbCuentaDestino;
    private javax.swing.JComboBox<String> cmbOperacion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTable tblCuentas;
    private javax.swing.JTable tblHistorial;
    private javax.swing.JTable tblSolicitudes;
    private javax.swing.JTextField txtBuscarH;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtIdentificacion;
    private javax.swing.JTextField txtMonto;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtbuscar;
    // End of variables declaration//GEN-END:variables
}
