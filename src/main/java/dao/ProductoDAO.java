/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import conexion.conexion;
import modelo.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author lolit
 */
public class ProductoDAO {
// Consulta SQL parametrizada para prevenir ataques de Inyección SQL
public boolean insertarProducto(Producto p) {
    String sql = "INSERT INTO productos (nombre, precio, categoria, stock) VALUES (?, ?, ?, ?)";
    Connection con = conexion.getConexion();
    // Evita NullPointerException si falla la red
        if (con == null) {
            return false;
        }
        // try-with-resources cierra automáticamente Connection y PreparedStatement
    try (Connection c = con;
             PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, p.getNombre());     // Asigna nombre del producto
        ps.setDouble(2, p.getPrecio());     // Asigna precio unitario
        ps.setString(3, p.getCategoria());  // Asigna categoría
        ps.setInt(4, p.getStock());         // Asigna cantidad inicial en almacén
        return ps.executeUpdate() > 0;      // Retorna true si se insertó la fila
    } catch (SQLException e) {

            System.err.println("Error en ProductoDAO.insertarProducto: " + e.getMessage());
            return false;
        }
}

public List<Producto> listarTodos() {
    List<Producto> lista = new ArrayList<>(); //Se crea la lista vacia
    String sql = "SELECT * FROM productos ORDER BY id ASC";

    Connection con = conexion.getConexion();
    if (con == null) {
        System.err.println("No se pudo conectar a la base de datos.");
        return lista; // Se devuelve la lista vacía para evitar errores
    }

    try (PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) { //Recorre cada fila del resultado
            Producto p = new Producto(//Crea un objeto con los datos de la fila
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDouble("precio"),
                rs.getString("categoria"),
                rs.getInt("stock")
            );
            lista.add(p); //Agrega el producto al final de la lista
        }
    } catch (SQLException e) {
        System.err.println("Error en ProductoDAO.listarTodos: " + e.getMessage());
    } finally {
        try { con.close(); } catch (SQLException ignored) {}
    }
    return lista; //entrega la lista completa
}   
}
