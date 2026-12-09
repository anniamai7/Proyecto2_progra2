/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

import Util.conexionBD;
import java.sql.Connection;
import java.sql.SQLException;
/**
 *
 * @author UTN
 */
public class principal {
    public static void main(String[] args) {
        try (Connection con = conexionBD.conectar()) {
            if (con != null && !con.isClosed()) {
                System.out.println("¡Conexión exitosa a sistema_bancario!");

                // Abre la interfaz gráfica una vez confirmada la conexión
                javax.swing.SwingUtilities.invokeLater(() -> {
                    new vista.FrmPrincipal().setVisible(true);
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al conectar: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

