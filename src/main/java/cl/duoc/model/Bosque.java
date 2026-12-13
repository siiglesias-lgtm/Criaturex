package cl.duoc.model;

import java.util.List;

public class Bosque extends Criatura {

    public static final String HABITAT = "BOSQUE";
    private static final double FACTOR_BASE = 0.5;
    public static final List<String> ALIMENTACIONES =
            List.of("HERBIVORO", "CARNIVORO", "OMNIVORO");

    private String alimentacion;

    public Bosque(String nombre, String especie, String tipoAnimal,
                  double peso, boolean enPeligroExtincion, String alimentacion) {
        super(nombre, especie, tipoAnimal, peso, enPeligroExtincion);
        setAlimentacion(alimentacion);
    }

    public String getAlimentacion() {
        return alimentacion;
    }

    public void setAlimentacion(String alimentacion) {
        if (alimentacion == null || alimentacion.isBlank()) {
            throw new IllegalArgumentException("Debe indicar la alimentacion.");
        }
        String valor = alimentacion.trim().toUpperCase();
        if (!ALIMENTACIONES.contains(valor)) {
            throw new IllegalArgumentException("Alimentacion invalida: " + alimentacion);
        }
        this.alimentacion = valor;
    }

    @Override
    public String getHabitat() {
        return HABITAT;
    }

    @Override
    public String getDescripcionAdaptacion() {
        return "Alimentacion: " + alimentacion;
    }

    @Override
    public double calcularPoder() {
        double base = getPeso() * FACTOR_BASE;
        return switch (alimentacion) {
            case "CARNIVORO" -> base * 1.5;
            case "OMNIVORO" -> base * 1.2;
            default -> base;
        };
    }
}