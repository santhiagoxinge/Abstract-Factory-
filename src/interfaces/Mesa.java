package interfaces;

/**
 * Interfaz abstracta para el producto Mesa.
 * Define el contrato que todas las mesas concretas deben implementar,
 * independientemente de su estilo (Moderno, Rústico, Industrial).
 */
public interface Mesa {
    String getName();
    String getStyle();
    String getMaterial();
    String getDescription();
    String getColor();
    double getPrice();
}
