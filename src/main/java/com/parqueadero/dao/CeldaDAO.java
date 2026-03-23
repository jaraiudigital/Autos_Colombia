package com.parqueadero.dao;

import com.parqueadero.model.Celda;
import com.parqueadero.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CeldaDAO {

    public List<Celda> listarTodos() throws SQLException {
        List<Celda> celdas = new ArrayList<>();
        String sql = "SELECT * FROM celdas ORDER BY codigo";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                celdas.add(new Celda(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        rs.getString("ubicacion")
                ));
            }
        }
        return celdas;
    }

    public List<Celda> listarDisponibles() throws SQLException {
        List<Celda> celdas = new ArrayList<>();
        String sql = "SELECT * FROM celdas WHERE estado = 'disponible' ORDER BY codigo";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                celdas.add(new Celda(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        rs.getString("ubicacion")
                ));
            }
        }
        return celdas;
    }

    public Celda buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM celdas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Celda(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("tipo"),
                        rs.getString("estado"),
                        rs.getString("ubicacion")
                );
            }
        }
        return null;
    }

    public void insertar(Celda celda) throws SQLException {
        String sql = "INSERT INTO celdas (codigo, tipo, estado, ubicacion) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, celda.getCodigo());
            pstmt.setString(2, celda.getTipo());
            pstmt.setString(3, celda.getEstado());
            pstmt.setString(4, celda.getUbicacion());

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                celda.setId(rs.getInt(1));
            }
        }
    }

    public void actualizarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE celdas SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, estado);
            pstmt.setInt(2, id);

            pstmt.executeUpdate();
        }
    }

    public void actualizar(Celda celda) throws SQLException {
        String sql = "UPDATE celdas SET codigo = ?, tipo = ?, estado = ?, ubicacion = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, celda.getCodigo());
            pstmt.setString(2, celda.getTipo());
            pstmt.setString(3, celda.getEstado());
            pstmt.setString(4, celda.getUbicacion());
            pstmt.setInt(5, celda.getId());

            pstmt.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM celdas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}