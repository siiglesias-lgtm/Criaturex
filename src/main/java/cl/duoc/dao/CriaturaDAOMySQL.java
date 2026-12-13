package cl.duoc.dao;

import cl.duoc.conexion.ConexionBD;
import cl.duoc.model.Bosque;
import cl.duoc.model.Criatura;
import cl.duoc.model.Montana;
import cl.duoc.model.Playa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CriaturaDAOMySQL implements CriaturaDAO {

    private static final String SELECT_BASE =
            "SELECT id, id_habitat, nombre, especie, tipo_animal, peso, "
                    + "en_peligro_extincion, alimentacion, rol, respiracion FROM criatura ";

    @Override
    public List<Criatura> obtenerTodos() throws PersistenciaException {
        return consultar(SELECT_BASE + "ORDER BY id", null);
    }

    @Override
    public List<Criatura> obtenerPorHabitat(int idHabitat) throws PersistenciaException {
        if (idHabitat < 1 || idHabitat > 3) {
            throw new PersistenciaException("Hábitat inválido: " + idHabitat);
        }
        return consultar(SELECT_BASE + "WHERE id_habitat = ? ORDER BY id", idHabitat);
    }

    private List<Criatura> consultar(String sql, Integer idHabitat) throws PersistenciaException {
        List<Criatura> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (idHabitat != null) {
                ps.setInt(1, idHabitat);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las criaturas: " + e.getMessage(), e);
        }
    }

    private Criatura mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int idHabitat = rs.getInt("id_habitat");
        String nombre = rs.getString("nombre");
        String especie = rs.getString("especie");
        String tipoAnimal = rs.getString("tipo_animal");
        double peso = rs.getDouble("peso");
        boolean peligro = rs.getBoolean("en_peligro_extincion");

        Criatura criatura;
        switch (idHabitat) {
            case 1 -> criatura = new Bosque(nombre, especie, tipoAnimal, peso, peligro,
                    rs.getString("alimentacion"));
            case 2 -> criatura = new Montana(nombre, especie, tipoAnimal, peso, peligro,
                    rs.getString("rol"));
            case 3 -> criatura = new Playa(nombre, especie, tipoAnimal, peso, peligro,
                    rs.getString("respiracion"));
            default -> throw new SQLException("Hábitat desconocido en la base: " + idHabitat);
        }
        criatura.setId(id);
        return criatura;
    }

    @Override
    public void insertar(Criatura criatura) throws PersistenciaException {
        String sql = "INSERT INTO criatura (id_habitat, nombre, especie, tipo_animal, peso, "
                + "en_peligro_extincion, alimentacion, rol, respiracion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, criatura);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    criatura.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la criatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Criatura criatura) throws PersistenciaException {
        if (criatura.getId() <= 0) {
            throw new PersistenciaException("La criatura no tiene un identificador válido para actualizar.");
        }
        String sql = "UPDATE criatura SET id_habitat = ?, nombre = ?, especie = ?, tipo_animal = ?, "
                + "peso = ?, en_peligro_extincion = ?, alimentacion = ?, rol = ?, respiracion = ? "
                + "WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            cargarParametros(ps, criatura);
            ps.setInt(10, criatura.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la criatura con id " + criatura.getId() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la criatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar: " + id);
        }
        String sql = "DELETE FROM criatura WHERE id = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la criatura con id " + id + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la criatura: " + e.getMessage(), e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Criatura criatura) throws SQLException {
        ps.setString(2, criatura.getNombre());
        ps.setString(3, criatura.getEspecie());
        ps.setString(4, criatura.getTipoAnimal());
        ps.setDouble(5, criatura.getPeso());
        ps.setBoolean(6, criatura.isEnPeligroExtincion());

        if (criatura instanceof Bosque bosque) {
            ps.setInt(1, 1);
            ps.setString(7, bosque.getAlimentacion());
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
        } else if (criatura instanceof Montana montana) {
            ps.setInt(1, 2);
            ps.setNull(7, Types.VARCHAR);
            ps.setString(8, montana.getRol());
            ps.setNull(9, Types.VARCHAR);
        } else if (criatura instanceof Playa playa) {
            ps.setInt(1, 3);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, playa.getRespiracion());
        } else {
            throw new SQLException("Tipo de criatura no soportado: "
                    + criatura.getClass().getSimpleName());
        }
    }
}