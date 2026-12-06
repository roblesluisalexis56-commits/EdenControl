package edencontrol;

/** Ubicacion destinada a guardar existencias. */
public class Almacen extends Ubicacion {
    private String zonaAlmacenamiento;

    public Almacen(String codigo, String nombre, String zonaAlmacenamiento) {
        super(codigo, nombre);
        this.zonaAlmacenamiento = obligatorio(zonaAlmacenamiento, "zona de almacenamiento");
    }

    public String getZonaAlmacenamiento() { return zonaAlmacenamiento; }

    public void setZonaAlmacenamiento(String zonaAlmacenamiento) {
        this.zonaAlmacenamiento = obligatorio(zonaAlmacenamiento, "zona de almacenamiento");
    }

    @Override
    public String getTipo() { return "Almacen"; }

    @Override
    public String descripcion() {
        return super.descripcion() + " | Zona: " + zonaAlmacenamiento;
    }
}
