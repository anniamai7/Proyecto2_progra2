/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.*;
import Util.conexionBD;
import modelo.Cuenta;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Dario R
 */
public class CuentaDao {
    public int crearCuenta(int idCliente)throws SQLException {
         String sql = "{CALL sp_crear_cuenta(?, ?)}";

       try (Connection con = conexionBD.conectar();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1,idCliente);
            cs.registerOutParameter(2, Types.INTEGER);

            cs.execute();
            return cs.getInt(2);
       }
    }
     public List<Cuenta> listar(Integer idCliente) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        String sql = "SELECT c.*, cl.nombre AS nombre_cliente "
                + "FROM cuentas c "
                + "INNER JOIN clientes cl "
                + "ON c.id_cliente = cl.id_cliente ";
        
        if (idCliente != null) {
            sql += "WHERE c.id_cliente = ? ";
        }
        sql += "ORDER BY c.numero_cuenta";
        
        try (Connection con = conexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cuenta cuenta = new Cuenta(
                        rs.getInt("id_cuenta"),
                        rs.getInt("id_cliente"),
                        rs.getString("nombre_cliente"),
                        rs.getString("numero_cuenta"),
                        rs.getBigDecimal("saldo"),
                        rs.getTimestamp("fecha_apertura").toLocalDateTime(),
                        rs.getString("estado")
                    );
                    lista.add(cuenta);
                }
            }
        }
        return lista;
    }
    public boolean cerrarCuenta(int idCuenta) throws SQLException {

        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
                + "WHERE id_cuenta = ? "
                + "AND saldo = 0 "
                + "AND estado = 'ACTIVA'";
        
        try (Connection con = conexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            return ps.executeUpdate() == 1;
        }
    }
}