package cl.duoc.dao;

import cl.duoc.model.Criatura;

import java.util.List;

public interface CriaturaDAO {

    List<Criatura> obtenerTodos() throws PersistenciaException;

    List<Criatura> obtenerPorHabitat(int idHabitat) throws PersistenciaException;

    void insertar(Criatura criatura) throws PersistenciaException;

    void actualizar(Criatura criatura) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}