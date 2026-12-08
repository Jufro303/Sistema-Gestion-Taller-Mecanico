package com.taller.persistencia;

import com.taller.modelo.Cliente;
import com.taller.modelo.IRepositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO implements IRepositorio<Cliente, String> {
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    @Override
    public void guardar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre, telefono, correo, direccion) VALUES (?,?,?,?,?)";
        try (Connection con = ConexionMySQL.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.setString(5, c.getDireccion());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.obtener();
             ResultSet rs = con.createStatement().executeQuery(
                     "SELECT rut, nombre, telefono, correo, direccion FROM clientes ORDER BY nombre")) {
            while (rs.next()) {
                Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"),
                        rs.getString("correo"), rs.getString("direccion"));
                vehiculoDAO.listarPorCliente(c.getRut()).forEach(c::agregarVehiculo);
                lista.add(c);
            }
        }
        return lista;
    }

    @Override
    public Optional<Cliente> buscarPorId(String rut) throws SQLException {
        return listarTodos().stream().filter(c -> c.getRut().equals(rut)).findFirst();
    }

    @Override
    public void actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, telefono=?, correo=?, direccion=? WHERE rut=?";
        try (Connection con = ConexionMySQL.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getCorreo());
            ps.setString(4, c.getDireccion());
            ps.setString(5, c.getRut());
            ps.executeUpdate();
        }
    }

    /** Sus vehículos NO se borran: en la base queda cliente_rut = NULL (agregación). */
    @Override
    public void eliminar(String rut) throws SQLException {
        try (Connection con = ConexionMySQL.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE rut = ?")) {
            ps.setString(1, rut);
            ps.executeUpdate();
        }
    }
}
