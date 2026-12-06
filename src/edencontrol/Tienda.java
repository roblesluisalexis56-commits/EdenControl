package edencontrol;

/** Ubicacion destinada a la exhibicion y comercializacion de muebles. */
public class Tienda extends Ubicacion {
    private String horarioAtencion;

    public Tienda(String codigo, String nombre, String horarioAtencion) {
        super(codigo, nombre);
        this.horarioAtencion = obligatorio(horarioAtencion, "horario de atencion");
    }

    public String getHorarioAtencion() { return horarioAtencion; }

    public void setHorarioAtencion(String horarioAtencion) {
        this.horarioAtencion = obligatorio(horarioAtencion, "horario de atencion");
    }

    @Override
    public String getTipo() { return "Tienda"; }

    @Override
    public String descripcion() {
        return super.descripcion() + " | Horario: " + horarioAtencion;
    }
}
