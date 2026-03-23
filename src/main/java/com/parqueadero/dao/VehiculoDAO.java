package com.parqueadero.dao;

import com.parqueadero.model.Vehiculo;
import com.parqueadero.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos ORDER BY placa";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vehiculos.add(new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("usuario_id")
                ));
            }
        }
        return vehiculos;
    }

    public List<Vehiculo> listarPorUsuario(int usuarioId) throws SQLException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM vehiculos WHERE usuario_id = ? ORDER BY placa";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                vehiculos.add(new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("usuario_id")
                ));
            }
        }
        return vehiculos;
    }

    public Vehiculo buscarPorPlaca(String placa) throws SQLException {
        String sql = "SELECT * FROM vehiculos WHERE placa = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, placa);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("usuario_id")
                );
            }
        }
        return null;
    }

    public void insertar(Vehiculo vehiculo) throws SQLException {
        String sql = "INSERT INTO vehiculos (placa, tipo, marca, modelo, usuario_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, vehiculo.getPlaca());
            pstmt.setString(2, vehiculo.getTipo());
            pstmt.setString(3, vehiculo.getMarca());
            pstmt.setString(4, vehiculo.getModelo());
            pstmt.setInt(5, vehiculo.getUsuarioId());

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                vehiculo.setId(rs.getInt(1));
            }
        }
    }

    public void actualizar(Vehiculo vehiculo) throws SQLException {
        String sql = "UPDATE vehiculos SET placa = ?, tipo = ?, marca = ?, modelo = ?, usuario_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, vehiculo.getPlaca());
            pstmt.setString(2, vehiculo.getTipo());
            pstmt.setString(3, vehiculo.getMarca());
            pstmt.setString(4, vehiculo.getModelo());
            pstmt.setInt(5, vehiculo.getUsuarioId());
            pstmt.setInt(6, vehiculo.getId());

            pstmt.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    // Agregar este método a VehiculoDAO.java
    public Vehiculo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM vehiculos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Vehiculo(
                        rs.getInt("id"),
                        rs.getString("placa"),
                        rs.getString("tipo"),
                        rs.getString("marca"),
                        rs.getString("modelo"),
                        rs.getInt("usuario_id")
                );
            }
        }
        return null;
    }
}