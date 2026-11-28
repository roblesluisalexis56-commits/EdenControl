package edencontrol;

/** Espacio fisico: tienda o almacen. */
public class Ubicacion {
    private final String codigo;
    private String nombre;
    private String tipo;

    public Ubicacion(String codigo, String nombre, String tipo) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("La ubicacion requiere codigo, nombre y tipo.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.tipo = tipo.trim();
    }

    protected static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    protected String datosBase() {
        return codigo + " | " + nombre + " | " + tipo;
    }

    public String descripcion() { return datosBase(); }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
}
