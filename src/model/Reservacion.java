package model;

import java.util.Date;

public class Reservacion {
    private int noReservacion;
    private int idEmpleado;
    private int idAula;
    private int idUsuario;
    private Date fecha;
    private int cantHoras;
    private String comentario;
    private String estado;

    public Reservacion() {}

    public Reservacion(int idEmpleado, int idAula, int idUsuario, Date fecha, int cantHoras, String comentario, String estado) {
        this.idEmpleado = idEmpleado;
        this.idAula = idAula;
        this.idUsuario = idUsuario;
        this.fecha = fecha;
        this.cantHoras = cantHoras;
        this.comentario = comentario;
        this.estado = estado;
    }

    public int getNoReservacion() { return noReservacion; }
    public void setNoReservacion(int noReservacion) { this.noReservacion = noReservacion; }

    public int getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(int idEmpleado) { this.idEmpleado = idEmpleado; }

    public int getIdAula() { return idAula; }
    public void setIdAula(int idAula) { this.idAula = idAula; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public int getCantHoras() { return cantHoras; }
    public void setCantHoras(int cantHoras) { this.cantHoras = cantHoras; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Reservacion{" +
                "noReservacion=" + noReservacion +
                ", idEmpleado=" + idEmpleado +
                ", idAula=" + idAula +
                ", idUsuario=" + idUsuario +
                ", fecha=" + fecha +
                ", cantHoras=" + cantHoras +
                ", estado='" + estado + '\'' +
                '}';
    }
}
