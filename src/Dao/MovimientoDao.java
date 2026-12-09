/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import Util.conexionBD;
import modelo.Movimiento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Dario R
 */
public class MovimientoDao {
     public List<Movimiento> listar(String numeroCuenta) throws SQLException {
         List<Movimiento> lista = new ArrayList<>();
         String sql =  """
            SELECT m.*,
                   co.numero_cuenta AS numero_origen,
                   cd.numero_cuenta AS numero_destino
            FROM movimientos m
            LEFT JOIN cuentas co
                ON m.cuenta_origen = co.id_cuenta
            LEFT JOIN cuentas cd
                ON m.cuenta_destino = cd.id_cuenta
            """; 
            boolean filtrar = numeroCuenta !=null && !numeroCuenta.isBlank();
            if (filtrar) {
                sql += " WHERE co.numero_cuenta = ? "
                    + "OR cd.numero_cuenta = ? ";
            }
            
            sql += " ORDER BY m.fecha DESC, m.id_movimiento DESC";
            try (Connection con = conexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filtrar) {
                ps.setString(1, numeroCuenta);
                ps.setString(2, numeroCuenta);
            }
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Movimiento m = new Movimiento();

                    m.setIdMovimiento(rs.getInt("id_movimiento"));
                    m.setCuentaOrigen(rs.getObject("cuenta_origen",
                                         Integer.class));
                    m.setCuentaDestino(rs.getObject("cuenta_destino",
                            Integer.class));
                    m.setNumeroCuentaOrigen(rs.getString("numero_origen"));
                    m.setNumeroCuentaDestino(rs.getString("numero_destino"));
                    m.setTipo(rs.getString("tipo"));
                    m.setMonto(rs.getBigDecimal("monto"));
                    m.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                    m.setEstado(rs.getString("estado"));
                    m.setDetalle(rs.getString("detalle"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }
}