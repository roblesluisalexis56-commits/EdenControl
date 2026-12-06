package edencontrol;

/** Espacio fisico: tienda o almacen. */
public abstract class Ubicacion implements Reportable {
    private final String codigo;
    private final String nombre;

    protected Ubicacion(String codigo, String nombre) {
        this.codigo = obligatorio(codigo, "codigo");
        this.nombre = obligatorio(nombre, "nombre");
    }

    protected static String obligatorio(String valor, String campo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty() || limpio.codePoints().anyMatch(c ->
                Character.isISOControl(c) || c == 0x2028 || c == 0x2029)) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return limpio;
    }

    protected String datosBase() {
        return codigo + " | " + nombre + " | " + getTipo();
    }

    public String descripcion() { return datosBase(); }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public abstract String getTipo();
    @Override
    public String generarReporte() {
        return descripcion();
    }
}
