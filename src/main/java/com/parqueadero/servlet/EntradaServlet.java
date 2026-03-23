package com.parqueadero.servlet;

import com.google.gson.Gson;
import com.parqueadero.dao.*;
import com.parqueadero.model.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/entrada")
public class EntradaServlet extends HttpServlet {

    private VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private RegistroDAO registroDAO = new RegistroDAO();
    private CeldaDAO celdaDAO = new CeldaDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String placa = req.getParameter("placa");

        try {
            Map<String, Object> response = new HashMap<>();

            if (placa != null) {
                Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);
                if (vehiculo != null) {
                    Registro registroActivo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
                    if (registroActivo != null) {
                        response.put("error", "El vehículo ya se encuentra en el parqueadero");
                        response.put("vehiculo", vehiculo);
                    } else {
                        response.put("vehiculo", vehiculo);
                        List<Celda> celdasDisponibles = celdaDAO.listarDisponibles();
                        response.put("celdasDisponibles", celdasDisponibles);
                    }
                } else {
                    response.put("error", "Vehículo no registrado");
                }
            }

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Map<String, Object> requestData = gson.fromJson(req.getReader(), Map.class);
            String placa = (String) requestData.get("placa");
            int celdaId = ((Double) requestData.get("celdaId")).intValue();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);

            if (vehiculo == null) {
                resp.setStatus(400);
                resp.getWriter().write(gson.toJson(Map.of("error", "Vehículo no encontrado")));
                return;
            }

            Registro registroActivo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
            if (registroActivo != null) {
                resp.setStatus(400);
                resp.getWriter().write(gson.toJson(Map.of("error", "Vehículo ya se encuentra en el parqueadero")));
                return;
            }

            Celda celda = celdaDAO.buscarPorId(celdaId);
            if (celda == null || !"disponible".equals(celda.getEstado())) {
                resp.setStatus(400);
                resp.getWriter().write(gson.toJson(Map.of("error", "Celda no disponible")));
                return;
            }

            Registro registro = new Registro();
            registro.setVehiculoId(vehiculo.getId());
            registro.setCeldaId(celdaId);
            registro.setFechaEntrada(new Date());
            registro.setEstado("activo");

            registroDAO.registrarEntrada(registro);
            celdaDAO.actualizarEstado(celdaId, "ocupado");

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Entrada registrada exitosamente");
            response.put("registro", registro);

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
}