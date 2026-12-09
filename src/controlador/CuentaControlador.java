/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import Dao.CuentaDao;
import Dao.ClienteDAO;
import modelo.Cuenta;
import modelo.Clientes;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Dario R
 */
public class CuentaControlador {
     private final CuentaDao cuentaDAO;
    private final ClienteDAO clienteDAO;

    public CuentaControlador() {
        cuentaDAO = new CuentaDao();
        clienteDAO = new ClienteDAO();
    }

    public List<Clientes> listarClientes()throws SQLException {
        return clienteDAO.listar("");
    }

    public List<Cuenta> listarCuentas(Integer idCliente)throws SQLException {
        return cuentaDAO.listar(idCliente);
    }

    public int crearCuenta(Clientes cliente)throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        return cuentaDAO.crearCuenta(
                cliente.getIdCliente());
    }

    public boolean cerrarCuenta(int idCuenta)throws SQLException {
        if (idCuenta <= 0) {
            throw new IllegalArgumentException("Seleccione una cuenta.");
        }
        return cuentaDAO.cerrarCuenta(idCuenta);
    }
}