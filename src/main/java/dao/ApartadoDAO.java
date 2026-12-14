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

    public List<Apartado> listarPendientes() {
        List<Apartado> lista = new ArrayList<>(); //lista vacía de apastados
        //...consulta SQL y conexión...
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

            while (rs.next()) { //Una vuelta por cada apartado
                Producto prod = new Producto( //Producto que se apartó
                    rs.getInt("id_producto"),
                    rs.getString("prod_nombre"),
                    rs.getDouble("prod_precio"),
                    rs.getString("prod_cat"),
                    rs.getInt("prod_stock")
                );

                Apartado ap = new Apartado();
                ap.setId(rs.getInt("id_apartado"));
                ap.setProducto(prod); //Se une el producto con su apartado
                ap.setNombreCliente(rs.getString("nombre_cliente"));
                ap.setFechaLimite(rs.getTimestamp("fecha_limite"));
                ap.setEstado(rs.getString("estado"));

                lista.add(ap); //Guarda el apartado en la lista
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
   public String generarReporteContableCSV() {
       // Encabezados de la primera sección del archivo CSV separados por comas
        String texto = "RESUMEN FINANCIERO - COMERCIALIZADORA L.C.\n";
        texto += "Ingresos Ventas,Costo de Ventas,Utilidad Bruta,Valor Almacen (Costo),Valor Almacen (Venta)\n";

        Connection con = conexion.getConexion();
        if (con == null) {
            return "Sin conexion a la base de datos"; // Validación ante fallo de conexión
        }

        try (Connection c = con) {
            // 1. Leer el resumen financiero
            PreparedStatement ps1 = c.prepareStatement("SELECT * FROM vista_resumen_contable");
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) {
                texto += rs1.getDouble("ingresos_ventas") + ","
                       + rs1.getDouble("costo_de_ventas") + ","
                       + rs1.getDouble("utilidad_bruta") + ","
                       + rs1.getDouble("valor_almacen_costo") + ","
                       + rs1.getDouble("valor_almacen_venta") + "\n\n";
            }

            // 2. Leer las pólizas de ingresos
            texto += "POLIZA DE INGRESOS Y SALIDA DE ALMACEN\n";
            texto += "Folio,Fecha,Concepto,Cargo Caja,Abono Ventas,Cargo Costo,Abono Almacen,Ganancia\n";

            PreparedStatement ps2 = c.prepareStatement("SELECT * FROM vista_polizas_ingresos");
            ResultSet rs2 = ps2.executeQuery();
            while (rs2.next()) {
                texto += rs2.getString("folio_poliza") + ","
                       + rs2.getTimestamp("fecha") + ","
                       + rs2.getString("concepto").replace(",", " ") + ","
                       + rs2.getDouble("cargo_caja_bancos") + ","
                       + rs2.getDouble("abono_ventas") + ","
                       + rs2.getDouble("cargo_costo_ventas") + ","
                       + rs2.getDouble("abono_almacen") + ","
                       + rs2.getDouble("ganancia_neta") + "\n";
            }
        } catch (SQLException e) {
            System.err.println("Error al generar reporte: " + e.getMessage());
        }

        return texto; // Devuelve el archivo completo listo para escribirse en response.getWriter()
    }
}
