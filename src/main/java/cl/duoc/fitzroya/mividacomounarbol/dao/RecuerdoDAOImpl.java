package cl.duoc.fitzroya.mividacomounarbol.dao;

import cl.duoc.fitzroya.mividacomounarbol.conexion.ConexionBD;
import cl.duoc.fitzroya.mividacomounarbol.model.AlianzaMicorrizica;
import cl.duoc.fitzroya.mividacomounarbol.model.GuardabosquesAmigo;
import cl.duoc.fitzroya.mividacomounarbol.model.HeridaFuegoSequia;
import cl.duoc.fitzroya.mividacomounarbol.model.PrimaveraFloracion;
import cl.duoc.fitzroya.mividacomounarbol.model.RecuerdoVital;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/*
 Implementación del patrón DAO para guardar los recuerdos del alerce en MySQL.
 Usa el patrón de "tabla única": los tres tipos de recuerdo conviven en la tabla
 'recuerdo_vital' y se diferencian por la columna 'id_tipo'.
 */
public class RecuerdoDAOImpl implements RecuerdoDAO {

    // Valores de la tabla catálogo 'tipo_recuerdo'
    private static final int TIPO_PRIMAVERA = 1;
    private static final int TIPO_HERIDA = 2;
    private static final int TIPO_ALIANZA = 3;

    /*
     Lee todos los recuerdos junto con su guardabosques y los convierte en objetos
     PrimaveraFloracion, HeridaFuegoSequia o AlianzaMicorrizica según su id_tipo.
     */
    @Override
    public List<RecuerdoVital> obtenerTodos() throws PersistenciaException {
        // JOIN une cada recuerdo con los datos de su guardabosques
        String sql = """
                SELECT r.id, r.id_tipo, r.codigo_anillo, r.sector, r.nombre_episodio,
                       r.anio_anillo, r.altura_copa, r.estado,
                       r.cantidad_semillas, r.vigor_fotosintetico,
                       r.area_danada, r.tipo_amenaza,
                       r.litros_diarios, r.raices_madre,
                       g.id AS id_guardabosques, g.rut, g.nombre_completo, g.telefono
                FROM recuerdo_vital r
                JOIN guardabosques g ON r.id_guardabosques = g.id
                ORDER BY r.id
                """;

        List<RecuerdoVital> lista = new ArrayList<>();

        // try-with-resources: cierra solo la conexión, la sentencia y el resultado
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorremos fila por fila
            while (rs.next()) {
                // Primero armamos el guardabosques de esa fila
                GuardabosquesAmigo guardabosques = new GuardabosquesAmigo(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                guardabosques.setId(rs.getInt("id_guardabosques"));

                // Datos comunes a todos los recuerdos
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo_anillo");
                String sector = rs.getString("sector");
                String episodio = rs.getString("nombre_episodio");
                int anio = rs.getInt("anio_anillo");
                double altura = rs.getDouble("altura_copa");

                RecuerdoVital recuerdo;

                // Según id_tipo, creamos la clase correcta con sus datos propios
                if (idTipo == TIPO_PRIMAVERA) {
                    recuerdo = new PrimaveraFloracion(codigo, sector, episodio, anio, altura, guardabosques,
                            rs.getInt("cantidad_semillas"),
                            rs.getString("vigor_fotosintetico"));
                } else if (idTipo == TIPO_HERIDA) {
                    recuerdo = new HeridaFuegoSequia(codigo, sector, episodio, anio, altura, guardabosques,
                            rs.getInt("area_danada"),
                            rs.getString("tipo_amenaza"));
                } else {
                    recuerdo = new AlianzaMicorrizica(codigo, sector, episodio, anio, altura, guardabosques,
                            rs.getDouble("litros_diarios"),
                            rs.getInt("raices_madre"));
                }

                // El id y el estado vienen de la base de datos
                recuerdo.setId(rs.getInt("id"));
                recuerdo.setEstado(rs.getString("estado"));
                lista.add(recuerdo);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de recuerdos desde la base de datos.", e);
        }
    }

    /*
     Guarda un recuerdo nuevo usando sentencias parametrizadas (?) y recupera
     el id que MySQL le asigna automáticamente.
     */
    @Override
    public void insertar(RecuerdoVital recuerdo) throws PersistenciaException {
        String sql = """
                INSERT INTO recuerdo_vital (id_tipo, id_guardabosques, codigo_anillo, sector,
                                            nombre_episodio, anio_anillo, altura_copa, estado,
                                            cantidad_semillas, vigor_fotosintetico,
                                            area_danada, tipo_amenaza,
                                            litros_diarios, raices_madre)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        // RETURN_GENERATED_KEYS: pedimos que MySQL nos devuelva el id generado
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            asignarParametros(ps, recuerdo);
            ps.executeUpdate();

            // Recuperamos el id generado y se lo asignamos al objeto
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    recuerdo.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del recuerdo.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el recuerdo en la base de datos.", e);
        }
    }

    /*
     Actualiza un recuerdo existente buscándolo por su id.
     */
    @Override
    public void actualizar(RecuerdoVital recuerdo) throws PersistenciaException {
        String sql = """
                UPDATE recuerdo_vital
                SET id_tipo = ?, id_guardabosques = ?, codigo_anillo = ?, sector = ?,
                    nombre_episodio = ?, anio_anillo = ?, altura_copa = ?, estado = ?,
                    cantidad_semillas = ?, vigor_fotosintetico = ?,
                    area_danada = ?, tipo_amenaza = ?,
                    litros_diarios = ?, raices_madre = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            asignarParametros(ps, recuerdo);
            // Parámetro 15: el id del WHERE, para modificar solo ese recuerdo
            ps.setInt(15, recuerdo.getId());

            // executeUpdate devuelve cuántas filas cambió; si es 0, el recuerdo no existía
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El recuerdo que intenta actualizar no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del recuerdo.", e);
        }
    }

    /*
     Elimina un recuerdo de forma permanente según su id.
     */
    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM recuerdo_vital WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("El recuerdo que intenta eliminar no existe.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el recuerdo.", e);
        }
    }

    /*
     Busca un guardabosques por su RUT. Devuelve null si no está registrado.
     */
    @Override
    public GuardabosquesAmigo buscarGuardabosquesPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT id, rut, nombre_completo, telefono FROM guardabosques WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    GuardabosquesAmigo guardabosques = new GuardabosquesAmigo(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                    guardabosques.setId(rs.getInt("id"));
                    return guardabosques;
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el guardabosques.", e);
        }
    }

    /*
     Registra un guardabosques nuevo y recupera el id generado.
     */
    @Override
    public void insertarGuardabosques(GuardabosquesAmigo guardabosques) throws PersistenciaException {
        String sql = "INSERT INTO guardabosques (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, guardabosques.getRut());
            ps.setString(2, guardabosques.getNombreCompleto());
            ps.setString(3, guardabosques.getTelefono());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    guardabosques.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del guardabosques.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el guardabosques en la base de datos.", e);
        }
    }

    /*
     Rellena los parámetros 1 al 14, que son iguales para insertar y actualizar.
     Los datos comunes se asignan una sola vez; los propios dependen del tipo
     y las columnas de los otros tipos quedan en NULL.
     */
    private void asignarParametros(PreparedStatement ps, RecuerdoVital recuerdo) throws SQLException {
        // Datos comunes (parámetros 2 al 8)
        ps.setInt(2, recuerdo.getGuardabosques().getId());
        ps.setString(3, recuerdo.getCodigoAnillo());
        ps.setString(4, recuerdo.getSector());
        ps.setString(5, recuerdo.getNombreEpisodio());
        ps.setInt(6, recuerdo.getAnioAnillo());
        ps.setDouble(7, recuerdo.getAlturaCopa());
        ps.setString(8, recuerdo.getEstado());

        // Primero dejamos en NULL todas las columnas propias (parámetros 9 al 14)
        ps.setNull(9, Types.INTEGER);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.INTEGER);
        ps.setNull(12, Types.VARCHAR);
        ps.setNull(13, Types.DECIMAL);
        ps.setNull(14, Types.INTEGER);

        // Luego rellenamos solo las del tipo correspondiente (instanceof revisa el tipo y hace el cast)
        if (recuerdo instanceof PrimaveraFloracion primavera) {
            ps.setInt(1, TIPO_PRIMAVERA);
            ps.setInt(9, primavera.getCantidadSemillas());
            ps.setString(10, primavera.getVigorFotosintetico());
        } else if (recuerdo instanceof HeridaFuegoSequia herida) {
            ps.setInt(1, TIPO_HERIDA);
            ps.setInt(11, herida.getAreaDanada());
            ps.setString(12, herida.getTipoAmenaza());
        } else if (recuerdo instanceof AlianzaMicorrizica alianza) {
            ps.setInt(1, TIPO_ALIANZA);
            ps.setDouble(13, alianza.getLitrosDiarios());
            ps.setInt(14, alianza.getRaicesMadre());
        }
    }
}