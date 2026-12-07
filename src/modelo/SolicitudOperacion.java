/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.math.BigDecimal;

/**
 *
 * @author UTN
 */
public class SolicitudOperacion {
    private int idSolicitud;
    private String tipo;
    private Cuenta cuentaOrigen;
    private Cuenta cuentaDestino;
    private BigDecimal monto;
    private String estado;
    private String resultado;
    private String hilo;

    public SolicitudOperacion(int idSolicitud, String tipo, Cuenta cuentaOrigen, Cuenta cuentaDestino, BigDecimal monto) {
        this.idSolicitud = idSolicitud;
        this.tipo = tipo;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.estado = "PENDIENTE";
        this.resultado = "En espera";
        this.hilo = "—";
    }

    public int getIdSolicitud() { 
        return idSolicitud; 
    }
    public String getTipo() { 
        return tipo; 
    }
    public Cuenta getCuentaOrigen() { 
        return cuentaOrigen; 
    }
    public Cuenta getCuentaDestino() {
        return cuentaDestino; 
    }
    public BigDecimal getMonto() {
        return monto; 
    }

    public String getEstado() {
        return estado; 
    }
    public void setEstado(String estado) {
        this.estado = estado; 
    }

    public String getResultado() {
        return resultado; 
    }
    public void setResultado(String resultado) {
        this.resultado = resultado; 
    }

    public String getHilo() {
        return hilo; 
    }
    public void setHilo(String hilo) {
        this.hilo = hilo; 
    }
}
