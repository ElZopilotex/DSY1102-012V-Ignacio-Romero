package cl.duoc.dentagest.dentagest.model;

import java.time.LocalDate;

public abstract class Tratamiento implements Facturable {
    private int idTratamiento;
    private String codigo;
    private Paciente paciente;
    private int piezaDental;
    private double costoBase;
    private LocalDate fechaRealizacion;
    private String estado;

    public Tratamiento() {
    }

    public Tratamiento(int idTratamiento, String codigo, Paciente paciente, int piezaDental,
                       double costoBase, LocalDate fechaRealizacion, String estado) {
        this.idTratamiento = idTratamiento;
        this.codigo = codigo;
        this.paciente = paciente;
        this.piezaDental = piezaDental;
        this.costoBase = costoBase;
        this.fechaRealizacion = fechaRealizacion;
        this.estado = estado;
    }

    public abstract String getTipoTratamiento();

    public abstract String getDetalleEspecifico();

    public int getIdTratamiento() {
        return idTratamiento;
    }

    public void setIdTratamiento(int idTratamiento) {
        this.idTratamiento = idTratamiento;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public int getPiezaDental() {
        return piezaDental;
    }

    public void setPiezaDental(int piezaDental) {
        this.piezaDental = piezaDental;
    }

    public double getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(double costoBase) {
        this.costoBase = costoBase;
    }

    public LocalDate getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(LocalDate fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double calcularCostoFinal(double porcentajeDescuento) {
        double total = calcularCostoFinal();
        if (porcentajeDescuento > 0 && porcentajeDescuento <= 100) {
            return total - (total * (porcentajeDescuento / 100.0));
        }
        return total;
    }

}