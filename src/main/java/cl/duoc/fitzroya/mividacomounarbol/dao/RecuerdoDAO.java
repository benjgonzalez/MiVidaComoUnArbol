package cl.duoc.fitzroya.mividacomounarbol.dao;

import cl.duoc.fitzroya.mividacomounarbol.model.GuardabosquesAmigo;
import cl.duoc.fitzroya.mividacomounarbol.model.RecuerdoVital;
import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 */
public interface RecuerdoDAO {

    List<RecuerdoVital> obtenerTodos() throws PersistenciaException;

    void insertar(RecuerdoVital recuerdo) throws PersistenciaException;

    void actualizar(RecuerdoVital recuerdo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    // Devuelve el guardabosques con ese RUT, o null si todavía no está registrado
    GuardabosquesAmigo buscarGuardabosquesPorRut(String rut) throws PersistenciaException;

    void insertarGuardabosques(GuardabosquesAmigo guardabosques) throws PersistenciaException;
}