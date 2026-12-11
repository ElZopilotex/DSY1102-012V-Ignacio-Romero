package cl.duoc.dentagest.dentagest.model;

public class Paciente {
    private int idPaciente;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Paciente() {
    }

    public Paciente(int idPaciente, String rut, String nombreCompleto, String telefono, String correo) {
        this.idPaciente = idPaciente;
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
    }
    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
