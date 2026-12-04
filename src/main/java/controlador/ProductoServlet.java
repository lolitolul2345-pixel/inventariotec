/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ApartadoDAO;
import dao.ProductoDAO;
import modelo.Producto;
import dao.TransaccionDAO;
import modelo.Transaccion;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ProductoServlet", urlPatterns = {"/catalogo"})
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ApartadoDAO apartadoDAO = new ApartadoDAO();
    private final TransaccionDAO transaccionDAO = new TransaccionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. Obtener la lista de productos desde Supabase usando el DAO
        List<Producto> lista = productoDAO.listarTodos();

        // 2. Adjuntar la lista a la petición para que el JSP la pueda leer
        request.setAttribute("listaProductos", lista);

        // 3. Reenviar la petición a la vista cliente.jsp
        List<Transaccion> listaTransacciones = transaccionDAO.listarTodas();
request.setAttribute("listaTransacciones", listaTransacciones);
        request.getRequestDispatcher("cliente.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");

        // Si el cliente envía el formulario para apartar un producto
        if ("apartar".equals(accion)) {
            String idProdStr = request.getParameter("id_producto");
            String cliente = request.getParameter("cliente");

            if (idProdStr != null && cliente != null && !cliente.trim().isEmpty()) {
                int idProd = Integer.parseInt(idProdStr);
                apartadoDAO.registrarApartado(idProd, cliente.trim());
            }
        }

        // Redirigir de nuevo a la ruta /catalogo para recargar los datos limpios
        response.sendRedirect("catalogo");
    }
}
