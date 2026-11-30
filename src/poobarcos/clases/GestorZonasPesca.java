package poobarcos.clases;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import poobarcos.pojos.EspeciePez;
import poobarcos.pojos.ZonaPesca;

public class GestorZonasPesca {

    public GestorZonasPesca() {
    }

    public List<ZonaPesca> getZonasPesca() {
        List<ZonaPesca> zonas = new ArrayList<>();
        String sql = "SELECT clave_geolocalizacion, latitud, longitud, radio_km "
                + "FROM zona_pesca ORDER BY clave_geolocalizacion";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return zonas;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ZonaPesca zona = mapearZona(con, rs);
                    zonas.add(zona);
                }
            }
        } catch (SQLException ignored) {
        }
        return zonas;
    }

    public boolean registrar(ZonaPesca zona) {
        if (!esZonaValida(zona)) {
            return false;
        }
        String sql = "INSERT INTO zona_pesca (clave_geolocalizacion, latitud, longitud, radio_km) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, zona.getClaveGeolocalizacion());
                ps.setDouble(2, zona.getLatitud());
                ps.setDouble(3, zona.getLongitud());
                ps.setDouble(4, zona.getRadioKM());
                ps.executeUpdate();
                if (zona.getEspecies() != null) {
                    for (EspeciePez especie : zona.getEspecies()) {
                        vincularEspecieAZona(con, zona.getClaveGeolocalizacion(), especie);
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

    public ZonaPesca consultarZona(Integer clave) {
        if (clave == null
                || !Validar.numeroPositivo(clave)
                || !Validar.numeroEntero(clave)) {
            return null;
        }
        String sql = "SELECT clave_geolocalizacion, latitud, longitud, radio_km "
                + "FROM zona_pesca WHERE clave_geolocalizacion = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, clave);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearZona(con, rs);
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    public boolean modificarZona(ZonaPesca zona) {
        if (!esZonaValida(zona)) {
            return false;
        }
        String sql = "UPDATE zona_pesca SET latitud = ?, longitud = ?, radio_km = ? "
                + "WHERE clave_geolocalizacion = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, zona.getLatitud());
                ps.setDouble(2, zona.getLongitud());
                ps.setDouble(3, zona.getRadioKM());
                ps.setInt(4, zona.getClaveGeolocalizacion());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminarZona(ZonaPesca zona) {
        if (zona == null || zona.getClaveGeolocalizacion() == null) {
            return false;
        }
        String sql = "DELETE FROM zona_pesca WHERE clave_geolocalizacion = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, zona.getClaveGeolocalizacion());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean agregarEspecie(ZonaPesca zona, EspeciePez especie) {
        if (zona == null
                || zona.getClaveGeolocalizacion() == null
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
                EspeciePez guardada = vincularEspecieAZona(con, zona.getClaveGeolocalizacion(), especie);
                if (guardada == null) {
                    rollbackSilencioso(con);
                    return false;
                }
                con.commit();
                if (!zona.getEspecies().contains(guardada)) {
                    zona.getEspecies().add(guardada);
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

    private static boolean esZonaValida(ZonaPesca zona) {
        return zona != null
                && zona.getClaveGeolocalizacion() != null
                && Validar.numeroPositivo(zona.getClaveGeolocalizacion())
                && Validar.numeroEntero(zona.getClaveGeolocalizacion())
                && !Double.isNaN(zona.getLatitud())
                && !Double.isInfinite(zona.getLatitud())
                && zona.getLatitud() >= -90.0
                && zona.getLatitud() <= 90.0
                && !Double.isNaN(zona.getLongitud())
                && !Double.isInfinite(zona.getLongitud())
                && zona.getLongitud() >= -180.0
                && zona.getLongitud() <= 180.0
                && Validar.numeroPositivo(zona.getRadioKM());
    }

    static ZonaPesca mapearZona(Connection con, ResultSet rs) throws SQLException {
        int clave = rs.getInt("clave_geolocalizacion");
        ZonaPesca zona = new ZonaPesca(
                clave,
                rs.getDouble("latitud"),
                rs.getDouble("longitud"),
                rs.getDouble("radio_km"));
        zona.setEspecies(cargarEspeciesDeZona(con, clave));
        return zona;
    }

    private static List<EspeciePez> cargarEspeciesDeZona(Connection con, int claveZona) throws SQLException {
        List<EspeciePez> especies = new ArrayList<>();
        String sql = "SELECT e.id_especie, e.nombre_especie "
                + "FROM zona_pesca_especie zpe "
                + "INNER JOIN especie_pez e ON zpe.id_especie = e.id_especie "
                + "WHERE zpe.clave_geolocalizacion = ? "
                + "ORDER BY e.id_especie";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claveZona);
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

    private static EspeciePez vincularEspecieAZona(Connection con, int claveZona, EspeciePez especie)
            throws SQLException {
        EspeciePez guardada = obtenerOCrearEspecie(con, especie);
        if (guardada == null || guardada.getIdEspecie() == null) {
            return null;
        }
        String sql = "INSERT IGNORE INTO zona_pesca_especie (clave_geolocalizacion, id_especie) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claveZona);
            ps.setInt(2, guardada.getIdEspecie());
            ps.executeUpdate();
        }
        return guardada;
    }

    static EspeciePez obtenerOCrearEspecie(Connection con, EspeciePez especie) throws SQLException {
        if (especie == null || !Validar.validarTexto(especie.getNombreEspecie())) {
            return null;
        }
        String nombre = especie.getNombreEspecie().trim();
        String sqlSelect = "SELECT id_especie, nombre_especie FROM especie_pez WHERE nombre_especie = ?";
        try (PreparedStatement ps = con.prepareStatement(sqlSelect)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    especie.setIdEspecie(rs.getInt("id_especie"));
                    especie.setNombreEspecie(rs.getString("nombre_especie"));
                    return especie;
                }
            }
        }
        String sqlInsert = "INSERT INTO especie_pez (nombre_especie) VALUES (?)";
        try (PreparedStatement ps = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    especie.setIdEspecie(keys.getInt(1));
                }
            }
        }
        especie.setNombreEspecie(nombre);
        return especie;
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
