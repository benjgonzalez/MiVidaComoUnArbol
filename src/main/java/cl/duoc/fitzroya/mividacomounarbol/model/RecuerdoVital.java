package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Datos comunes de todos los recuerdos grabados en los anillos del alerce.
 * Cada tipo de recuerdo (Primavera, Herida, Alianza) hereda de esta clase.
 * El identificador (id) vale 0 mientras el recuerdo no ha sido almacenado.
 */
public abstract class RecuerdoVital {

    // Rangos permitidos
    public static final int ANIO_MINIMO = 1850;
    public static final int ANIO_MAXIMO = 2026;
    public static final double ALTURA_MINIMA = 0;
    public static final double ALTURA_MAXIMA = 60;

    // Sectores del bosque (lista cerrada)
    public static final String SECTOR_ALERCE_COSTERO = "Alerce Costero";
    public static final String SECTOR_CORDILLERA_PELADA = "Cordillera Pelada";
    public static final String SECTOR_BOSQUE_VALDIVIANO = "Bosque Valdiviano";

    // Estados en orden (lista cerrada)
    public static final String ESTADO_BROTADO = "Brotado en savia";
    public static final String ESTADO_CICATRIZANDO = "Cicatrizando en corteza";
    public static final String ESTADO_GRABADO = "Grabado en albura";
    public static final String ESTADO_SELLADO = "Sellado en duramen";

    private int id;                            // Lo asigna la base de datos (0 si aún no se guarda)
    private String codigoAnillo;               // Identificador único, ej: VIDA12 o CIC12
    private String sector;                     // Sector del bosque
    private String nombreEpisodio;             // Nombre del episodio o estación que vivió
    private int anioAnillo;                    // Año en que quedó grabado (1850 a 2026)
    private double alturaCopa;                 // Altura de la copa en metros (0 a 60)
    private String estado;                     // Uno de los 4 estados
    private GuardabosquesAmigo guardabosques;  // Quién registró el recuerdo (colaboración entre objetos)

    // Constructor que usan las clases hijas con super(...).
    // Todo recuerdo nuevo parte en el primer estado: "Brotado en savia".
    protected RecuerdoVital(String codigoAnillo, String sector, String nombreEpisodio,
                            int anioAnillo, double alturaCopa, GuardabosquesAmigo guardabosques) {
        setCodigoAnillo(codigoAnillo);
        setSector(sector);
        setNombreEpisodio(nombreEpisodio);
        setAnioAnillo(anioAnillo);
        setAlturaCopa(alturaCopa);
        setGuardabosques(guardabosques);
        this.estado = ESTADO_BROTADO;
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

    public String getCodigoAnillo() {
        return codigoAnillo;
    }

    // Es private: solo se usa en el constructor, así el código no se puede cambiar después de registrado
    private void setCodigoAnillo(String codigoAnillo) {
        if (codigoAnillo == null || codigoAnillo.isBlank()) {
            throw new IllegalArgumentException("El código de anillo no puede estar vacío.");
        }
        this.codigoAnillo = codigoAnillo.trim();
    }

    public String getSector() {
        return sector;
    }

    // Solo acepta uno de los 3 sectores de la lista
    public void setSector(String sector) {
        if (!SECTOR_ALERCE_COSTERO.equals(sector)
                && !SECTOR_CORDILLERA_PELADA.equals(sector)
                && !SECTOR_BOSQUE_VALDIVIANO.equals(sector)) {
            throw new IllegalArgumentException("Debe seleccionar un sector: Alerce Costero, Cordillera Pelada o Bosque Valdiviano.");
        }
        this.sector = sector;
    }

    public String getNombreEpisodio() {
        return nombreEpisodio;
    }

    public void setNombreEpisodio(String nombreEpisodio) {
        if (nombreEpisodio == null || nombreEpisodio.isBlank()) {
            throw new IllegalArgumentException("El nombre del episodio no puede estar vacío.");
        }
        this.nombreEpisodio = nombreEpisodio.trim();
    }

    public int getAnioAnillo() {
        return anioAnillo;
    }

    public void setAnioAnillo(int anioAnillo) {
        if (anioAnillo < ANIO_MINIMO || anioAnillo > ANIO_MAXIMO) {
            throw new IllegalArgumentException("El año del anillo debe estar entre 1850 y 2026.");
        }
        this.anioAnillo = anioAnillo;
    }

    public double getAlturaCopa() {
        return alturaCopa;
    }

    public void setAlturaCopa(double alturaCopa) {
        if (alturaCopa < ALTURA_MINIMA || alturaCopa > ALTURA_MAXIMA) {
            throw new IllegalArgumentException("La altura de la copa debe estar entre 0 y 60 metros.");
        }
        this.alturaCopa = alturaCopa;
    }

    public String getEstado() {
        return estado;
    }

    // Solo acepta uno de los 4 estados de la lista
    public void setEstado(String estado) {
        if (!ESTADO_BROTADO.equals(estado)
                && !ESTADO_CICATRIZANDO.equals(estado)
                && !ESTADO_GRABADO.equals(estado)
                && !ESTADO_SELLADO.equals(estado)) {
            throw new IllegalArgumentException("El estado no es válido.");
        }
        this.estado = estado;
    }

    public GuardabosquesAmigo getGuardabosques() {
        return guardabosques;
    }

    // Todo recuerdo debe tener un guardabosques asociado
    public void setGuardabosques(GuardabosquesAmigo guardabosques) {
        if (guardabosques == null) {
            throw new IllegalArgumentException("Debe asociar un guardabosques al recuerdo.");
        }
        this.guardabosques = guardabosques;
    }

    /** @return tipo de recuerdo: "Primavera de Floración", "Herida de Fuego o Sequía" o "Alianza Micorrízica". */
    public abstract String getTipo();

    /** @return aporte de biomasa y captura de carbono del episodio, en pesos. */
    public abstract double calcularAporteEcologico();

    // Getter para que la tabla pueda mostrar el valor calculado
    public double getAporteCalculado() {
        return calcularAporteEcologico();
    }

    // Getter para que la tabla pueda mostrar el nombre del guardabosques
    public String getNombreGuardabosques() {
        return guardabosques.getNombreCompleto();
    }

    // true si el recuerdo ya está en el último estado (se usa en los límites de recuerdos sin sellar)
    public boolean estaSellado() {
        return ESTADO_SELLADO.equals(estado);
    }

    // Revisa que el código tenga primero "cantidadLetras" letras mayúsculas y después "cantidadNumeros" números.
    // charAt(i) entrega el carácter que está en la posición i del texto (la primera posición es 0).
    protected static boolean tieneFormato(String codigo, int cantidadLetras, int cantidadNumeros) {
        if (codigo.length() != cantidadLetras + cantidadNumeros) {
            return false;
        }
        for (int i = 0; i < codigo.length(); i++) {
            char c = codigo.charAt(i);
            if (i < cantidadLetras) {
                // En las primeras posiciones debe ir una letra de la A a la Z
                if (c < 'A' || c > 'Z') {
                    return false;
                }
            } else {
                // En las posiciones siguientes debe ir un número del 0 al 9
                if (c < '0' || c > '9') {
                    return false;
                }
            }
        }
        return true;
    }
}