/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ApartadoDAO;
import dao.ProductoDAO;
import modelo.Apartado;
import modelo.Producto;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "EmpleadoServlet", urlPatterns = {"/empleado"})
public class EmpleadoServlet extends HttpServlet {

    private final ApartadoDAO apartadoDAO = new ApartadoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Apartado> lista = apartadoDAO.listarPendientes();
        request.setAttribute("listaApartados", lista);
        request.getRequestDispatcher("empleado.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");

        if ("cobrar".equals(accion)) {
            int idApartado = Integer.parseInt(request.getParameter("id_apartado"));
            int idProducto = Integer.parseInt(request.getParameter("id_producto"));
            apartadoDAO.cobrarApartado(idApartado, idProducto);
        } else if ("crear_producto".equals(accion)) {
            String nombre = request.getParameter("nombre");
            double precio = Double.parseDouble(request.getParameter("precio"));
            String categoria = request.getParameter("categoria");
            int stock = Integer.parseInt(request.getParameter("stock"));

            Producto nuevo = new Producto(0, nombre, precio, categoria, stock);
            productoDAO.insertarProducto(nuevo);
        }

        response.sendRedirect("empleado");
    }
}