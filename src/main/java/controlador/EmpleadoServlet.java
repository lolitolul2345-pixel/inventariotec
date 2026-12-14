/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import dao.ApartadoDAO;
import dao.ProductoDAO;
import dao.TransaccionDAO;
import modelo.Apartado;
import modelo.Producto;
import modelo.Transaccion;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;


@WebServlet(name = "EmpleadoServlet", urlPatterns = {"/empleado"})
public class EmpleadoServlet extends HttpServlet {

    private final ApartadoDAO apartadoDAO = new ApartadoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final TransaccionDAO transaccionDAO = new TransaccionDAO();

    private static final String USER_DEFAULT = "admin";
    private static final String PASS_DEFAULT = "1234";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (Boolean.TRUE.equals(session.getAttribute("logueado"))) {
            List<Apartado> lista = apartadoDAO.listarPendientes();//Apartados por cobrar
            List<Transaccion> listaTransacciones = transaccionDAO.listarTodas();//Historial

            request.setAttribute("listaApartados", lista);//Se envia a empleado.jsp
            request.setAttribute("listaTransacciones", listaTransacciones);
        }
        request.getRequestDispatcher("empleado.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String accion = request.getParameter("accion");

        if ("login".equals(accion)) {
            String user = request.getParameter("usuario");
            String pass = request.getParameter("password");
            if (USER_DEFAULT.equals(user) && PASS_DEFAULT.equals(pass)) {
                session.setAttribute("logueado", true);
                session.setAttribute("usuarioNombre", user);
            } else {
                request.setAttribute("errorLogin", "Usuario o contraseña incorrectos");
                request.getRequestDispatcher("empleado.jsp").forward(request, response);
                return;
            }
        } else if ("logout".equals(accion)) {
            session.invalidate();
        }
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
        } else if ("descargar_contabilidad".equals(accion)) {
            String contenidoCSV = apartadoDAO.generarReporteContableCSV();
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"reporte_contable_LC.csv\"");
            response.getWriter().write(contenidoCSV);
            return;
        }
        response.sendRedirect("empleado");
    }
}