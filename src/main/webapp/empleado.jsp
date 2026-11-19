<%-- 
    Document   : Empleado
    Created on : Oct 11, 2026, 8:05:08 PM
    Author     : lolit
--%>
<%@page import="java.util.List, modelo.Apartado"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>Panel de Empleado - Pedidos</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 30px; background-color: #f9f9f9; }
        h2 { color: #333; }
        table { border-collapse: collapse; width: 100%; max-width: 950px; background: white; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #343a40; color: white; }
        tr:nth-child(even) { background-color: #f8f9fa; }
        .pagar-btn { background-color: #28a745; color: white; border: none; padding: 8px 14px; border-radius: 4px; cursor: pointer; font-weight: bold; }
        .pagar-btn:hover { background-color: #218838; }
        .badge-cat { background: #17a2b8; color: white; padding: 3px 8px; border-radius: 3px; font-size: 0.85em; }
    </style>
</head>
<body>
    <h2>Panel de Mostrador - Apartados Pendientes</h2>
<hr style="margin: 40px 0 25px 0; border: 0; border-top: 1px solid #ddd;">

<div style="display: flex; justify-content: space-between; align-items: center; max-width: 950px;">
    <h3>Registrar Nuevo Producto al Inventario</h3>
    <a href="catalogo" style="text-decoration: none; color: #007bff; font-weight: bold;">← Volver al Catálogo</a>
</div>

<form action="empleado" method="POST" style="background: white; padding: 20px; border-radius: 6px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); max-width: 950px; display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)) 120px; gap: 12px; align-items: end;">
    <input type="hidden" name="accion" value="crear_producto">
    
    <div>
        <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Nombre:</label>
        <input type="text" name="nombre" required placeholder="Ej. Cable HDMI 2m" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
    </div>

    <div>
        <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Precio ($):</label>
        <input type="number" step="0.01" name="precio" required placeholder="0.00" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
    </div>

    <div>
        <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Categoría:</label>
        <input type="text" name="categoria" required placeholder="Ej. Accesorios" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
    </div>

    <div>
        <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Stock Inicial:</label>
        <input type="number" name="stock" required min="1" placeholder="Cantidad" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
    </div>

    <div>
        <button type="submit" style="width: 100%; background-color: #007bff; color: white; border: none; padding: 9px; border-radius: 4px; cursor: pointer; font-weight: bold;">
            Guardar
        </button>
    </div>
</form>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Cliente</th>
                <th>Producto</th>
                <th>Categoría</th>
                <th>Precio</th>
                <th>Stock Actual</th>
                <th>Hora Límite</th>
                <th>Acción</th>
            </tr>
        </thead>
        <tbody>
            <%
                // Recuperamos la lista de objetos Apartado enviada por EmpleadoServlet
                List<Apartado> lista = (List<Apartado>) request.getAttribute("listaApartados");

                if (lista != null && !lista.isEmpty()) {
                    for (Apartado a : lista) {
            %>
            <tr>
                <td><%= a.getId() %></td>
                <td><strong><%= a.getNombreCliente() %></strong></td>
                <td><%= a.getProducto().getNombre() %></td>
                <td><span class="badge-cat"><%= a.getProducto().getCategoria() %></span></td>
                <td>$<%= String.format(java.util.Locale.US, "%.2f", a.getProducto().getPrecio()) %></td>
                <td><%= a.getProducto().getStock() %></td>
                <td><%= a.getFechaLimite() %></td>
                <td>
                    <!-- Formulario apunta al Servlet /empleado -->
                    <form action="empleado" method="POST">
                        <input type="hidden" name="accion" value="cobrar">
                        <input type="hidden" name="id_apartado" value="<%= a.getId() %>">
                        <input type="hidden" name="id_producto" value="<%= a.getProducto().getId() %>">
                        <button class="pagar-btn" type="submit">Cobrar y Descontar</button>
                    </form>
                </td>
            </tr>
            <%
                    }
                } else {
            %>
            <tr>
                <td colspan="8" style="text-align:center;">No hay apartados pendientes por cobrar.</td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>
</body>
</html>