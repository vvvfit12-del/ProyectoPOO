package poobarcos.pojos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import poobarcos.clases.Validar;

public class ZonaPesca {

    private Integer claveGeolocalizacion;
    private double latitud;
    private double longitud;
    private double radioKM;
    private List<EspeciePez> especies;

    public ZonaPesca() {
        this.especies = new ArrayList<>();
    }

    public ZonaPesca(Integer claveGeolocalizacion, double latitud, double longitud, double radioKM) {
        if (claveGeolocalizacion != null
                && Validar.numeroPositivo(claveGeolocalizacion)
                && Validar.numeroEntero(claveGeolocalizacion)) {
            this.claveGeolocalizacion = claveGeolocalizacion;
        }
        if (!Double.isNaN(latitud) && !Double.isInfinite(latitud) && latitud >= -90.0 && latitud <= 90.0) {
            this.latitud = latitud;
        }
        if (!Double.isNaN(longitud) && !Double.isInfinite(longitud) && longitud >= -180.0 && longitud <= 180.0) {
            this.longitud = longitud;
        }
        if (Validar.numeroPositivo(radioKM)) {
            this.radioKM = radioKM;
        }
        this.especies = new ArrayList<>();
    }

    public Integer getClaveGeolocalizacion() {
        return claveGeolocalizacion;
    }

    public void setClaveGeolocalizacion(Integer claveGeolocalizacion) {
        if (claveGeolocalizacion != null
                && Validar.numeroPositivo(claveGeolocalizacion)
                && Validar.numeroEntero(claveGeolocalizacion)) {
            this.claveGeolocalizacion = claveGeolocalizacion;
        }
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        if (!Double.isNaN(latitud) && !Double.isInfinite(latitud) && latitud >= -90.0 && latitud <= 90.0) {
            this.latitud = latitud;
        }
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        if (!Double.isNaN(longitud) && !Double.isInfinite(longitud) && longitud >= -180.0 && longitud <= 180.0) {
            this.longitud = longitud;
        }
    }

    public double getRadioKM() {
        return radioKM;
    }

    public void setRadioKM(double radioKM) {
        if (Validar.numeroPositivo(radioKM)) {
            this.radioKM = radioKM;
        }
    }

    public List<EspeciePez> getEspecies() {
        return especies;
    }

    public void setEspecies(List<EspeciePez> especies) {
        this.especies = especies != null ? especies : new ArrayList<>();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ZonaPesca)) {
            return false;
        }
        ZonaPesca other = (ZonaPesca) obj;
        if (this.claveGeolocalizacion != null && other.claveGeolocalizacion != null) {
            return Objects.equals(this.claveGeolocalizacion, other.claveGeolocalizacion);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return claveGeolocalizacion != null ? Objects.hash(claveGeolocalizacion) : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return "ZonaPesca{"
                + "claveGeolocalizacion=" + claveGeolocalizacion
                + ", latitud=" + latitud
                + ", longitud=" + longitud
                + ", radioKM=" + radioKM
                + '}';
    }
}
