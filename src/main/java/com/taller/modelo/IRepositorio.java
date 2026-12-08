package com.taller.modelo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** CRUD básico. T = tipo de objeto, ID = tipo de su identificador (RUT, patente o número). */
public interface IRepositorio<T, ID> {
    void guardar(T t) throws SQLException;

    Optional<T> buscarPorId(ID id) throws SQLException;

    List<T> listarTodos() throws SQLException;

    void actualizar(T t) throws SQLException;

    void eliminar(ID id) throws SQLException;
}
