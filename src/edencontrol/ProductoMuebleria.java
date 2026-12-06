package edencontrol;

/** Producto y variante comercial individualizable en el inventario. */
public class ProductoMuebleria implements Reportable {
    private final String codigo;
    private String nombre;
    private String categoria;
    private String color;
    private String material;
    private double precioCompra;
    private double precioVenta;
    private static int totalInstancias = 0;

    public ProductoMuebleria(String codigo, String nombre, String categoria,
                             String color, String material, double precioCompra,
                             double precioVenta) {
        this.codigo = obligatorio(codigo, "codigo");
        this.nombre = obligatorio(nombre, "nombre");
        this.categoria = obligatorio(categoria, "categoria");
        this.color = obligatorio(color, "color");
        this.material = obligatorio(material, "material");
        validarPrecio(precioCompra);
        validarPrecio(precioVenta);
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        totalInstancias++;
    }

    public ProductoMuebleria(String codigo, String nombre, String categoria,
                             String color, double precioCompra, double precioVenta) {
        this(codigo, nombre, categoria, color, "No especificado", precioCompra, precioVenta);
    }

    private static String obligatorio(String valor, String campo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty() || limpio.codePoints().anyMatch(c ->
                Character.isISOControl(c) || c == 0x2028 || c == 0x2029)) {
            throw new IllegalArgumentException("El " + campo + " es obligatorio.");
        }
        return limpio;
    }

    private static void validarPrecio(double valor) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("El precio debe ser un numero no negativo y finito.");
        }
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public String getColor() { return color; }
    public String getMaterial() { return material; }
    public double getPrecioCompra() { return precioCompra; }
    public double getPrecioVenta() { return precioVenta; }
    public static int getTotalInstancias() { return totalInstancias; }

    public void setPrecioVenta(double nuevoPrecio) {
        validarPrecio(nuevoPrecio);
        this.precioVenta = nuevoPrecio;
    }

    public String ficha() {
        return codigo + " | " + nombre + " | " + categoria + " | "
             + color + " | S/ " + String.format(java.util.Locale.US, "%.2f", precioVenta);
    }
    @Override
    public String generarReporte() {
        return ficha();
    }
}
