package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Alianza subterránea en que el alerce comparte agua y minerales con árboles vecinos por sus raíces.
 * Aporte ecológico: base de $90.000, más $20.000 por cada raíz madre anclada en la tierra.
 */
public class AlianzaMicorrizica extends RecuerdoVital implements Compartible {

    public static final String TIPO = "Alianza Micorrízica";
    private static final double APORTE_BASE = 90000;
    private static final double APORTE_POR_RAIZ = 20000;

    // Rangos permitidos
    public static final double LITROS_MAXIMOS = 1000;
    public static final int RAICES_MINIMAS = 1;
    public static final int RAICES_MAXIMAS = 4;

    private double litrosDiarios;  // Agua y minerales que comparte por día
    private int raicesMadre;       // Raíces madre ancladas en la tierra (1 a 4)

    public AlianzaMicorrizica(String codigoAnillo, String sector, String nombreEpisodio, int anioAnillo,
                              double alturaCopa, GuardabosquesAmigo guardabosques,
                              double litrosDiarios, int raicesMadre) {
        super(codigoAnillo, sector, nombreEpisodio, anioAnillo, alturaCopa, guardabosques);
        // Formato del código: 4 letras y 2 números, o 2 letras y 4 números
        if (!tieneFormato(getCodigoAnillo(), 4, 2) && !tieneFormato(getCodigoAnillo(), 2, 4)) {
            throw new IllegalArgumentException("El código de anillo debe tener 4 letras y 2 números (ej: VIDA12) o 2 letras y 4 números (ej: VI1234).");
        }
        setLitrosDiarios(litrosDiarios);
        setRaicesMadre(raicesMadre);
    }

    public double getLitrosDiarios() {
        return litrosDiarios;
    }

    // Debe ser más de 0 y hasta 1.000 litros diarios
    public void setLitrosDiarios(double litrosDiarios) {
        if (litrosDiarios <= 0 || litrosDiarios > LITROS_MAXIMOS) {
            throw new IllegalArgumentException("Los litros diarios deben ser mayores a 0 y hasta 1.000.");
        }
        this.litrosDiarios = litrosDiarios;
    }

    public int getRaicesMadre() {
        return raicesMadre;
    }

    // Debe estar entre 1 y 4
    public void setRaicesMadre(int raicesMadre) {
        if (raicesMadre < RAICES_MINIMAS || raicesMadre > RAICES_MAXIMAS) {
            throw new IllegalArgumentException("La cantidad de raíces madre debe estar entre 1 y 4.");
        }
        this.raicesMadre = raicesMadre;
    }

    // Lo que comparte con el bosque es el agua y los minerales
    @Override
    public double getCantidadCompartida() {
        return litrosDiarios;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    // Parte de la base y suma un monto fijo por cada raíz madre
    @Override
    public double calcularAporteEcologico() {
        return APORTE_BASE + APORTE_POR_RAIZ * raicesMadre;
    }
}