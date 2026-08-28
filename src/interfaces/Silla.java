package interfaces;

/**
 * Interfaz abstracta para el producto Silla.
 * Define el contrato que todas las sillas concretas deben implementar,
 * independientemente de su estilo (Moderno, Rústico, Industrial).
 */
public interface Silla {
    String getName();
    String getStyle();
    String getMaterial();
    String getDescription();
    String getColor();
    double getPrice();
}
