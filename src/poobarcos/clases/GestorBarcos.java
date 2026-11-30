package poobarcos.clases;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import poobarcos.pojos.Barco;
import poobarcos.pojos.BarcoCarga;
import poobarcos.pojos.BarcoPasajeros;
import poobarcos.pojos.BarcoPesquero;
import poobarcos.pojos.EspeciePez;
import poobarcos.pojos.ZonaPesca;

public class GestorBarcos {

    private static final String SELECT_BARCO_BASE = "SELECT b.matricula, b.tipo_barco, b.bandera, b.nombre, "
            + "b.peso_ton, b.fecha_botadura, "
            + "bc.capacidad_contenedor, "
            + "bp.capacidad_pasajeros, bp.numero_pisos, bp.clase_viaje, "
            + "bpe.capacidad_carga_ton "
            + "FROM barco b "
            + "LEFT JOIN barco_carga bc ON b.matricula = bc.matricula "
            + "LEFT JOIN barco_pasajeros bp ON b.matricula = bp.matricula "
            + "LEFT JOIN barco_pesquero bpe ON b.matricula = bpe.matricula ";

    public GestorBarcos() {
    }

    public List<Barco> getBarcos() {
        List<Barco> barcos = new ArrayList<>();
        String sql = SELECT_BARCO_BASE + "ORDER BY b.matricula";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return barcos;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    barcos.add(mapearBarco(con, rs));
                }
            }
        } catch (SQLException ignored) {
        }
        return barcos;
    }

    public boolean registrar(Barco barco) {
        if (!esBarcoValido(barco)) {
            return false;
        }
        String sqlBarco = "INSERT INTO barco (matricula, tipo_barco, bandera, nombre, peso_ton, fecha_botadura) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlBarco)) {
                    ps.setInt(1, barco.getMatricula());
                    ps.setString(2, obtenerTipoBarco(barco));
                    ps.setString(3, barco.getBandera().trim());
                    ps.setString(4, barco.getNombre().trim());
                    ps.setInt(5, barco.getPesoTon());
                    ps.setDate(6, new Date(barco.getFechaBotadura().getTime()));
                    ps.executeUpdate();
                }
                insertarSubtipo(con, barco);
                if (barco instanceof BarcoPesquero) {
                    BarcoPesquero pesquero = (BarcoPesquero) barco;
                    if (pesquero.getZonasPesca() != null) {
                        for (ZonaPesca zona : pesquero.getZonasPesca()) {
                            if (zona != null && zona.getClaveGeolocalizacion() != null) {
                                insertarZonaPesquero(con, pesquero.getMatricula(), zona.getClaveGeolocalizacion());
                            }
                        }
                    }
                    if (pesquero.getEspecies() != null) {
                        for (EspeciePez especie : pesquero.getEspecies()) {
                            vincularEspecieABarco(con, pesquero.getMatricula(), especie);
                        }
                    }
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                rollbackSilencioso(con);
                return false;
            } finally {
                restaurarAutoCommit(con);
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public Barco consultarBarco(Integer matricula) {
        if (matricula == null
                || !Validar.numeroPositivo(matricula)
                || !Validar.numeroEntero(matricula)) {
            return null;
        }
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return null;
            }
            return consultarBarcoConConexion(con, matricula);
        } catch (SQLException ignored) {
            return null;
        }
    }

    static Barco consultarBarcoConConexion(Connection con, int matricula) throws SQLException {
        String sql = SELECT_BARCO_BASE + "WHERE b.matricula = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearBarco(con, rs);
                }
            }
        }
        return null;
    }

    public boolean modificarBarco(Barco barco) {
        if (!esBarcoValido(barco)) {
            return false;
        }
        String sqlTipoActual = "SELECT tipo_barco FROM barco WHERE matricula = ?";
        String sqlUpdateBarco = "UPDATE barco SET tipo_barco = ?, bandera = ?, nombre = ?, "
                + "peso_ton = ?, fecha_botadura = ? WHERE matricula = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                String tipoAnterior = null;
                try (PreparedStatement ps = con.prepareStatement(sqlTipoActual)) {
                    ps.setInt(1, barco.getMatricula());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tipoAnterior = rs.getString("tipo_barco");
                        }
                    }
                }
                if (tipoAnterior == null) {
                    rollbackSilencioso(con);
                    return false;
                }
                String tipoNuevo = obtenerTipoBarco(barco);
                try (PreparedStatement ps = con.prepareStatement(sqlUpdateBarco)) {
                    ps.setString(1, tipoNuevo);
                    ps.setString(2, barco.getBandera().trim());
                    ps.setString(3, barco.getNombre().trim());
                    ps.setInt(4, barco.getPesoTon());
                    ps.setDate(5, new Date(barco.getFechaBotadura().getTime()));
                    ps.setInt(6, barco.getMatricula());
                    ps.executeUpdate();
                }
                if (tipoNuevo.equals(tipoAnterior)) {
                    actualizarSubtipo(con, barco);
                } else {
                    eliminarSubtipo(con, barco.getMatricula(), tipoAnterior);
                    insertarSubtipo(con, barco);
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                rollbackSilencioso(con);
                return false;
            } finally {
                restaurarAutoCommit(con);
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminarBarco(Barco barco) {
        if (barco == null || barco.getMatricula() == null) {
            return false;
        }
        String sql = "DELETE FROM barco WHERE matricula = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, barco.getMatricula());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean asignarZonaPesca(BarcoPesquero pesquero, ZonaPesca zona) {
        if (pesquero == null
                || pesquero.getMatricula() == null
                || zona == null
                || zona.getClaveGeolocalizacion() == null) {
            return false;
        }
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            insertarZonaPesquero(con, pesquero.getMatricula(), zona.getClaveGeolocalizacion());
            pesquero.agregarZonaPesca(zona);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean agregarEspecie(BarcoPesquero pesquero, EspeciePez especie) {
        if (pesquero == null
                || pesquero.getMatricula() == null
                || especie == null
                || !Validar.validarTexto(especie.getNombreEspecie())) {
            return false;
        }
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                EspeciePez guardada = vincularEspecieABarco(con, pesquero.getMatricula(), especie);
                if (guardada == null) {
                    rollbackSilencioso(con);
                    return false;
                }
                con.commit();
                if (!pesquero.getEspecies().contains(guardada)) {
                    pesquero.getEspecies().add(guardada);
                }
                return true;
            } catch (SQLException e) {
                rollbackSilencioso(con);
                return false;
            } finally {
                restaurarAutoCommit(con);
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean esBarcoValido(Barco barco) {
        if (barco == null
                || barco.getMatricula() == null
                || !Validar.numeroPositivo(barco.getMatricula())
                || !Validar.numeroEntero(barco.getMatricula())
                || !Validar.validarTexto(barco.getNombre())
                || !Validar.validarTexto(barco.getBandera())
                || barco.getPesoTon() == null
                || !Validar.numeroPositivo(barco.getPesoTon())
                || !Validar.numeroEntero(barco.getPesoTon())
                || barco.getFechaBotadura() == null) {
            return false;
        }
        if (barco instanceof BarcoCarga) {
            BarcoCarga carga = (BarcoCarga) barco;
            return carga.getCapacidadContenedor() != null
                    && Validar.numeroPositivo(carga.getCapacidadContenedor())
                    && Validar.numeroEntero(carga.getCapacidadContenedor());
        }
        if (barco instanceof BarcoPasajeros) {
            BarcoPasajeros pasajeros = (BarcoPasajeros) barco;
            return pasajeros.getCapacidadPasajeros() != null
                    && Validar.numeroPositivo(pasajeros.getCapacidadPasajeros())
                    && Validar.numeroEntero(pasajeros.getCapacidadPasajeros())
                    && pasajeros.getNumeroPisos() != null
                    && Validar.numeroPositivo(pasajeros.getNumeroPisos())
                    && Validar.numeroEntero(pasajeros.getNumeroPisos())
                    && Validar.validarTexto(pasajeros.getClaseViaje());
        }
        if (barco instanceof BarcoPesquero) {
            BarcoPesquero pesquero = (BarcoPesquero) barco;
            return pesquero.getCapacidadCargaTon() != null
                    && Validar.numeroPositivo(pesquero.getCapacidadCargaTon());
        }
        return false;
    }

    private static String obtenerTipoBarco(Barco barco) {
        if (barco instanceof BarcoCarga) {
            return "CARGA";
        }
        if (barco instanceof BarcoPasajeros) {
            return "PASAJEROS";
        }
        if (barco instanceof BarcoPesquero) {
            return "PESQUERO";
        }
        throw new IllegalArgumentException("Tipo de barco no soportado");
    }

    private static void insertarSubtipo(Connection con, Barco barco) throws SQLException {
        if (barco instanceof BarcoCarga) {
            BarcoCarga carga = (BarcoCarga) barco;
            String sql = "INSERT INTO barco_carga (matricula, capacidad_contenedor) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, carga.getMatricula());
                ps.setInt(2, carga.getCapacidadContenedor());
                ps.executeUpdate();
            }
        } else if (barco instanceof BarcoPasajeros) {
            BarcoPasajeros pasajeros = (BarcoPasajeros) barco;
            String sql = "INSERT INTO barco_pasajeros (matricula, capacidad_pasajeros, numero_pisos, clase_viaje) "
                    + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pasajeros.getMatricula());
                ps.setInt(2, pasajeros.getCapacidadPasajeros());
                ps.setInt(3, pasajeros.getNumeroPisos());
                ps.setString(4, pasajeros.getClaseViaje().trim());
                ps.executeUpdate();
            }
        } else if (barco instanceof BarcoPesquero) {
            BarcoPesquero pesquero = (BarcoPesquero) barco;
            String sql = "INSERT INTO barco_pesquero (matricula, capacidad_carga_ton) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pesquero.getMatricula());
                ps.setDouble(2, pesquero.getCapacidadCargaTon());
                ps.executeUpdate();
            }
        }
    }

    private static void actualizarSubtipo(Connection con, Barco barco) throws SQLException {
        if (barco instanceof BarcoCarga) {
            BarcoCarga carga = (BarcoCarga) barco;
            String sql = "UPDATE barco_carga SET capacidad_contenedor = ? WHERE matricula = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, carga.getCapacidadContenedor());
                ps.setInt(2, carga.getMatricula());
                ps.executeUpdate();
            }
        } else if (barco instanceof BarcoPasajeros) {
            BarcoPasajeros pasajeros = (BarcoPasajeros) barco;
            String sql = "UPDATE barco_pasajeros SET capacidad_pasajeros = ?, numero_pisos = ?, clase_viaje = ? "
                    + "WHERE matricula = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pasajeros.getCapacidadPasajeros());
                ps.setInt(2, pasajeros.getNumeroPisos());
                ps.setString(3, pasajeros.getClaseViaje().trim());
                ps.setInt(4, pasajeros.getMatricula());
                ps.executeUpdate();
            }
        } else if (barco instanceof BarcoPesquero) {
            BarcoPesquero pesquero = (BarcoPesquero) barco;
            String sql = "UPDATE barco_pesquero SET capacidad_carga_ton = ? WHERE matricula = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, pesquero.getCapacidadCargaTon());
                ps.setInt(2, pesquero.getMatricula());
                ps.executeUpdate();
            }
        }
    }

    private static void eliminarSubtipo(Connection con, int matricula, String tipoAnterior) throws SQLException {
        String tabla;
        switch (tipoAnterior) {
            case "CARGA" -> tabla = "barco_carga";
            case "PASAJEROS" -> tabla = "barco_pasajeros";
            case "PESQUERO" -> tabla = "barco_pesquero";
            default -> {
                return;
            }
        }
        String sql = "DELETE FROM " + tabla + " WHERE matricula = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            ps.executeUpdate();
        }
    }

    private static void insertarZonaPesquero(Connection con, int matricula, int claveZona) throws SQLException {
        String sql = "INSERT INTO barco_pesquero_zona_pesca "
                + "(matricula, clave_geolocalizacion, fecha_hora_entrada, fecha_hora_salida) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            ps.setInt(2, claveZona);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.setNull(4, Types.TIMESTAMP);
            ps.executeUpdate();
        }
    }

    private static EspeciePez vincularEspecieABarco(Connection con, int matricula, EspeciePez especie)
            throws SQLException {
        EspeciePez guardada = GestorZonasPesca.obtenerOCrearEspecie(con, especie);
        if (guardada == null || guardada.getIdEspecie() == null) {
            return null;
        }
        String sql = "INSERT IGNORE INTO barco_pesquero_especie (matricula, id_especie) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            ps.setInt(2, guardada.getIdEspecie());
            ps.executeUpdate();
        }
        return guardada;
    }

    private static Barco mapearBarco(Connection con, ResultSet rs) throws SQLException {
        int matricula = rs.getInt("matricula");
        String tipo = rs.getString("tipo_barco");
        String bandera = rs.getString("bandera");
        String nombre = rs.getString("nombre");
        int pesoTon = rs.getInt("peso_ton");
        Date sqlDate = rs.getDate("fecha_botadura");
        java.util.Date fechaBotadura = sqlDate != null ? new java.util.Date(sqlDate.getTime()) : null;

        if ("CARGA".equals(tipo)) {
            return new BarcoCarga(
                    matricula,
                    bandera,
                    nombre,
                    pesoTon,
                    fechaBotadura,
                    rs.getInt("capacidad_contenedor"));
        }
        if ("PASAJEROS".equals(tipo)) {
            return new BarcoPasajeros(
                    matricula,
                    bandera,
                    nombre,
                    pesoTon,
                    fechaBotadura,
                    rs.getInt("capacidad_pasajeros"),
                    rs.getInt("numero_pisos"),
                    rs.getString("clase_viaje"));
        }
        if ("PESQUERO".equals(tipo)) {
            BarcoPesquero pesquero = new BarcoPesquero(
                    matricula,
                    bandera,
                    nombre,
                    pesoTon,
                    fechaBotadura,
                    rs.getDouble("capacidad_carga_ton"));
            pesquero.setZonasPesca(cargarZonasDeBarco(con, matricula));
            pesquero.setEspecies(cargarEspeciesDeBarco(con, matricula));
            return pesquero;
        }
        return new Barco(matricula, bandera, nombre, pesoTon, fechaBotadura);
    }

    private static List<ZonaPesca> cargarZonasDeBarco(Connection con, int matricula) throws SQLException {
        List<ZonaPesca> zonas = new ArrayList<>();
        String sql = "SELECT DISTINCT z.clave_geolocalizacion, z.latitud, z.longitud, z.radio_km "
                + "FROM barco_pesquero_zona_pesca bpzp "
                + "INNER JOIN zona_pesca z ON bpzp.clave_geolocalizacion = z.clave_geolocalizacion "
                + "WHERE bpzp.matricula = ? "
                + "ORDER BY z.clave_geolocalizacion";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    zonas.add(GestorZonasPesca.mapearZona(con, rs));
                }
            }
        }
        return zonas;
    }

    private static List<EspeciePez> cargarEspeciesDeBarco(Connection con, int matricula) throws SQLException {
        List<EspeciePez> especies = new ArrayList<>();
        String sql = "SELECT e.id_especie, e.nombre_especie "
                + "FROM barco_pesquero_especie bpe "
                + "INNER JOIN especie_pez e ON bpe.id_especie = e.id_especie "
                + "WHERE bpe.matricula = ? "
                + "ORDER BY e.id_especie";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    especies.add(new EspeciePez(
                            rs.getInt("id_especie"),
                            rs.getString("nombre_especie")));
                }
            }
        }
        return especies;
    }

    private static void rollbackSilencioso(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignored) {
        }
    }

    private static void restaurarAutoCommit(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
