/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import Dao.ClienteDAO;
import modelo.Clientes;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Dario R
 */
public class ClienteControlador {
    private final ClienteDAO dao;
    public ClienteControlador() {
        dao = new ClienteDAO();
    }
    public List<Clientes> listar(String filtro)throws SQLException {
        return dao.listar(filtro);
    }
    public boolean registrar(Clientes cliente)throws SQLException {
        validarCliente(cliente);
        
        if (dao.existeIdentificacion(
                cliente.getIdentificacion(), 0)) {
            throw new IllegalArgumentException("La identificación ya está registrada.");
        }
        return dao.registrar(cliente);
    }
    
    public boolean modificar(Clientes cliente)throws SQLException {
        if (cliente.getIdCliente() <= 0) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        validarCliente(cliente);
        
        if (dao.existeIdentificacion(
                cliente.getIdentificacion(),
                cliente.getIdCliente())) {
            throw new IllegalArgumentException("La identificación ya está registrada.");
        }
        return dao.modificar(cliente);
    }
    public boolean eliminar(int idCliente)throws SQLException {
        
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        return dao.eliminar(idCliente);
    }
    
    private void validarCliente(Clientes cliente){
        if (cliente.getIdentificacion().isBlank()
                || cliente.getNombre().isBlank()
                || cliente.getTelefono().isBlank()
                || cliente.getCorreo().isBlank()){
            throw new IllegalArgumentException("Todos los campos son obligatorios.");
        }
        
        if (!cliente.getCorreo().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")){
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
    }
}