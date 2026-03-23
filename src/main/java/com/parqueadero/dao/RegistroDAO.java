package com.parqueadero.dao;

import com.parqueadero.model.Registro;
import com.parqueadero.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistroDAO {

    public List<Registro> listarActivos() throws SQLException {
        List<Registro> registros = new ArrayList<>();
        String sql = "SELECT * FROM registros WHERE estado = 'activo' ORDER BY fecha_entrada DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                registros.add(new Registro(
                        rs.getInt("id"),
                        rs.getInt("vehiculo_id"),
                        rs.getInt("celda_id"),
                        rs.getTimestamp("fecha_entrada"),
                        rs.getTimestamp("fecha_salida"),
                        rs.getDouble("valor_pagado"),
                        rs.getString("estado")
                ));
            }
        }
        return registros;
    }

    public Registro buscarActivoPorVehiculo(int vehiculoId) throws SQLException {
        String sql = "SELECT * FROM registros WHERE vehiculo_id = ? AND estado = 'activo'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, vehiculoId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Registro(
                        rs.getInt("id"),
                        rs.getInt("vehiculo_id"),
                        rs.getInt("celda_id"),
                        rs.getTimestamp("fecha_entrada"),
                        rs.getTimestamp("fecha_salida"),
                        rs.getDouble("valor_pagado"),
                        rs.getString("estado")
                );
            }
        }
        return null;
    }

    public void registrarEntrada(Registro registro) throws SQLException {
        String sql = "INSERT INTO registros (vehiculo_id, celda_id, fecha_entrada, estado) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, registro.getVehiculoId());
            pstmt.setInt(2, registro.getCeldaId());
            pstmt.setTimestamp(3, new Timestamp(registro.getFechaEntrada().getTime()));
            pstmt.setString(4, "activo");

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                registro.setId(rs.getInt(1));
            }
        }
    }

    public void registrarSalida(int registroId, double valorPagado) throws SQLException {
        String sql = "UPDATE registros SET fecha_salida = ?, valor_pagado = ?, estado = 'completado' WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, new Timestamp(new java.util.Date().getTime()));
            pstmt.setDouble(2, valorPagado);
            pstmt.setInt(3, registroId);

            pstmt.executeUpdate();
        }
    }

    public List<Registro> listarHistorial() throws SQLException {
        List<Registro> registros = new ArrayList<>();
        String sql = "SELECT * FROM registros WHERE estado = 'completado' ORDER BY fecha_salida DESC LIMIT 100";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                registros.add(new Registro(
                        rs.getInt("id"),
                        rs.getInt("vehiculo_id"),
                        rs.getInt("celda_id"),
                        rs.getTimestamp("fecha_entrada"),
                        rs.getTimestamp("fecha_salida"),
                        rs.getDouble("valor_pagado"),
                        rs.getString("estado")
                ));
            }
        }
        return registros;
    }
}