package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Herida que el alerce sobrevivió por fuego, sequía o helada, y que quedó marcada en su corteza.
 * Aporte ecológico: base de $45.000; si la cicatriz supera los 2.000 cm², +$15.000.
 */
public class HeridaFuegoSequia extends RecuerdoVital {

    public static final String TIPO = "Herida de Fuego o Sequía";
    private static final double APORTE_BASE = 45000;
    private static final double BONO_CICATRIZ_EXTENSA = 15000;
    private static final int AREA_CICATRIZ_EXTENSA = 2000;

    // Rango de área dañada permitido (cm²)
    public static final int AREA_MINIMA = 1;
    public static final int AREA_MAXIMA = 10000;

    // Opciones de tipo de amenaza (lista cerrada)
    public static final String AMENAZA_SEQUIA = "Sequía prolongada";
    public static final String AMENAZA_HELADA = "Helada tardía";
    public static final String AMENAZA_INCENDIO = "Incendio forestal";

    private int areaDanada;      // Corteza o tejido dañado, en cm²
    private String tipoAmenaza;  // Sequía prolongada, Helada tardía o Incendio forestal

    public HeridaFuegoSequia(String codigoAnillo, String sector, String nombreEpisodio, int anioAnillo,
                             double alturaCopa, GuardabosquesAmigo guardabosques,
                             int areaDanada, String tipoAmenaza) {
        super(codigoAnillo, sector, nombreEpisodio, anioAnillo, alturaCopa, guardabosques);
        // Formato del código: 3 letras y 2 números
        if (!tieneFormato(getCodigoAnillo(), 3, 2)) {
            throw new IllegalArgumentException("El código de anillo debe tener 3 letras y 2 números (ej: CIC12).");
        }
        setAreaDanada(areaDanada);
        setTipoAmenaza(tipoAmenaza);
    }

    public int getAreaDanada() {
        return areaDanada;
    }

    // Debe estar entre 1 y 10.000 cm²
    public void setAreaDanada(int areaDanada) {
        if (areaDanada < AREA_MINIMA || areaDanada > AREA_MAXIMA) {
            throw new IllegalArgumentException("El área dañada debe estar entre 1 y 10.000 cm².");
        }
        this.areaDanada = areaDanada;
    }

    public String getTipoAmenaza() {
        return tipoAmenaza;
    }

    // Solo acepta una de las 3 amenazas de la lista
    public void setTipoAmenaza(String tipoAmenaza) {
        if (!AMENAZA_SEQUIA.equals(tipoAmenaza)
                && !AMENAZA_HELADA.equals(tipoAmenaza)
                && !AMENAZA_INCENDIO.equals(tipoAmenaza)) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de amenaza: Sequía prolongada, Helada tardía o Incendio forestal.");
        }
        this.tipoAmenaza = tipoAmenaza;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Parte de la base y suma el bono si la cicatriz es extensa
    @Override
    public double calcularAporteEcologico() {
        double aporte = APORTE_BASE;
        if (areaDanada > AREA_CICATRIZ_EXTENSA) {
            aporte += BONO_CICATRIZ_EXTENSA;
        }
        return aporte;
    }
}