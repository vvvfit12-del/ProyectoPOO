package poobarcos.clases;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import poobarcos.pojos.Atraco;
import poobarcos.pojos.Barco;
import poobarcos.pojos.Puerto;

public class GestorPuertos {

    public GestorPuertos() {
    }

    public List<Puerto> getPuertos() {
        List<Puerto> puertos = new ArrayList<>();
        String sql = "SELECT codigo, nombre, capacidad_barcos, ciudad, pais FROM puerto ORDER BY codigo";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return puertos;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    puertos.add(mapearPuerto(con, rs));
                }
            }
        } catch (SQLException ignored) {
        }
        return puertos;
    }

    public boolean registrar(Puerto puerto) {
        if (!esPuertoValido(puerto)) {
            return false;
        }
        String sql = "INSERT INTO puerto (codigo, nombre, capacidad_barcos, ciudad, pais) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, puerto.getCodigo());
                ps.setString(2, puerto.getNombre().trim());
                ps.setInt(3, puerto.getCapacidadBarcos());
                ps.setString(4, puerto.getCiudad().trim());
                ps.setString(5, puerto.getPais().trim());
                ps.executeUpdate();
                if (puerto.getAtracos() != null) {
                    for (Atraco atraco : puerto.getAtracos()) {
                        insertarAtraco(con, puerto.getCodigo(), atraco);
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

    public Puerto consultarPuerto(Integer codigo) {
        if (codigo == null
                || !Validar.numeroPositivo(codigo)
                || !Validar.numeroEntero(codigo)) {
            return null;
        }
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return null;
            }
            return consultarPuertoConConexion(con, codigo);
        } catch (SQLException ignored) {
            return null;
        }
    }

    static Puerto consultarPuertoConConexion(Connection con, int codigo) throws SQLException {
        String sql = "SELECT codigo, nombre, capacidad_barcos, ciudad, pais FROM puerto WHERE codigo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPuerto(con, rs);
                }
            }
        }
        return null;
    }

    public boolean modificarPuerto(Puerto puerto) {
        if (!esPuertoValido(puerto)) {
            return false;
        }
        String sql = "UPDATE puerto SET nombre = ?, capacidad_barcos = ?, ciudad = ?, pais = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, puerto.getNombre().trim());
                ps.setInt(2, puerto.getCapacidadBarcos());
                ps.setString(3, puerto.getCiudad().trim());
                ps.setString(4, puerto.getPais().trim());
                ps.setInt(5, puerto.getCodigo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminarPuerto(Puerto puerto) {
        if (puerto == null || puerto.getCodigo() == null) {
            return false;
        }
        String sql = "DELETE FROM puerto WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, puerto.getCodigo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean registrarAtraco(Puerto puerto, Atraco atraco) {
        if (puerto == null
                || puerto.getCodigo() == null
                || atraco == null
                || atraco.getBarco() == null
                || atraco.getBarco().getMatricula() == null
                || atraco.getFechaHoraEntrada() == null) {
            return false;
        }
        if (atraco.getFechaHoraSalida() != null
                && atraco.getFechaHoraSalida().isBefore(atraco.getFechaHoraEntrada())) {
            return false;
        }
        int antes = puerto.getAtracos() != null ? puerto.getAtracos().size() : 0;
        puerto.registrarAtraco(atraco);
        if (puerto.getAtracos().size() == antes) {
            return false;
        }
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                puerto.getAtracos().remove(atraco);
                return false;
            }
            insertarAtraco(con, puerto.getCodigo(), atraco);
            return true;
        } catch (SQLException e) {
            puerto.getAtracos().remove(atraco);
            return false;
        }
    }

    private static boolean esPuertoValido(Puerto puerto) {
        return puerto != null
                && puerto.getCodigo() != null
                && Validar.numeroPositivo(puerto.getCodigo())
                && Validar.numeroEntero(puerto.getCodigo())
                && Validar.validarTexto(puerto.getNombre())
                && puerto.getCapacidadBarcos() != null
                && Validar.numeroPositivo(puerto.getCapacidadBarcos())
                && Validar.numeroEntero(puerto.getCapacidadBarcos())
                && Validar.validarTexto(puerto.getCiudad())
                && Validar.validarTexto(puerto.getPais());
    }

    private static Puerto mapearPuerto(Connection con, ResultSet rs) throws SQLException {
        int codigo = rs.getInt("codigo");
        Puerto puerto = new Puerto(
                codigo,
                rs.getString("nombre"),
                rs.getInt("capacidad_barcos"),
                rs.getString("ciudad"),
                rs.getString("pais"));
        puerto.setAtracos(cargarAtracosPuerto(con, codigo));
        return puerto;
    }

    private static List<Atraco> cargarAtracosPuerto(Connection con, int codigoPuerto) throws SQLException {
        List<Atraco> atracos = new ArrayList<>();
        String sql = "SELECT id_atraco, matricula, fecha_hora_entrada, fecha_hora_salida "
                + "FROM atraco WHERE codigo_puerto = ? ORDER BY fecha_hora_entrada ASC, id_atraco ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codigoPuerto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Barco barco = GestorBarcos.consultarBarcoConConexion(con, rs.getInt("matricula"));
                    Timestamp tsEntrada = rs.getTimestamp("fecha_hora_entrada");
                    Timestamp tsSalida = rs.getTimestamp("fecha_hora_salida");
                    LocalDateTime entrada = tsEntrada != null ? tsEntrada.toLocalDateTime() : null;
                    LocalDateTime salida = tsSalida != null ? tsSalida.toLocalDateTime() : null;
                    atracos.add(new Atraco(
                            rs.getInt("id_atraco"),
                            barco,
                            entrada,
                            salida));
                }
            }
        }
        return atracos;
    }

    private static void insertarAtraco(Connection con, int codigoPuerto, Atraco atraco) throws SQLException {
        String sql = "INSERT INTO atraco (matricula, codigo_puerto, fecha_hora_entrada, fecha_hora_salida) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, atraco.getBarco().getMatricula());
            ps.setInt(2, codigoPuerto);
            ps.setTimestamp(3, Timestamp.valueOf(atraco.getFechaHoraEntrada()));
            if (atraco.getFechaHoraSalida() != null) {
                ps.setTimestamp(4, Timestamp.valueOf(atraco.getFechaHoraSalida()));
            } else {
                ps.setNull(4, Types.TIMESTAMP);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    atraco.setIdAtraco(keys.getInt(1));
                }
            }
        }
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
