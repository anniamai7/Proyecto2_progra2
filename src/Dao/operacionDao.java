/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Util.conexionBD;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Cuenta;
/**
 *
 * @author UTN
 */
public class operacionDao {
    private static final BigDecimal MAX_SALDO = new BigDecimal("9999999999999.99");
    public List<Cuenta> listarCuentasActivas() throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        String sql = "SELECT c.id_cuenta, c.id_cliente, cl.nombre AS nombre_cliente, "
                   + "c.numero_cuenta, c.saldo, c.fecha_apertura, c.estado "
                   + "FROM cuentas c INNER JOIN clientes cl ON c.id_cliente = cl.id_cliente "
                   + "WHERE c.estado = 'ACTIVA' ORDER BY c.id_cuenta";

        try (Connection con = conexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cuenta cta = new Cuenta();
                cta.setIdCuenta(rs.getInt("id_cuenta"));
                cta.setIdCliente(rs.getInt("id_cliente"));
                cta.setNombreCliente(rs.getString("nombre_cliente"));
                cta.setNumeroCuenta(rs.getString("numero_cuenta"));
                cta.setSaldo(rs.getBigDecimal("saldo"));
                cta.setEstado(rs.getString("estado"));
                lista.add(cta);
            }
        }
        return lista;
    }

    public String[] ejecutarOperacion(String tipo, Integer idOrigen, Integer idDestino,
                                      BigDecimal monto, boolean simularError) throws SQLException {
        Connection con = null;
        try {
            con = conexionBD.conectar();
            con.setAutoCommit(false);

            if ("DEPOSITO".equals(tipo)) {
                return procesarDeposito(con, idDestino, monto);
            } else if ("RETIRO".equals(tipo)) {
                return procesarRetiro(con, idOrigen, monto);
            } else if ("TRANSFERENCIA".equals(tipo)) {
                return procesarTransferencia(con, idOrigen, idDestino, monto, simularError);
            } else {
                throw new IllegalArgumentException("Tipo de operación no válido: " + tipo);
            }

        } catch (SQLException ex) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rbEx) {
                    ex.addSuppressed(rbEx);
                }
            }
            throw ex;
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException closeEx) {
                }
            }
        }
    }

    private String[] procesarDeposito(Connection con, int idDestino, BigDecimal monto) throws SQLException {
        CuentaDatos destino = bloquearCuenta(con, idDestino);
        if (destino == null) {
            con.rollback();
            throw new SQLException("La cuenta de destino no existe.");
        }
        if (!"ACTIVA".equals(destino.estado)) {
            String motivo = "Rechazado: La cuenta de destino está cerrada.";
            registrarMovimiento(con, null, idDestino, "DEPOSITO", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }
        if (destino.saldo.add(monto).compareTo(MAX_SALDO) > 0) {
            String motivo = "Rechazado: El depósito supera el límite máximo permitido.";
            registrarMovimiento(con, null, idDestino, "DEPOSITO", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }

        actualizarSaldo(con, idDestino, destino.saldo.add(monto));
        String detalle = "Depósito aplicado correctamente.";
        registrarMovimiento(con, null, idDestino, "DEPOSITO", monto, "APLICADO", detalle);
        con.commit();
        return new String[]{"APLICADA", detalle};
    }

    private String[] procesarRetiro(Connection con, int idOrigen, BigDecimal monto) throws SQLException {
        CuentaDatos origen = bloquearCuenta(con, idOrigen);
        if (origen == null) {
            con.rollback();
            throw new SQLException("La cuenta de origen no existe.");
        }
        if (!"ACTIVA".equals(origen.estado)) {
            String motivo = "Rechazado: La cuenta de origen está cerrada.";
            registrarMovimiento(con, idOrigen, null, "RETIRO", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }
        if (origen.saldo.compareTo(monto) < 0) {
            String motivo = "Rechazado: Fondos insuficientes.";
            registrarMovimiento(con, idOrigen, null, "RETIRO", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }

        actualizarSaldo(con, idOrigen, origen.saldo.subtract(monto));
        String detalle = "Retiro aplicado correctamente.";
        registrarMovimiento(con, idOrigen, null, "RETIRO", monto, "APLICADO", detalle);
        con.commit();
        return new String[]{"APLICADA", detalle};
    }

    private String[] procesarTransferencia(Connection con, int idOrigen, int idDestino,
            BigDecimal monto, boolean simularError) throws SQLException {

        int primerId = Math.min(idOrigen, idDestino);
        int segundoId = Math.max(idOrigen, idDestino);

        CuentaDatos primera = bloquearCuenta(con, primerId);
        CuentaDatos segunda = bloquearCuenta(con, segundoId);

        CuentaDatos origen = (idOrigen == primerId) ? primera : segunda;
        CuentaDatos destino = (idDestino == primerId) ? primera : segunda;

        if (origen == null || destino == null) {
            con.rollback();
            throw new SQLException("Una de las cuentas involucradas no existe.");
        }
        if (!"ACTIVA".equals(origen.estado) || !"ACTIVA".equals(destino.estado)) {
            String motivo = "Rechazado: Una o ambas cuentas están cerradas.";
            registrarMovimiento(con, idOrigen, idDestino, "TRANSFERENCIA", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }
        if (origen.saldo.compareTo(monto) < 0) {
            String motivo = "Rechazado: Fondos insuficientes en cuenta de origen.";
            registrarMovimiento(con, idOrigen, idDestino, "TRANSFERENCIA", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }
        if (destino.saldo.add(monto).compareTo(MAX_SALDO) > 0) {
            String motivo = "Rechazado: El monto supera la capacidad de la cuenta destino.";
            registrarMovimiento(con, idOrigen, idDestino, "TRANSFERENCIA", monto, "RECHAZADO", motivo);
            con.commit();
            return new String[]{"RECHAZADA", motivo};
        }

        actualizarSaldo(con, idOrigen, origen.saldo.subtract(monto));

        if (simularError) {
            throw new SQLException("Error simulado en la transferencia");
        }

        actualizarSaldo(con, idDestino, destino.saldo.add(monto));

        String detalle = "Transferencia aplicada correctamente.";
        registrarMovimiento(con, idOrigen, idDestino, "TRANSFERENCIA", monto, "APLICADO", detalle);
        con.commit();
        return new String[]{"APLICADA", detalle};
    }

    private CuentaDatos bloquearCuenta(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas WHERE id_cuenta = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CuentaDatos(rs.getBigDecimal("saldo"), rs.getString("estado"));
                }
            }
        }
        return null;
    }

    private void actualizarSaldo(Connection con, int idCuenta, BigDecimal nuevoSaldo) throws SQLException {
        String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new SQLException("No se pudo actualizar el saldo de la cuenta ID " + idCuenta);
            }
        }
    }

    private void registrarMovimiento(Connection con, Integer idOrigen, Integer idDestino,
                                     String tipo, BigDecimal monto, String estado, String detalle) throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            if (idOrigen == null) {
                cs.setNull(1, Types.INTEGER);
            } else {
                cs.setInt(1, idOrigen);
            }

            if (idDestino == null) {
                cs.setNull(2, Types.INTEGER);
            } else {
                cs.setInt(2, idDestino);
            }

            cs.setString(3, tipo);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado);
            cs.setString(6, detalle);
            cs.execute();
        }
    }

    private static class CuentaDatos {
        final BigDecimal saldo;
        final String estado;

        CuentaDatos(BigDecimal saldo, String estado) {
            this.saldo = saldo;
            this.estado = estado;
        }
    }
}
