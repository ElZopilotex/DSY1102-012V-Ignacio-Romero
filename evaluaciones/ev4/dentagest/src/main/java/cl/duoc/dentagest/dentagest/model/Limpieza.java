package cl.duoc.dentagest.dentagest.model;

import java.time.LocalDate;

public class Limpieza extends Tratamiento {
    private boolean incluyeFluoracion;

    public Limpieza() {
    }

    public Limpieza(int idTratamiento, String codigo, Paciente paciente, int piezaDental,
                    double costoBase, LocalDate fechaRealizacion, String estado, boolean incluyeFluoracion) {
        super(idTratamiento, codigo, paciente, piezaDental, costoBase, fechaRealizacion, estado);
        this.incluyeFluoracion = incluyeFluoracion;
    }

    public boolean isIncluyeFluoracion() {
        return incluyeFluoracion;
    }

    public void setIncluyeFluoracion(boolean incluyeFluoracion) {
        this.incluyeFluoracion = incluyeFluoracion;
    }

    @Override
    public double calcularCostoFinal() {
        return incluyeFluoracion ? getCostoBase() + 15000 : getCostoBase();
    }

    @Override
    public String getTipoTratamiento() {
        return "LIMPIEZA";
    }

    @Override
    public String getDetalleEspecifico() {
        return incluyeFluoracion ? "Con fluoración (+$15.000)" : "Sin fluoración";
    }
}