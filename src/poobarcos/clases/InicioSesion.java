package poobarcos.clases;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import poobarcos.pojos.Usuario;

public class InicioSesion {

    private Usuario usuarioActual;
    private List<Usuario> usuarios;

    public InicioSesion() {
        this.usuarios = new ArrayList<>();
    }

    public InicioSesion(List<Usuario> usuarios) {
        this.usuarios = usuarios != null ? usuarios : new ArrayList<>();
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public List<Usuario> getUsuarios() {
        cargarUsuariosDesdeBD();
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios != null ? usuarios : new ArrayList<>();
    }

    public boolean cargarUsuariosDesdeBD() {
        String sql = "SELECT id_usuario, nombre_usuario, contrasena FROM usuario ORDER BY id_usuario";
        try (Connection con = ConexionBD.getConexion()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                List<Usuario> cargados = new ArrayList<>();
                while (rs.next()) {
                    cargados.add(new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre_usuario"),
                            rs.getString("contrasena")));
                }
                this.usuarios = cargados;
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean iniciarSesion(String nombre, String contrasena) {
        if (!Validar.validarTexto(nombre) || !Validar.validarTexto(contrasena)) {
            return false;
        }
        String sql = "SELECT id_usuario, nombre_usuario, contrasena FROM usuario WHERE nombre_usuario = ? AND contrasena = ?";
        try (Connection con = ConexionBD.getConexion()) {
            if (con != null) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, nombre);
                    ps.setString(2, contrasena);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String dbNombre = rs.getString("nombre_usuario");
                            String dbPass = rs.getString("contrasena");
                            if (nombre.equals(dbNombre) && contrasena.equals(dbPass)) {
                                this.usuarioActual = new Usuario(
                                        rs.getInt("id_usuario"),
                                        dbNombre,
                                        dbPass);
                                return true;
                            }
                        }
                    }
                }
                return false;
            }
        } catch (SQLException e) {
            return false;
        }

        if (this.usuarios == null) {
            return false;
        }
        for (Usuario usuario : this.usuarios) {
            if (usuario != null
                    && nombre.equals(usuario.getNombreUsuario())
                    && contrasena.equals(usuario.getContrasena())) {
                this.usuarioActual = usuario;
                return true;
            }
        }
        return false;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }
}
