package factory;

import interfaces.Silla;
import interfaces.Mesa;
import interfaces.Lampara;

/**
 * Interfaz Abstract Factory para la creación de familias de muebles.
 * 
 * Cada fábrica concreta (Moderno, Rústico, Industrial) implementa esta interfaz
 * para producir una familia coherente de productos: Silla, Mesa y Lámpara.
 * 
 * El agente IA selecciona en runtime cuál fábrica concreta utilizar
 * según los requisitos del usuario.
 */
public interface FurnitureFactory {

    /**
     * Crea una silla del estilo correspondiente a esta fábrica.
     * @return Una instancia concreta de Silla
     */
    Silla crearSilla();

    /**
     * Crea una mesa del estilo correspondiente a esta fábrica.
     * @return Una instancia concreta de Mesa
     */
    Mesa crearMesa();

    /**
     * Crea una lámpara del estilo correspondiente a esta fábrica.
     * @return Una instancia concreta de Lampara
     */
    Lampara crearLampara();

    /**
     * Retorna el nombre del estilo de esta fábrica.
     * @return El estilo (ej: "Moderno", "Rústico", "Industrial")
     */
    String getEstilo();
}
