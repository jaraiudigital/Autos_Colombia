package com.parqueadero.servlet;

import com.google.gson.Gson;
import com.parqueadero.dao.UsuarioDAO;
import com.parqueadero.model.Usuario;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/usuarios")
public class UsuarioServlet extends HttpServlet {

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            resp.setContentType("application/json");
            resp.getWriter().write(gson.toJson(usuarios));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write(gson.toJson(Map.of("error", e.getMessage())));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Usuario usuario = gson.fromJson(req.getReader(), Usuario.class);
            usuarioDAO.insertar(usuario);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("usuario", usuario);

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
            Usuario usuario = gson.fromJson(req.getReader(), Usuario.class);
            usuarioDAO.actualizar(usuario);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("usuario", usuario);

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
            usuarioDAO.eliminar(id);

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
