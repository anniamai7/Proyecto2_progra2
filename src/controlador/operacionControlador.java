/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import Dao.operacionDao;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import javax.swing.SwingUtilities;
import static javax.swing.SwingUtilities.invokeLater;
import static javax.swing.SwingUtilities.isEventDispatchThread;
import javax.swing.table.DefaultTableModel;
import modelo.Cuenta;
import modelo.SolicitudOperacion;
/**
 *
 * @author UTN
 */
public class operacionControlador {
    private final operacionDao operacionDAO;
    private final List<SolicitudOperacion> listaSolicitudes;
    private int consecutivoId = 1;

    public operacionControlador() {
        this.operacionDAO = new operacionDao();
        this.listaSolicitudes = new ArrayList<>();
    }

    public List<Cuenta> obtenerCuentasActivas() throws SQLException {
        return operacionDAO.listarCuentasActivas();
    }

    public String[] ejecutarIndividual(String tipo, Cuenta origen, Cuenta destino,
                                       BigDecimal monto, boolean simularError) throws SQLException {
        Integer idOrigen = (origen != null) ? origen.getIdCuenta() : null;
        Integer idDestino = (destino != null) ? destino.getIdCuenta() : null;
        return operacionDAO.ejecutarOperacion(tipo, idOrigen, idDestino, monto, simularError);
    }

    public void agregarSolicitud(String tipo, Cuenta origen, Cuenta destino, BigDecimal monto, DefaultTableModel modeloTabla) {
        SolicitudOperacion nueva = new SolicitudOperacion(consecutivoId++, tipo, origen, destino, monto);
        listaSolicitudes.add(nueva);
        refrescarTablaSolicitudes(modeloTabla);
    }

    public boolean quitarSolicitudPendiente(int filaSeleccionada, DefaultTableModel modeloTabla) {
        if (filaSeleccionada < 0 || filaSeleccionada >= listaSolicitudes.size()) {
            return false;
        }
        SolicitudOperacion sol = listaSolicitudes.get(filaSeleccionada);
        if (!"PENDIENTE".equals(sol.getEstado())) {
            return false;
        }
        listaSolicitudes.remove(filaSeleccionada);
        refrescarTablaSolicitudes(modeloTabla);
        return true;
    }

    public boolean iniciarProcesamiento(DefaultTableModel modeloTabla,
                                        Runnable alIniciarBloqueoUI,
                                        Runnable alFinalizarDesbloqueoUI) {
        List<SolicitudOperacion> pendientes = new ArrayList<>();
        for (SolicitudOperacion s : listaSolicitudes) {
            if ("PENDIENTE".equals(s.getEstado())) {
                pendientes.add(s);
            }
        }

        if (pendientes.isEmpty()) {
            return false;
        }

        ConcurrentLinkedQueue<SolicitudOperacion> cola = new ConcurrentLinkedQueue<>(pendientes);

        CountDownLatch latch = null;
        if (pendientes.size() == 2
                && "RETIRO".equals(pendientes.get(0).getTipo())
                && "RETIRO".equals(pendientes.get(1).getTipo())
                && pendientes.get(0).getCuentaOrigen() != null
                && pendientes.get(1).getCuentaOrigen() != null
                && pendientes.get(0).getCuentaOrigen().getIdCuenta() == pendientes.get(1).getCuentaOrigen().getIdCuenta()) {
            latch = new CountDownLatch(2);
        }

        if (alIniciarBloqueoUI != null) {
            alIniciarBloqueoUI.run();
        }

        Runnable refrescarUI = () -> refrescarTablaSolicitudes(modeloTabla);

        Thread hilo1 = new Thread(new TrabajadorBancario("Hilo 1", cola, operacionDAO, latch, refrescarUI), "Hilo 1");
        Thread hilo2 = new Thread(new TrabajadorBancario("Hilo 2", cola, operacionDAO, latch, refrescarUI), "Hilo 2");

        new Thread(() -> {
            hilo1.start();
            hilo2.start();
            try {
                hilo1.join();
                hilo2.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                if (alFinalizarDesbloqueoUI != null) {
                    SwingUtilities.invokeLater(alFinalizarDesbloqueoUI);
                }
            }
        }, "Coordinador-Hilos").start();

        return true;
    }

    public void refrescarTablaSolicitudes(DefaultTableModel modeloTabla) {
        Runnable actualizar = () -> {
        modeloTabla.setRowCount(0);
        for (SolicitudOperacion s : listaSolicitudes) {
            String strOrigen = (s.getCuentaOrigen() != null) ? s.getCuentaOrigen().getNumeroCuenta() : "—";
            String strDestino = (s.getCuentaDestino() != null) ? s.getCuentaDestino().getNumeroCuenta() : "—";

            modeloTabla.addRow(new Object[]{
                s.getIdSolicitud(),
                s.getTipo(),
                strOrigen,
                strDestino,
                "₡" + String.format("%,.2f", s.getMonto()),
                s.getEstado(),
                s.getResultado(),
                s.getHilo()
            });
        }
        };
        if (isEventDispatchThread()){
            actualizar.run();
        }else {
            invokeLater(actualizar);
        }
    }
}
