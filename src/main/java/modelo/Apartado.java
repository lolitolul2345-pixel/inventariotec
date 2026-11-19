/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.sql.Timestamp;
/**
 *
 * @author lolit
 */
public class Apartado {
private int id;
    private Producto producto; // Objeto Producto anidado
    private String nombreCliente;
    private Timestamp fechaApartado;
    private Timestamp fechaLimite;
    private String estado;

    public Apartado() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public Timestamp getFechaApartado() { return fechaApartado; }
    public void setFechaApartado(Timestamp fechaApartado) { this.fechaApartado = fechaApartado; }

    public Timestamp getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(Timestamp fechaLimite) { this.fechaLimite = fechaLimite; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
