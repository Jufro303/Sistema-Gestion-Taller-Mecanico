package com.taller.persistencia;

import com.taller.excepciones.PatenteInvalidaException;
import com.taller.modelo.Auto;
import com.taller.modelo.IRepositorio;
import com.taller.modelo.Moto;
import com.taller.modelo.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculoDAO implements IRepositorio<Vehiculo, String> {
    private static final String SELECT =
            "SELECT patente, tipo, marca, modelo, anio, puertas, cilindrada, cliente_rut FROM vehiculos";

    @Override
    public void guardar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculos (patente, tipo, marca, modelo, anio, puertas, cilindrada, cliente_rut) "
                + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = ConexionMySQL.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPatente());
            ps.setString(2, v.getTipo());
            ps.setString(3, v.getMarca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAnio());
            ps.setNull(6, Types.INTEGER);
            ps.setNull(7, Types.INTEGER);
            if (v instanceof Auto a) {
                ps.setInt(6, a.getPuertas());
            } else if (v instanceof Moto m) {
                ps.setInt(7, m.getCilindrada());
            }
            ps.setString(8, v.getRutDueno());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Vehiculo> listarTodos() throws SQLException {
        return consultar(SELECT + " ORDER BY patente", null);
    }

    public List<Vehiculo> listarPorCliente(String rut) throws SQLException {
        return consultar(SELECT + " WHERE cliente_rut = ? ORDER BY patente", rut);
    }

    @Override
    public Optional<Vehiculo> buscarPorId(String patente) throws SQLException {
        return listarTodos().stream().filter(v -> v.getPatente().equals(patente)).findFirst();
    }

    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculos SET marca=?, modelo=?, anio=? WHERE patente=?";
        try (Connection con = ConexionMySQL.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getMarca());
            ps.setString(2, v.getModelo());
            ps.setInt(3, v.getAnio());
            ps.setString(4, v.getPatente());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String patente) throws SQLException {
        try (Connection con = ConexionMySQL.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM vehiculos WHERE patente = ?")) {
            ps.setString(1, patente);
            ps.executeUpdate();
        }
    }

    private List<Vehiculo> consultar(String sql, String parametro) throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vehiculo v = "AUTO".equals(rs.getString("tipo"))
                            ? new Auto(rs.getString("patente"), rs.getString("marca"), rs.getString("modelo"),
                                    rs.getInt("anio"), rs.getInt("puertas"))
                            : new Moto(rs.getString("patente"), rs.getString("marca"), rs.getString("modelo"),
                                    rs.getInt("anio"), rs.getInt("cilindrada"));
                    v.setRutDueno(rs.getString("cliente_rut"));
                    lista.add(v);
                }
            }
        } catch (PatenteInvalidaException e) {
            throw new SQLException("Hay una patente inválida guardada en la base de datos.", e);
        }
        return lista;
    }
}
