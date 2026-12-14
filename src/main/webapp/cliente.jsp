<%-- 
    Document   : Cliente
    Created on : Oct 11, 2026, 8:04:58 PM
    Author     : lolit
--%>
<%@page import="java.util.List, modelo.Producto, dao.ProductoDAO"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Catálogo de Productos - Tienda</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background-color: #f9f9f9; }
        h2 { color: #333; }
        table { border-collapse: collapse; width: 100%; max-width: 850px; background: white; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #007bff; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .agotado { color: #e00b20; font-weight: bold; }
        .badge { background: #6c757d; color: white; padding: 4px 8px; border-radius: 4px; font-size: 0.85em; }
        button { background-color: #28a745; color: white; border: none; padding: 6px 12px; border-radius: 4px; cursor: pointer; }
        button:hover { background-color: #218838; }
        input[type="text"] { padding: 5px; border: 1px solid #ccc; border-radius: 4px; }
    </style>
</head>
<body>
    <div style="display: flex; justify-content: space-between; align-items: center; max-width: 850px; margin-bottom: 20px;">
        <h2 style="margin: 0;">Catálogo de Stock Disponible</h2>
        <a href="empleado" style="text-decoration: none; background-color: #343a40; color: white; padding: 8px 14px; border-radius: 4px; font-weight: bold; font-size: 0.9em;">
            Acceso Empleados
        </a>
    </div>

    <table>
        <thead>
            <tr>
                <th>Producto</th>
                <th>Precio</th>
                <th>Categoría</th>
                <th>Stock</th>
                <th>Acción</th>
            </tr>
        </thead>
        <tbody>
            <%
                List<Producto> lista = (List<Producto>) request.getAttribute("listaProductos"); <!--Recibe la lista-->
                if (lista == null) lista = new ProductoDAO().listarTodos(); <!--si no llegó la consulta-->

                if (lista != null && !lista.isEmpty()) { <!--Revisa que tenga elementos-->
                    for (Producto p : lista) {<!--Recorre producto por producto-->
            %>
            <tr>
                <td><strong><%= p.getNombre() %></strong></td>
                <td>$<%= String.format(java.util.Locale.US, "%.2f", p.getPrecio()) %></td>
                <td><span class="badge"><%= p.getCategoria() %></span></td>
                <td><%= p.getStock() %></td>
                <td>
                    <% if (p.tieneStock()) { %>
                        <form action="catalogo" method="POST" style="display:flex; gap: 6px;">
                            <input type="hidden" name="accion" value="apartar">
                            <input type="hidden" name="id_producto" value="<%= p.getId() %>">
                            <input type="text" name="cliente" placeholder="Tu nombre" required>
                            <button type="submit">Apartar (30 min)</button>
                        </form>
                    <% } else { %> <!--Lista vacia: se muestra un aviso-->
                        <span class="agotado">Agotado</span>
                    <% } %>
                </td>
            </tr>
            <%
                    }
                } else {
            %>
            <tr>
                <td colspan="5" style="text-align:center;">No hay productos disponibles en este momento.</td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>
</body>
</html>