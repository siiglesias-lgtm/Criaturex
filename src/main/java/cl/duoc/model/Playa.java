package cl.duoc.model;

import java.util.List;

public class Playa extends Criatura {

    public static final String HABITAT = "PLAYA";
    private static final double FACTOR_BASE = 0.5;
    public static final List<String> RESPIRACIONES =
            List.of("FOSAS_NASALES", "BRANQUIAS");

    private String respiracion;

    public Playa(String nombre, String especie, String tipoAnimal,
                 double peso, boolean enPeligroExtincion, String respiracion) {
        super(nombre, especie, tipoAnimal, peso, enPeligroExtincion);
        setRespiracion(respiracion);
    }

    public String getRespiracion() {
        return respiracion;
    }

    public void setRespiracion(String respiracion) {
        if (respiracion == null || respiracion.isBlank()) {
            throw new IllegalArgumentException("Debe indicar la respiracion.");
        }
        String valor = respiracion.trim().toUpperCase();
        if (!RESPIRACIONES.contains(valor)) {
            throw new IllegalArgumentException("Respiracion invalida: " + respiracion);
        }
        this.respiracion = valor;
    }

    @Override
    public String getHabitat() {
        return HABITAT;
    }

    @Override
    public String getDescripcionAdaptacion() {
        return "Respiracion: " + respiracion;
    }

    @Override
    public double calcularPoder() {
        double base = getPeso() * FACTOR_BASE;
        return switch (respiracion) {
            case "BRANQUIAS" -> base * 1.4;
            default -> base * 1.1;
        };
    }
}