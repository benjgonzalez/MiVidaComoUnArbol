package cl.duoc.fitzroya.mividacomounarbol.model;

/**
 * Comportamiento de los recuerdos en que el alerce comparte algo con el bosque:
 * las semillas que suelta al viento o el agua que entrega a los árboles vecinos.
 */
public interface Compartible {

    /** @return cantidad que el alerce compartió en ese episodio (semillas o litros diarios). */
    double getCantidadCompartida();
}