package cl.duoc.repository;

import cl.duoc.dao.CriaturaDAO;
import cl.duoc.dao.PersistenciaException;
import cl.duoc.model.Criatura;

import java.util.List;

public class CriaturaRepository {

    private final CriaturaDAO dao;

    public CriaturaRepository(CriaturaDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.dao = dao;
    }

    public List<Criatura> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public List<Criatura> listarPorHabitat(int idHabitat) throws PersistenciaException {
        return dao.obtenerPorHabitat(idHabitat);
    }

    public void guardar(Criatura criatura) throws PersistenciaException {
        if (criatura == null) {
            throw new IllegalArgumentException("La criatura no puede ser nula.");
        }
        if (criatura.getId() == 0) {
            dao.insertar(criatura);   // nueva
        } else {
            dao.actualizar(criatura); // existente
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}