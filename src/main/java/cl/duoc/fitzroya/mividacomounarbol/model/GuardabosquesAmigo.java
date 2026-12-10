package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Guardabosques que escucha y registra los recuerdos del alerce.
 * Un guardabosques puede tener varios recuerdos asociados.
 * El identificador (id) vale 0 mientras el guardabosques no ha sido almacenado.
 */
public class GuardabosquesAmigo {

    // El teléfono siempre debe tener 9 dígitos
    public static final int LARGO_TELEFONO = 9;

    private int id;                 // Lo asigna la base de datos (0 si aún no se guarda)
    private String rut;             // RUT del guardabosques
    private String nombreCompleto;  // Nombre y apellido
    private String telefono;        // Teléfono de 9 dígitos

    // Constructor: usa los set para que los datos se validen desde el inicio
    public GuardabosquesAmigo(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }
    // Constructor sobrecargado: cuando el guardabosques viene de la BD con su id
    public GuardabosquesAmigo(int id, String rut, String nombreCompleto, String telefono) {
        setId(id);
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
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

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del guardabosques no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del guardabosques no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    // Revisa que no esté vacío, que tenga 9 caracteres y que sean solo números
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        String limpio = telefono.trim();
        // length() devuelve la cantidad de caracteres del texto
        if (limpio.length() != LARGO_TELEFONO) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        // Si tiene letras, parseInt lanza NumberFormatException y se rechaza el dato
        try {
            int numero = Integer.parseInt(limpio);
            if (numero < 0) {
                throw new IllegalArgumentException("El teléfono solo puede contener números.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El teléfono solo puede contener números.");
        }
        this.telefono = limpio;
    }
}