/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import Dao.operacionDao;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import modelo.SolicitudOperacion;

/**
 *
 * @author UTN
 */
public class TrabajadorBancario implements Runnable{
    private final String nombreHilo;
    private final ConcurrentLinkedQueue<SolicitudOperacion> cola;
    private final operacionDao operacionDAO;
    private final CountDownLatch latchPrueba;
    private final Runnable onActualizarTabla;

    public TrabajadorBancario(String nombreHilo,
                              ConcurrentLinkedQueue<SolicitudOperacion> cola,
                              operacionDao operacionDAO,
                              CountDownLatch latchPrueba,
                              Runnable onActualizarTabla) {
        this.nombreHilo = nombreHilo;
        this.cola = cola;
        this.operacionDAO = operacionDAO;
        this.latchPrueba = latchPrueba;
        this.onActualizarTabla = onActualizarTabla;
    }

    @Override
    public void run() {
        SolicitudOperacion solicitud;
        while ((solicitud = cola.poll()) != null) {
            final SolicitudOperacion actual = solicitud;

            actual.setEstado("PROCESANDO");
            actual.setHilo(nombreHilo);
            actual.setResultado("En ejecución...");
            notificarVista();

            try {
                if (latchPrueba != null) {
                    latchPrueba.countDown();
                    if (!latchPrueba.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("No fue posible coordinar los hilos");
                    }
                }
                Integer idOrigen = (actual.getCuentaOrigen() != null) ? actual.getCuentaOrigen().getIdCuenta() : null;
                Integer idDestino = (actual.getCuentaDestino() != null) ? actual.getCuentaDestino().getIdCuenta() : null;
                String[] res = operacionDAO.ejecutarOperacion(
                        actual.getTipo(), idOrigen, idDestino, actual.getMonto(), false
                );
                actual.setEstado(res[0]);
                actual.setResultado(res[1]);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                actual.setEstado("ERROR");
                actual.setResultado("Hilo interrumpido: " + ie.getMessage());
            } catch (SQLException |RuntimeException ex) {
                actual.setEstado("ERROR");
                actual.setResultado("Error: " + ex.getMessage());
            }
            notificarVista();
        }
    }

    private void notificarVista() {
        if (onActualizarTabla != null) {
            SwingUtilities.invokeLater(onActualizarTabla);
        }
    }
}
