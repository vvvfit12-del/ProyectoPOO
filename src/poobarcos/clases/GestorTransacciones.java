package poobarcos.clases;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import poobarcos.pojos.Atraco;
import poobarcos.pojos.Barco;
import poobarcos.pojos.Puerto;
import poobarcos.pojos.TransaccionMercantil;

public class GestorTransacciones {

    public GestorTransacciones() {
    }

    public List<TransaccionMercantil> getTransacciones() {
        List<TransaccionMercantil> transacciones = new ArrayList<>();
        String sql = "SELECT clave, fecha_y_hora, matricula, codigo_puerto, id_atraco, tipo_transaccion, cantidad "
                + "FROM transaccion_mercantil ORDER BY clave";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return transacciones;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transacciones.add(mapearTransaccion(con, rs));
                }
            }
        } catch (SQLException ignored) {
        }
        return transacciones;
    }

    public boolean registrar(TransaccionMercantil transaccion) {
        if (!esTransaccionValida(transaccion)) {
            return false;
        }
        String sql = "INSERT INTO transaccion_mercantil "
                + "(clave, fecha_y_hora, matricula, codigo_puerto, id_atraco, tipo_transaccion, cantidad) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            LocalDateTime fechaHora = transaccion.getFechaYHora() != null
                    ? transaccion.getFechaYHora()
                    : LocalDateTime.now();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, transaccion.getClave());
                ps.setTimestamp(2, Timestamp.valueOf(fechaHora));
                ps.setInt(3, transaccion.getBarco().getMatricula());
                ps.setInt(4, transaccion.getPuerto().getCodigo());
                ps.setInt(5, transaccion.getAtraco().getIdAtraco());
                ps.setBoolean(6, Boolean.TRUE.equals(transaccion.getTipoTransaccion()));
                ps.setDouble(7, transaccion.getCantidad());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public TransaccionMercantil consultarTransaccion(Integer clave) {
        if (clave == null
                || !Validar.numeroPositivo(clave)
                || !Validar.numeroEntero(clave)) {
            return null;
        }
        String sql = "SELECT clave, fecha_y_hora, matricula, codigo_puerto, id_atraco, tipo_transaccion, cantidad "
                + "FROM transaccion_mercantil WHERE clave = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, clave);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearTransaccion(con, rs);
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    public boolean eliminarTransaccion(TransaccionMercantil transaccion) {
        if (transaccion == null || transaccion.getClave() == null) {
            return false;
        }
        String sql = "DELETE FROM transaccion_mercantil WHERE clave = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, transaccion.getClave());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean esTransaccionValida(TransaccionMercantil transaccion) {
        return transaccion != null
                && transaccion.getClave() != null
                && Validar.numeroPositivo(transaccion.getClave())
                && Validar.numeroEntero(transaccion.getClave())
                && transaccion.getBarco() != null
                && transaccion.getBarco().getMatricula() != null
                && transaccion.getPuerto() != null
                && transaccion.getPuerto().getCodigo() != null
                && transaccion.getPuerto().getAtracos() != null
                && transaccion.getAtraco() != null
                && transaccion.getAtraco().getIdAtraco() != null
                && transaccion.getAtraco().getBarco() != null
                && transaccion.getBarco().getMatricula().equals(transaccion.getAtraco().getBarco().getMatricula())
                && transaccion.getPuerto().getAtracos().contains(transaccion.getAtraco())
                && transaccion.getTipoTransaccion() != null
                && Boolean.TRUE.equals(transaccion.validarCapacidad());
    }

    private static TransaccionMercantil mapearTransaccion(Connection con, ResultSet rs) throws SQLException {
        int clave = rs.getInt("clave");
        Timestamp ts = rs.getTimestamp("fecha_y_hora");
        LocalDateTime fechaYHora = ts != null ? ts.toLocalDateTime() : null;
        int matricula = rs.getInt("matricula");
        int codigoPuerto = rs.getInt("codigo_puerto");
        int idAtraco = rs.getInt("id_atraco");
        boolean tipoTransaccion = rs.getBoolean("tipo_transaccion");
        double cantidad = rs.getDouble("cantidad");

        Barco barco = GestorBarcos.consultarBarcoConConexion(con, matricula);
        Puerto puerto = GestorPuertos.consultarPuertoConConexion(con, codigoPuerto);
        Atraco atraco = null;
        if (puerto != null && puerto.getAtracos() != null) {
            for (Atraco a : puerto.getAtracos()) {
                if (a.getIdAtraco() != null && a.getIdAtraco() == idAtraco) {
                    atraco = a;
                    break;
                }
            }
        }
        return new TransaccionMercantil(clave, fechaYHora, barco, puerto, atraco, tipoTransaccion, cantidad);
    }
}
