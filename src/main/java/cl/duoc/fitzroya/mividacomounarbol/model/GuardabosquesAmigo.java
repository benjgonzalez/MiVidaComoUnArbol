// Paquete donde vive esta clase (la carpeta "model")
package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Guardabosques que escucha y registra los recuerdos del alerce.
 * Un guardabosques puede tener varios recuerdos asociados.
 * El identificador (id) vale 0 mientras el guardabosques no ha sido almacenado.
 */
public class GuardabosquesAmigo {

    // Constante: el teléfono siempre debe tener 9 dígitos
    public static final int LARGO_TELEFONO = 9;

    // Atributos privados (encapsulamiento): solo se tocan con get y set
    private int id;                 // Número que le asigna la base de datos (0 si aún no se guarda)
    private String rut;             // RUT del guardabosques
    private String nombreCompleto;  // Nombre y apellido
    private String telefono;        // Teléfono de 9 dígitos

    // Constructor: crea un guardabosques nuevo.
    // Usa los "set" para que los datos se validen desde el inicio.
    public GuardabosquesAmigo(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    // ---------- ID ----------

    public int getId() {
        return id;
    }

    // No permite ids negativos
    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    // ---------- RUT ----------

    public String getRut() {
        return rut;
    }

    // El RUT no puede venir vacío
    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del guardabosques no puede estar vacío.");
        }
        this.rut = rut.trim(); // trim() quita los espacios del inicio y del final
    }

    // ---------- NOMBRE ----------

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    // El nombre no puede venir vacío
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del guardabosques no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    // ---------- TELÉFONO ----------

    public String getTelefono() {
        return telefono;
    }

    // Revisa 3 cosas: que no esté vacío, que tenga 9 caracteres y que sean solo números
    public void setTelefono(String telefono) {
        // 1) No puede estar vacío
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }

        String limpio = telefono.trim(); // Quitamos espacios sobrantes

        // 2) Debe tener exactamente 9 caracteres (length() = cantidad de caracteres del texto)
        if (limpio.length() != LARGO_TELEFONO) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }

        // 3) Intentamos convertirlo a número, igual que la profesora en sus controladores.
        //    Si tiene letras, Integer.parseInt lanza NumberFormatException y la atrapamos.
        try {
            int numero = Integer.parseInt(limpio);
            if (numero < 0) { // Evita que alguien escriba un signo menos, como "-12345678"
                throw new IllegalArgumentException("El teléfono solo puede contener números.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El teléfono solo puede contener números.");
        }

        this.telefono = limpio; // Si pasó todas las revisiones, se guarda
    }
}