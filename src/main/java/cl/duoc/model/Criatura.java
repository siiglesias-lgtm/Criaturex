package cl.duoc.model;
import java.util.List;

public abstract class Criatura implements EnPeligroExtincion {

    // Fuente única de los tipos de animal (reemplaza al enum TipoAnimal)
    public static final List<String> TIPOS_ANIMAL =
            List.of("MAMIFERO", "AVE", "REPTIL", "ANFIBIO", "PEZ", "INSECTO");

    private int id;
    private String nombre;
    private String especie;
    private String tipoAnimal;
    private double peso;
    private boolean enPeligroExtincion;

    protected Criatura(String nombre, String especie, String tipoAnimal,
                       double peso, boolean enPeligroExtincion) {
        setNombre(nombre);
        setEspecie(especie);
        setTipoAnimal(tipoAnimal);
        setPeso(peso);
        setEnPeligroExtincion(enPeligroExtincion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        if (especie == null || especie.isBlank()) {
            throw new IllegalArgumentException("La especie no puede estar vacía.");
        }
        this.especie = especie.trim();
    }

    public String getTipoAnimal() {
        return tipoAnimal;
    }

    public void setTipoAnimal(String tipoAnimal) {
        if (tipoAnimal == null || tipoAnimal.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de animal.");
        }
        String valor = tipoAnimal.trim().toUpperCase();
        if (!TIPOS_ANIMAL.contains(valor)) {
            throw new IllegalArgumentException("Tipo de animal inválido: " + tipoAnimal);
        }
        this.tipoAnimal = valor;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        this.peso = peso;
    }

    @Override
    public boolean isEnPeligroExtincion() {
        return enPeligroExtincion;
    }

    @Override
    public void setEnPeligroExtincion(boolean enPeligroExtincion) {
        this.enPeligroExtincion = enPeligroExtincion;
    }

    /** @return hábitat: "BOSQUE", "MONTANA" o "PLAYA". */
    public abstract String getHabitat();

    /** @return poder calculado según la adaptación. */
    public abstract double calcularPoder();

    /** @return descripción textual de la adaptación. */
    public abstract String getDescripcionAdaptacion();
}