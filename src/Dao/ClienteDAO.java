/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.*;
import Util.conexionBD;
import modelo.Clientes;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Dario R
 */
public class ClienteDAO {
   public boolean registrar(Clientes cliente) throws SQLException {
       String sql = "INSERT INTO clientes "
                + "(identificacion, nombre, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = conexionBD.conectar();
                PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            return ps.executeUpdate() == 1;
        }
    } 
   public List<Clientes> listar(String filtro) throws SQLException {
       List<Clientes> lista = new ArrayList<>();
       String sql = "SELECT * FROM clientes "
               + "WHERE nombre LIKE ? OR identificacion LIKE ? "
               + "ORDER BY nombre";
       try (Connection con = conexionBD.conectar();
               PreparedStatement ps = con.prepareStatement(sql)){
           ps.setString(1,"%"+filtro+"%");
           ps.setString(2,"%"+filtro+"%");
           try (ResultSet rs = ps.executeQuery()) {
               while (rs.next()) {
                   Clientes cliente = new Clientes(
                   rs.getInt("id_cliente"),
                   rs.getString("identificacion"),
                   rs.getString("nombre"),
                   rs.getString("telefono"),
                   rs.getString("correo"));
                  
                   lista.add(cliente);
               }  
           }
        }
       return lista;     
   }
   public boolean modificar(Clientes cliente)throws SQLException {
       String sql = "UPDATE clientes SET identificacion = ?, "
                + "nombre = ?, telefono = ?, correo = ? "
                + "WHERE id_cliente = ?";
       try (Connection con = conexionBD.conectar();
               PreparedStatement ps = con.prepareStatement(sql)){
           ps.setString(1, cliente.getIdentificacion());
           ps.setString(2, cliente.getNombre());
           ps.setString(3, cliente.getTelefono());
           ps.setString(4, cliente.getCorreo());
           ps.setInt(5, cliente.getIdCliente());
           
           return ps.executeUpdate()==1;
       }
    }
   public boolean eliminar(int idCliente)throws SQLException {
       String sql = "DELETE FROM clientes "
                + "WHERE id_cliente = ? "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM cuentas WHERE id_cliente = ?)";
       try (Connection con = conexionBD.conectar();
              PreparedStatement ps = con.prepareStatement(sql)){
           
           ps.setInt(1,idCliente);
           ps.setInt(2,idCliente);
           
           return ps.executeUpdate()==1;
           
       }
   }   
    public boolean existeIdentificacion(String identificacion,int idCliente) 
            throws SQLException {
        String sql = "SELECT id_cliente FROM clientes "
                + "WHERE identificacion = ? "
                + "AND id_cliente <> ?";

        try (Connection con = conexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1,identificacion);
            ps.setInt(2,idCliente);
            
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }  
}