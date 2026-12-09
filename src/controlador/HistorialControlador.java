/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import Dao.MovimientoDao;
import modelo.Movimiento;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author Dario R
 */
public class HistorialControlador {
    private final MovimientoDao dao;

    public HistorialControlador() {
        dao = new MovimientoDao();
    }
    
    public List<Movimiento> listar(String numeroCuenta)throws SQLException {
        return dao.listar(numeroCuenta);
    }
}
