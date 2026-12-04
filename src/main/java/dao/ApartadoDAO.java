 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import conexion.conexion;
import modelo.Apartado;
import modelo.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author lolit
 */
public class ApartadoDAO {
    public boolean registrarApartado(int idProducto, String nombreCliente) {
        String sql = "INSERT INTO apartados (id_producto, nombre_cliente, fecha_limite) "
                   + "VALUES (?, ?, CURRENT_TIMESTAMP + INTERVAL '30 minutes')";
        Connection con = conexion.getConexion();
        if (con == null) {
            return false;
        }
        

        try (Connection c = con;
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setString(2, nombreCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en ApartadoDAO.registrarApartado: " + e.getMessage());
            return false;
        }
    
    }
/*
    public List<Apartado> listarPendientes() {
        List<Apartado> lista = new ArrayList<>();
        String sql = "SELECT a.id AS id_apartado, a.id_producto, a.nombre_cliente, a.fecha_limite, a.estado, "
                   + "p.nombre AS prod_nombre, p.precio AS prod_precio, p.categoria AS prod_cat, p.stock AS prod_stock "
                   + "FROM apartados a "
                   + "JOIN productos p ON a.id_producto = p.id "
                   + "WHERE a.estado = 'PENDIENTE' AND a.fecha_limite > CURRENT_TIMESTAMP "
                   + "ORDER BY a.fecha_limite ASC";
        

        try (Connection con = conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto prod = new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("prod_nombre"),
                    rs.getDouble("prod_precio"),
                    rs.getString("prod_cat"),
                    rs.getInt("prod_stock")
                );

                Apartado ap = new Apartado();
                ap.setId(rs.getInt("id_apartado"));
                ap.setProducto(prod);
                ap.setNombreCliente(rs.getString("nombre_cliente"));
                ap.setFechaLimite(rs.getTimestamp("fecha_limite"));
                ap.setEstado(rs.getString("estado"));

                lista.add(ap);
            }
        } catch (SQLException e) {
            System.err.println("Error en ApartadoDAO.listarPendientes: " + e.getMessage());
        }
        return lista;
    }
*/
    public List<Apartado> listarPendientes() {
        List<Apartado> lista = new ArrayList<>();
        String sql = "SELECT a.id AS id_apartado, a.id_producto, a.nombre_cliente, a.fecha_limite, a.estado, "
                   + "p.nombre AS prod_nombre, p.precio AS prod_precio, p.categoria AS prod_cat, p.stock AS prod_stock "
                   + "FROM apartados a "
                   + "JOIN productos p ON a.id_producto = p.id "
                   + "WHERE a.estado = 'PENDIENTE' AND a.fecha_limite > CURRENT_TIMESTAMP "
                   + "ORDER BY a.fecha_limite ASC";

        Connection con = conexion.getConexion();
        if (con == null) {
            System.err.println("No se pudo conectar a la base de datos en ApartadoDAO.listarPendientes.");
            return lista;
        }

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto prod = new Producto(
                    rs.getInt("id_producto"),
                    rs.getString("prod_nombre"),
                    rs.getDouble("prod_precio"),
                    rs.getString("prod_cat"),
                    rs.getInt("prod_stock")
                );

                Apartado ap = new Apartado();
                ap.setId(rs.getInt("id_apartado"));
                ap.setProducto(prod);
                ap.setNombreCliente(rs.getString("nombre_cliente"));
                ap.setFechaLimite(rs.getTimestamp("fecha_limite"));
                ap.setEstado(rs.getString("estado"));

                lista.add(ap);
            }
        } catch (SQLException e) {
            System.err.println("Error en ApartadoDAO.listarPendientes: " + e.getMessage());
        } finally {
            try { con.close(); } catch (SQLException ignored) {}
        }
        return lista;
    }
    
    
   public boolean cobrarApartado(int idApartado, int idProducto) {
        String sqlApartado = "UPDATE apartados SET estado = 'PAGADO' WHERE id = ?";
        String sqlStock = "UPDATE productos SET stock = stock - 1 WHERE id = ?";
        String sqlTransaccion = "INSERT INTO transacciones (usuario, id_producto, cantidad, total) "
                              + "SELECT a.nombre_cliente, a.id_producto, 1, p.precio "
                              + "FROM apartados a "
                              + "INNER JOIN productos p ON a.id_producto = p.id "
                              + "WHERE a.id = ?";

        Connection con = null;
        try {
            con = conexion.getConexion();
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(sqlApartado);
                 PreparedStatement ps2 = con.prepareStatement(sqlStock);
                 PreparedStatement ps3 = con.prepareStatement(sqlTransaccion)) {

                ps1.setInt(1, idApartado);
                ps1.executeUpdate();

                ps2.setInt(1, idProducto);
                ps2.executeUpdate();

                ps3.setInt(1, idApartado);
                ps3.executeUpdate();

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.err.println("Error en ApartadoDAO.cobrarApartado: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException ignored) {}
            }
        }
    }
}
