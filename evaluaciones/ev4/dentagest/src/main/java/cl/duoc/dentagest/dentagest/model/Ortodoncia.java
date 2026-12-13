package cl.duoc.dentagest.dentagest.model;

import java.time.LocalDate;

public class Ortodoncia extends Tratamiento {

    private int duracionMeses;

    public Ortodoncia() {
    }

    public Ortodoncia(int idTratamiento, String codigo, Paciente paciente, int piezaDental,
                      double costoBase, LocalDate fechaRealizacion, String estado, int duracionMeses) {
        super(idTratamiento, codigo, paciente, piezaDental, costoBase, fechaRealizacion, estado);
        this.duracionMeses = duracionMeses;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    @Override
    public double calcularCostoFinal() {
        if (duracionMeses > 12) {
            return getCostoBase() + (duracionMeses - 12) * 5000;
        }
        return getCostoBase();
    }

    @Override
    public String getTipoTratamiento() {
        return "ORTODONCIA";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Duración: " + duracionMeses + " meses";
    }
}