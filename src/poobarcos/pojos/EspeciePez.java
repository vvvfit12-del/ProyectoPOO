package poobarcos.pojos;

import java.util.Objects;
import poobarcos.clases.Validar;

public class EspeciePez {

    private Integer idEspecie;
    private String nombreEspecie;

    public EspeciePez() {
    }

    public EspeciePez(String nombreEspecie) {
        if (Validar.validarTexto(nombreEspecie)) {
            this.nombreEspecie = nombreEspecie;
        }
    }

    public EspeciePez(Integer idEspecie, String nombreEspecie) {
        this.idEspecie = idEspecie;
        if (Validar.validarTexto(nombreEspecie)) {
            this.nombreEspecie = nombreEspecie;
        }
    }

    public Integer getIdEspecie() {
        return idEspecie;
    }

    public void setIdEspecie(Integer idEspecie) {
        this.idEspecie = idEspecie;
    }

    public String getNombreEspecie() {
        return nombreEspecie;
    }

    public void setNombreEspecie(String nombreEspecie) {
        if (Validar.validarTexto(nombreEspecie)) {
            this.nombreEspecie = nombreEspecie;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof EspeciePez)) {
            return false;
        }
        EspeciePez other = (EspeciePez) obj;
        if (this.idEspecie != null && other.idEspecie != null) {
            return Objects.equals(this.idEspecie, other.idEspecie);
        }
        if (this.nombreEspecie != null && other.nombreEspecie != null) {
            return this.nombreEspecie.equalsIgnoreCase(other.nombreEspecie);
        }
        return false;
    }

    @Override
    public int hashCode() {
        if (idEspecie != null) {
            return Objects.hash(idEspecie);
        }
        return nombreEspecie != null ? Objects.hash(nombreEspecie.toLowerCase()) : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "EspeciePez{"
                + (idEspecie != null ? "id=" + idEspecie + ", " : "")
                + "nombreEspecie=" + nombreEspecie
                + '}';
    }
}
