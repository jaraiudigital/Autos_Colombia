package com.parqueadero.servlet;

import com.google.gson.Gson;
import com.parqueadero.dao.*;
import com.parqueadero.model.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@WebServlet("/api/salida")
public class SalidaServlet extends HttpServlet {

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
                        long horas = calcularHoras(registroActivo.getFechaEntrada(), new Date());
                        double valor = calcularValor(horas, vehiculo.getTipo());

                        response.put("registro", registroActivo);
                        response.put("vehiculo", vehiculo);
                        response.put("horas", horas);
                        response.put("valor", valor);
                    } else {
                        response.put("error", "No hay registro activo para este vehículo");
                    }
                } else {
                    response.put("error", "Vehículo no encontrado");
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
            double valorPagado = ((Double) requestData.get("valorPagado")).doubleValue();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);

            if (vehiculo == null) {
                resp.setStatus(400);
                resp.getWriter().write(gson.toJson(Map.of("error", "Vehículo no encontrado")));
                return;
            }

            Registro registroActivo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
            if (registroActivo == null) {
                resp.setStatus(400);
                resp.getWriter().write(gson.toJson(Map.of("error", "No hay registro activo para este vehículo")));
                return;
            }

            registroDAO.registrarSalida(registroActivo.getId(), valorPagado);
            celdaDAO.actualizarEstado(registroActivo.getCeldaId(), "disponible");

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Salida registrada exitosamente");

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));

        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    private long calcularHoras(Date entrada, Date salida) {
        long diffInMillis = salida.getTime() - entrada.getTime();
        return TimeUnit.MILLISECONDS.toHours(diffInMillis) + 1;
    }

    private double calcularValor(long horas, String tipo) {
        double valorHora = "carro".equalsIgnoreCase(tipo) ? 3000 : 1500;
        return horas * valorHora;
    }
}