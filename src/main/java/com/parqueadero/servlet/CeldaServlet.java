package com.parqueadero.servlet;

import com.google.gson.Gson;
import com.parqueadero.dao.CeldaDAO;
import com.parqueadero.model.Celda;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/celdas")
public class CeldaServlet extends HttpServlet {

    private CeldaDAO celdaDAO = new CeldaDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String estado = req.getParameter("estado");
            List<Celda> celdas;

            if ("disponible".equals(estado)) {
                celdas = celdaDAO.listarDisponibles();
            } else {
                celdas = celdaDAO.listarTodos();
            }

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(celdas));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Celda celda = gson.fromJson(req.getReader(), Celda.class);
            celdaDAO.insertar(celda);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("celda", celda);

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Celda celda = gson.fromJson(req.getReader(), Celda.class);
            celdaDAO.actualizar(celda);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("celda", celda);

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            int id = Integer.parseInt(req.getParameter("id"));
            celdaDAO.eliminar(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);

            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(response));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
}
