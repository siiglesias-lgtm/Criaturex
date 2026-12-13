package cl.duoc.model;

import java.util.List;

public class Montana extends Criatura {

    public static final String HABITAT = "MONTANA";
    private static final double FACTOR_BASE = 0.5;
    public static final List<String> ROLES =
            List.of("CAZADOR", "PRESA", "CARRONERO");

    private String rol;

    public Montana(String nombre, String especie, String tipoAnimal,
                   double peso, boolean enPeligroExtincion, String rol) {
        super(nombre, especie, tipoAnimal, peso, enPeligroExtincion);
        setRol(rol);
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        if (rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el rol.");
        }
        String valor = rol.trim().toUpperCase();
        if (!ROLES.contains(valor)) {
            throw new IllegalArgumentException("Rol invalido: " + rol);
        }
        this.rol = valor;
    }

    @Override
    public String getHabitat() {
        return HABITAT;
    }

    @Override
    public String getDescripcionAdaptacion() {
        return "Rol: " + rol;
    }

    @Override
    public double calcularPoder() {
        double base = getPeso() * FACTOR_BASE;
        return switch (rol) {
            case "CAZADOR" -> base * 1.6;
            case "CARRONERO" -> base * 1.2;
            default -> base;
        };
    }
}