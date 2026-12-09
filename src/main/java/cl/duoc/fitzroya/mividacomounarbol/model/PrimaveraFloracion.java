package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Primavera en que el alerce floreció y soltó semillas aladas al viento del bosque.
 * Aporte ecológico: base de $60.000; si el vigor fotosintético fue óptimo, +$25.000;
 * si fue bajo, -$10.000.
 */
public class PrimaveraFloracion extends RecuerdoVital implements Compartible {

    public static final String TIPO = "Primavera de Floración";
    private static final double APORTE_BASE = 60000;
    private static final double BONO_VIGOR_OPTIMO = 25000;
    private static final double DESCUENTO_VIGOR_BAJO = 10000;

    // Rango de semillas permitido
    public static final int SEMILLAS_MAXIMAS = 50000;

    // Opciones de vigor fotosintético (lista cerrada)
    public static final String VIGOR_BAJO = "Bajo";
    public static final String VIGOR_MODERADO = "Moderado";
    public static final String VIGOR_OPTIMO = "Óptimo";

    private int cantidadSemillas;        // Semillas aladas que soltó al viento
    private String vigorFotosintetico;   // Bajo, Moderado u Óptimo

    public PrimaveraFloracion(String codigoAnillo, String sector, String nombreEpisodio, int anioAnillo,
                              double alturaCopa, GuardabosquesAmigo guardabosques,
                              int cantidadSemillas, String vigorFotosintetico) {
        super(codigoAnillo, sector, nombreEpisodio, anioAnillo, alturaCopa, guardabosques);
        // Formato del código: 4 letras y 2 números, o 2 letras y 4 números
        if (!tieneFormato(getCodigoAnillo(), 4, 2) && !tieneFormato(getCodigoAnillo(), 2, 4)) {
            throw new IllegalArgumentException("El código de anillo debe tener 4 letras y 2 números (ej: VIDA12) o 2 letras y 4 números (ej: VI1234).");
        }
        setCantidadSemillas(cantidadSemillas);
        setVigorFotosintetico(vigorFotosintetico);
    }

    public int getCantidadSemillas() {
        return cantidadSemillas;
    }

    // Debe ser más de 0 y hasta 50.000
    public void setCantidadSemillas(int cantidadSemillas) {
        if (cantidadSemillas <= 0 || cantidadSemillas > SEMILLAS_MAXIMAS) {
            throw new IllegalArgumentException("La cantidad de semillas debe ser mayor a 0 y hasta 50.000.");
        }
        this.cantidadSemillas = cantidadSemillas;
    }

    public String getVigorFotosintetico() {
        return vigorFotosintetico;
    }

    // Solo acepta Bajo, Moderado u Óptimo
    public void setVigorFotosintetico(String vigorFotosintetico) {
        if (!VIGOR_BAJO.equals(vigorFotosintetico)
                && !VIGOR_MODERADO.equals(vigorFotosintetico)
                && !VIGOR_OPTIMO.equals(vigorFotosintetico)) {
            throw new IllegalArgumentException("Debe seleccionar el vigor fotosintético: Bajo, Moderado u Óptimo.");
        }
        this.vigorFotosintetico = vigorFotosintetico;
    }

    // Lo que comparte con el bosque son sus semillas
    @Override
    public double getCantidadCompartida() {
        return cantidadSemillas;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Parte de la base y suma o resta según el vigor fotosintético
    @Override
    public double calcularAporteEcologico() {
        double aporte = APORTE_BASE;
        if (VIGOR_OPTIMO.equals(vigorFotosintetico)) {
            aporte += BONO_VIGOR_OPTIMO;
        } else if (VIGOR_BAJO.equals(vigorFotosintetico)) {
            aporte -= DESCUENTO_VIGOR_BAJO;
        }
        return aporte;
    }
}