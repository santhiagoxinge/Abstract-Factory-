package interfaces;

/**
 * Interfaz abstracta para el producto Lámpara.
 * Define el contrato que todas las lámparas concretas deben implementar,
 * independientemente de su estilo (Moderno, Rústico, Industrial).
 */
public interface Lampara {
    String getName();
    String getStyle();
    String getMaterial();
    String getDescription();
    String getColor();
    double getPrice();
}
