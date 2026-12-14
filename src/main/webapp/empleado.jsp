<%-- 
    Document   : Empleado
    Created on : Oct 11, 2026, 8:05:08 PM
    Author     : lolit
--%>
<%@page import="java.util.List, java.text.SimpleDateFormat, modelo.Apartado, modelo.Transaccion, dao.TransaccionDAO"%>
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
    
    <% Boolean logueado = (Boolean) session.getAttribute("logueado");
    if (logueado == null || !logueado) {%>
    <!-- PANTALLA DE LOGIN (Si no ha iniciado sesión) -->
    <div class="login-box">
        <h2 style="margin-top:0; text-align:center;">Acceso Empleados</h2>
        <% if (request.getAttribute("errorLogin") != null) { %>
            <p style="color: #dc3545; font-size: 0.9em; text-align: center; font-weight: bold;">
                <%= request.getAttribute("errorLogin") %>
            </p>
        <% } %>
        <form action="empleado" method="POST">
            <input type="hidden" name="accion" value="login">
            <label>Usuario:</label>
            <input type="text" name="usuario" required placeholder="Ej. admin">
            
            <label>Contraseña:</label>
            <input type="password" name="password" required placeholder="••••">
            
            <button type="submit" class="login-btn">Ingresar</button>
        </form>
        <div style="text-align:center; margin-top:15px;">
            <a href="catalogo" style="text-decoration:none; color:#007bff; font-size:0.9em;">← Volver al Catálogo</a>
        </div>
    </div>
        <% } else { %>
    <!-- PANEL DE EMPLEADO (Si ya inició sesión) -->
    <div style="display: flex; justify-content: space-between; align-items: center; max-width: 950px;">
        <h2>Panel de Mostrador - Apartados Pendientes</h2>
    </div>
    <div style="display: flex; gap: 10px;">
            <form action="empleado" method="POST" style="margin:0;">
                <input type="hidden" name="accion" value="descargar_contabilidad">
                <button type="submit" style="background:#198754; color:white; border:none; padding:7px 14px; border-radius:4px; cursor:pointer; font-weight:bold;">
                    Descargar Reporte Contable
                </button>
            </form>
            <form action="empleado" method="POST" style="margin:0;">
                <input type="hidden" name="accion" value="logout">
                <button type="submit" style="background:#dc3545; color:white; border:none; padding:7px 12px; border-radius:4px; cursor:pointer;">
                    Cerrar Sesión
                </button>
            </form>
        </div>
  <hr style="margin: 20px 0 25px 0; border: 0; border-top: 1px solid #ddd;">

    <div style="display: flex; justify-content: space-between; align-items: center; max-width: 950px;">
        <h3>Registrar Nuevo Producto al Inventario</h3>
        <a href="catalogo" style="text-decoration: none; color: #007bff; font-weight: bold;">← Volver al Catálogo</a>
    </div>
<!-- El formulario envía los datos vía POST hacia EmpleadoServlet (/empleado) -->
<form action="empleado" method="POST" style="background: white; padding: 20px; border-radius: 6px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); max-width: 950px; display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; align-items: end; margin-bottom: 25px;">
        <!-- Campo oculto que indica al Servlet qué operación ejecutar -->
        <input type="hidden" name="accion" value="crear_producto"><!-- Nombre del artículo -->
        
        <div>
            <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Nombre:</label>
            <input type="text" name="nombre" required placeholder="Ej. Cable HDMI 2m" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
        </div>

        <!-- Precio unitario -->
        <div>
            <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Precio ($):</label>
            <input type="number" step="0.01" name="precio" required placeholder="0.00" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
        </div>

        <!-- Categoría en almacén -->
        <div>
            <label style="display:block; font-size: 0.85em; font-weight: bold; margin-bottom: 4px;">Categoría:</label>
            <input type="text" name="categoria" required placeholder="Ej. Accesorios" style="width: 100%; padding: 7px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box;">
        </div>
<!-- Cantidad disponible -->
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
                List<Apartado> lista = (List<Apartado>) request.getAttribute("listaApartados");
                if (lista != null && !lista.isEmpty()) { //Verifica que haya pendientes
                    for (Apartado a : lista) { //recorre cada apartado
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
                    <form action="empleado" method="POST">
                        <input type="hidden" name="accion" value="cobrar">
                        <input type="hidden" name="id_apartado" value="<%= a.getId() %>">
                        <input type="hidden" name="id_producto" value="<%= a.getProducto().getId() %>">
                        <button class="pagar-btn" type="submit">Cobrar y descontar</button>
                    </form>
                </td>
            </tr>
            <%
                    }
                } else {
            %>
            <tr>
                <td colspan="8" style="text-align:center;">No hay ningún apartado pendiente por cobrar.</td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>

    <!-- EXTRA: Historial General de Transacciones -->
    <hr style="margin: 30px 0 20px 0; border: 0; border-top: 1px solid #ddd; max-width: 950px;">
    <h3 style="max-width: 950px;">Historial General de Transacciones</h3>

    <table>
        <thead>
            <tr>
                <th style="background-color: #007bff;">Usuario</th>
                <th style="background-color: #007bff;">Producto</th>
                <th style="background-color: #007bff;">Cantidad</th>
                <th style="background-color: #007bff;">Total</th>
                <th style="background-color: #007bff;">Fecha</th>
            </tr>
        </thead>
        <tbody>
            <%
                List<Transaccion> listaTransacciones = (List<Transaccion>) request.getAttribute("listaTransacciones");
                if (listaTransacciones == null) listaTransacciones = new TransaccionDAO().listarTodas();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");//Formato de fecha

                if (listaTransacciones != null && !listaTransacciones.isEmpty()) {
                    for (Transaccion t : listaTransacciones) { //Recorre cada venta
            %>
            <tr>
                <td><strong><%= t.getUsuario() %></strong></td>
                <td><%= t.getNombreProducto() %></td>
                <td><%= t.getCantidad() %></td>
                <td>$<%= String.format(java.util.Locale.US, "%.2f", t.getTotal()) %></td>
                <td><%= (t.getFecha() != null) ? sdf.format(t.getFecha()) : "-" %></td>
            </tr>
            <%
                    }
                } else {
            %>
            <tr>
                <td colspan="5" style="text-align:center;">No hay transacciones registradas por el momento.</td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>
<% } %>

</body>
</html>