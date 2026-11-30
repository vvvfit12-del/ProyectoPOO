package poobarcos.pojos;

import java.time.LocalDateTime;
import java.util.Objects;

public class Atraco {

    private Integer idAtraco;
    private Barco barco;
    private LocalDateTime fechaHoraEntrada;
    private LocalDateTime fechaHoraSalida;

    public Atraco() {
    }

    public Atraco(Barco barco, LocalDateTime fechaHoraEntrada, LocalDateTime fechaHoraSalida) {
        this.barco = barco;
        this.fechaHoraEntrada = fechaHoraEntrada;
        this.fechaHoraSalida = fechaHoraSalida;
    }

    public Atraco(Integer idAtraco, Barco barco, LocalDateTime fechaHoraEntrada, LocalDateTime fechaHoraSalida) {
        this.idAtraco = idAtraco;
        this.barco = barco;
        this.fechaHoraEntrada = fechaHoraEntrada;
        this.fechaHoraSalida = fechaHoraSalida;
    }

    public Integer getIdAtraco() {
        return idAtraco;
    }

    public void setIdAtraco(Integer idAtraco) {
        this.idAtraco = idAtraco;
    }

    public Barco getBarco() {
        return barco;
    }

    public void setBarco(Barco barco) {
        this.barco = barco;
    }

    public LocalDateTime getFechaHoraEntrada() {
        return fechaHoraEntrada;
    }

    public void setFechaHoraEntrada(LocalDateTime fechaHoraEntrada) {
        this.fechaHoraEntrada = fechaHoraEntrada;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) {
        this.fechaHoraSalida = fechaHoraSalida;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Atraco)) {
            return false;
        }
        Atraco other = (Atraco) obj;
        if (this.idAtraco != null && other.idAtraco != null) {
            return Objects.equals(this.idAtraco, other.idAtraco);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return idAtraco != null ? Objects.hash(idAtraco) : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "Atraco{"
                + (idAtraco != null ? "id=" + idAtraco + ", " : "")
                + "barco=" + (barco != null ? barco.getNombre() : null)
                + ", fechaHoraEntrada=" + fechaHoraEntrada
                + ", fechaHoraSalida=" + fechaHoraSalida
                + '}';
    }
}
