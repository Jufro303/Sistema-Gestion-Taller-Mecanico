package com.taller.persistencia;

import com.taller.excepciones.PresupuestoInvalidoException;
import com.taller.modelo.DetalleServicio;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.IRepositorio;
import com.taller.modelo.OrdenReparacion;
import com.taller.modelo.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Guarda la orden y sus detalles juntos, en una sola transacción. */
public class OrdenDAO implements IRepositorio<OrdenReparacion, Integer> {
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    @Override
    public void guardar(OrdenReparacion o) throws SQLException {
        try (Connection con = ConexionMySQL.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO ordenes_reparacion (estado, patente) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, o.getEstado().name());
                ps.setString(2, o.getVehiculo().getPatente());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    o.setId(keys.getInt(1));
                }
                guardarDetalles(con, o);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<OrdenReparacion> listarTodos() throws SQLException {
        Map<String, Vehiculo> vehiculos = vehiculoDAO.listarTodos().stream()
                .collect(Collectors.toMap(Vehiculo::getPatente, Function.identity()));
        List<OrdenReparacion> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.obtener();
             ResultSet rs = con.createStatement().executeQuery(
                     "SELECT id, estado, patente FROM ordenes_reparacion ORDER BY id")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                lista.add(new OrdenReparacion(id, vehiculos.get(rs.getString("patente")),
                        EstadoOrden.valueOf(rs.getString("estado")), leerDetalles(con, id)));
            }
        }
        return lista;
    }

    @Override
    public Optional<OrdenReparacion> buscarPorId(Integer id) throws SQLException {
        return listarTodos().stream().filter(o -> o.getId() == id).findFirst();
    }

    @Override
    public void actualizar(OrdenReparacion o) throws SQLException {
        try (Connection con = ConexionMySQL.obtener()) {
            con.setAutoCommit(false);
            try (PreparedStatement upd = con.prepareStatement("UPDATE ordenes_reparacion SET estado=? WHERE id=?");
                 PreparedStatement del = con.prepareStatement("DELETE FROM detalles_servicio WHERE orden_id=?")) {
                upd.setString(1, o.getEstado().name());
                upd.setInt(2, o.getId());
                upd.executeUpdate();
                del.setInt(1, o.getId());
                del.executeUpdate();
                guardarDetalles(con, o);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** MySQL borra también los detalles de la orden (ON DELETE CASCADE). */
    @Override
    public void eliminar(Integer id) throws SQLException {
        try (Connection con = ConexionMySQL.obtener();
             PreparedStatement ps = con.prepareStatement("DELETE FROM ordenes_reparacion WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void guardarDetalles(Connection con, OrdenReparacion o) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO detalles_servicio (orden_id, descripcion, precio) VALUES (?,?,?)")) {
            for (DetalleServicio d : o.getDetalles()) {
                ps.setInt(1, o.getId());
                ps.setString(2, d.getDescripcion());
                ps.setDouble(3, d.getPrecio());
                ps.executeUpdate();
            }
        }
    }

    private List<DetalleServicio> leerDetalles(Connection con, int idOrden) throws SQLException {
        List<DetalleServicio> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT descripcion, precio FROM detalles_servicio WHERE orden_id = ? ORDER BY id")) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new DetalleServicio(rs.getString("descripcion"), rs.getDouble("precio")));
                }
            }
        } catch (PresupuestoInvalidoException e) {
            throw new SQLException("Hay un detalle inválido guardado en la base de datos.", e);
        }
        return lista;
    }
}
