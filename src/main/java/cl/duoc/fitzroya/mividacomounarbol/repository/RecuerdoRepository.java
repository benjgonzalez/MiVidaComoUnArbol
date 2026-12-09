package cl.duoc.fitzroya.mividacomounarbol.repository;

import cl.duoc.fitzroya.mividacomounarbol.dao.PersistenciaException;
import cl.duoc.fitzroya.mividacomounarbol.dao.RecuerdoDAO;
import cl.duoc.fitzroya.mividacomounarbol.model.AlianzaMicorrizica;
import cl.duoc.fitzroya.mividacomounarbol.model.GuardabosquesAmigo;
import cl.duoc.fitzroya.mividacomounarbol.model.HeridaFuegoSequia;
import cl.duoc.fitzroya.mividacomounarbol.model.PrimaveraFloracion;
import cl.duoc.fitzroya.mividacomounarbol.model.RecuerdoVital;
import java.util.ArrayList;
import java.util.List;

/**
 * Centraliza las operaciones sobre los recuerdos del alerce.
 * Revisa las reglas del negocio antes de guardar y mantiene la lista de recuerdos en memoria.
 * El controlador solo trabaja con esta clase; el acceso a la base de datos lo hace el DAO.
 */
public class RecuerdoRepository {

    // Máximo de recuerdos sin sellar por guardabosques (R2)
    public static final int MAXIMO_POR_GUARDABOSQUES = 3;

    // Capacidad máxima de recuerdos sin sellar por tipo (R3)
    public static final int CAPACIDAD_PRIMAVERAS = 10;
    public static final int CAPACIDAD_HERIDAS = 6;
    public static final int CAPACIDAD_ALIANZAS = 3;

    private final RecuerdoDAO dao;                                   // Interfaz: no sabe si es MySQL u otro
    private final List<RecuerdoVital> recuerdos = new ArrayList<>(); // Colección de recuerdos en memoria

    // El DAO se recibe desde afuera, así el Repository depende solo de la interfaz
    public RecuerdoRepository(RecuerdoDAO dao) {
        this.dao = dao;
    }

    // Carga todos los recuerdos desde la base de datos a la lista
    public void cargar() throws PersistenciaException {
        recuerdos.clear();
        recuerdos.addAll(dao.obtenerTodos());
    }

    // Devuelve una copia de la lista, para que nadie la modifique desde afuera
    public List<RecuerdoVital> obtenerTodos() {
        return new ArrayList<>(recuerdos);
    }

    // Busca al guardabosques por su RUT; si no existe, lo registra en ese momento
    public GuardabosquesAmigo obtenerOCrearGuardabosques(String rut, String nombreCompleto, String telefono)
            throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del guardabosques no puede estar vacío.");
        }
        GuardabosquesAmigo existente = dao.buscarGuardabosquesPorRut(rut.trim());
        if (existente != null) {
            return existente;
        }
        // El constructor valida nombre y teléfono
        GuardabosquesAmigo nuevo = new GuardabosquesAmigo(rut, nombreCompleto, telefono);
        dao.insertarGuardabosques(nuevo);
        return nuevo;
    }

    // Registra un recuerdo nuevo si cumple todas las reglas
    public void registrar(RecuerdoVital recuerdo) throws PersistenciaException {
        validarCodigoUnico(recuerdo);
        validarLimites(recuerdo);
        dao.insertar(recuerdo);
        recuerdos.add(recuerdo);
    }

    // Actualiza un recuerdo existente si cumple todas las reglas
    public void actualizar(RecuerdoVital recuerdo) throws PersistenciaException {
        validarCodigoUnico(recuerdo);
        validarLimites(recuerdo);
        dao.actualizar(recuerdo);
        // Reemplazamos en la lista el recuerdo que tiene el mismo id
        for (int i = 0; i < recuerdos.size(); i++) {
            if (recuerdos.get(i).getId() == recuerdo.getId()) {
                recuerdos.set(i, recuerdo);
            }
        }
    }

    // Elimina un recuerdo de la base de datos y de la lista
    public void eliminar(RecuerdoVital recuerdo) throws PersistenciaException {
        dao.eliminar(recuerdo.getId());
        recuerdos.remove(recuerdo);
    }

    // El código de anillo no se puede repetir (se ignora el mismo recuerdo cuando se edita)
    private void validarCodigoUnico(RecuerdoVital recuerdo) {
        for (RecuerdoVital otro : recuerdos) {
            if (otro.getId() != recuerdo.getId()
                    && otro.getCodigoAnillo().equals(recuerdo.getCodigoAnillo())) {
                throw new IllegalArgumentException("Ya existe un recuerdo con el código " + recuerdo.getCodigoAnillo() + ".");
            }
        }
    }

    // R2 y R3: solo se cuentan los recuerdos que todavía no están sellados
    private void validarLimites(RecuerdoVital recuerdo) {
        // Un recuerdo sellado no ocupa cupo, así que no hay nada que revisar
        if (recuerdo.estaSellado()) {
            return;
        }

        int delGuardabosques = 0;
        int delMismoTipo = 0;
        for (RecuerdoVital otro : recuerdos) {
            // Solo se cuentan los otros recuerdos que no están sellados
            if (otro.getId() != recuerdo.getId() && !otro.estaSellado()) {
                if (otro.getGuardabosques().getId() == recuerdo.getGuardabosques().getId()) {
                    delGuardabosques++;
                }
                if (otro.getTipo().equals(recuerdo.getTipo())) {
                    delMismoTipo++;
                }
            }
        }

        // R2: máximo 3 recuerdos sin sellar por guardabosques
        if (delGuardabosques >= MAXIMO_POR_GUARDABOSQUES) {
            throw new IllegalArgumentException("El guardabosques " + recuerdo.getNombreGuardabosques()
                    + " ya tiene " + MAXIMO_POR_GUARDABOSQUES + " recuerdos sin sellar.");
        }

        // R3: capacidad máxima de recuerdos sin sellar según el tipo
        int capacidad = capacidadDelTipo(recuerdo.getTipo());
        if (delMismoTipo >= capacidad) {
            throw new IllegalArgumentException("No hay capacidad para más recuerdos de tipo " + recuerdo.getTipo()
                    + ": el máximo sin sellar es " + capacidad + ".");
        }
    }

    // Devuelve la capacidad máxima según el tipo de recuerdo
    private int capacidadDelTipo(String tipo) {
        if (PrimaveraFloracion.TIPO.equals(tipo)) {
            return CAPACIDAD_PRIMAVERAS;
        } else if (HeridaFuegoSequia.TIPO.equals(tipo)) {
            return CAPACIDAD_HERIDAS;
        } else if (AlianzaMicorrizica.TIPO.equals(tipo)) {
            return CAPACIDAD_ALIANZAS;
        }
        return 0;
    }
}