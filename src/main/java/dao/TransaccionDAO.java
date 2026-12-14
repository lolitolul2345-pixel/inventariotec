package dao;

import conexion.conexion;
import modelo.Transaccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransaccionDAO {

    public List<Transaccion> listarTodas() { 
        List<Transaccion> lista = new ArrayList<>();//Lista vacía del historial
        //Consulta SQL con ORDER BY t.fecha DESC ...
        String sql = "SELECT t.id, t.usuario, t.id_producto, p.nombre AS nombre_producto, "
                   + "t.cantidad, t.total, t.fecha "
                   + "FROM transacciones t "
                   + "INNER JOIN productos p ON t.id_producto = p.id "
                   + "ORDER BY t.fecha DESC";

        Connection con = conexion.getConexion();
        if (con == null) {
            System.err.println("No se pudo conectar a la base de datos en TransaccionDAO.listarTodas.");
            return lista;
        }

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) { //REcorrelas ventas encontradas
                Transaccion t = new Transaccion();
                t.setId(rs.getInt("id"));
                t.setUsuario(rs.getString("usuario"));
                t.setIdProducto(rs.getInt("id_producto"));
                t.setNombreProducto(rs.getString("nombre_producto"));
                t.setCantidad(rs.getInt("cantidad"));
                t.setTotal(rs.getDouble("total"));
                t.setFecha(rs.getTimestamp("fecha"));
                lista.add(t); //agrega la venta a la lista
            }
        } catch (SQLException e) {
            System.err.println("Error en TransaccionDAO.listarTodas: " + e.getMessage());
        } finally {
            try { con.close(); } catch (SQLException ignored) {}
        }
        return lista;
    }

    public boolean registrarTransaccion(String usuario, int idProducto, int cantidad, double total) {
        String sql = "INSERT INTO transacciones (usuario, id_producto, cantidad, total) VALUES (?, ?, ?, ?)";
        Connection con = conexion.getConexion();
        if (con == null) {
            return false;
        }

        try (Connection c = con;
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            ps.setDouble(4, total);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en TransaccionDAO.registrarTransaccion: " + e.getMessage());
            return false;
        }
    }
}