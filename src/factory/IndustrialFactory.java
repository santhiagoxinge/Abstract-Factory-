package factory;

import interfaces.Silla;
import interfaces.Mesa;
import interfaces.Lampara;

/**
 * Fábrica concreta para muebles de estilo INDUSTRIAL.
 * 
 * Produce una familia coherente de muebles industriales con materiales como
 * hierro forjado, hormigón pulido y metal reciclado.
 * Estética de fábrica, tuberías expuestas y acabados raw.
 */
public class IndustrialFactory implements FurnitureFactory {

    @Override
    public Silla crearSilla() {
        return new SillaIndustrial();
    }

    @Override
    public Mesa crearMesa() {
        return new MesaIndustrial();
    }

    @Override
    public Lampara crearLampara() {
        return new LamparaIndustrial();
    }

    @Override
    public String getEstilo() {
        return "Industrial";
    }

    // ──────────────────────────────────────────────
    // Productos concretos del estilo Industrial
    // ──────────────────────────────────────────────

    /**
     * Silla industrial con estructura de hierro forjado y asiento de cuero desgastado.
     */
    static class SillaIndustrial implements Silla {
        @Override
        public String getName() { return "Silla Tolix Raw"; }

        @Override
        public String getStyle() { return "Industrial"; }

        @Override
        public String getMaterial() { return "Hierro forjado y cuero desgastado"; }

        @Override
        public String getDescription() {
            return "Silla apilable de hierro forjado con acabado óxido controlado. "
                 + "Asiento de cuero genuino con efecto desgastado vintage. "
                 + "Remaches expuestos y soldaduras visibles como elementos decorativos.";
        }

        @Override
        public String getColor() { return "Negro óxido con asiento marrón desgastado"; }

        @Override
        public double getPrice() { return 350.00; }
    }

    /**
     * Mesa industrial con tablero de hormigón pulido y patas de tubería.
     */
    static class MesaIndustrial implements Mesa {
        @Override
        public String getName() { return "Mesa Concrete Pipeline"; }

        @Override
        public String getStyle() { return "Industrial"; }

        @Override
        public String getMaterial() { return "Hormigón pulido y tuberías de acero"; }

        @Override
        public String getDescription() {
            return "Mesa de trabajo con tablero de hormigón pulido de alto rendimiento. "
                 + "Estructura de tuberías de acero negro con conectores de fontanería "
                 + "visibles. Bordes biselados y superficie sellada con resina epoxi.";
        }

        @Override
        public String getColor() { return "Gris hormigón con estructura negra"; }

        @Override
        public double getPrice() { return 850.00; }
    }

    /**
     * Lámpara industrial con jaula de metal y bombilla Edison expuesta.
     */
    static class LamparaIndustrial implements Lampara {
        @Override
        public String getName() { return "Lámpara Edison Cage"; }

        @Override
        public String getStyle() { return "Industrial"; }

        @Override
        public String getMaterial() { return "Metal reciclado y cable textil"; }

        @Override
        public String getDescription() {
            return "Lámpara colgante con jaula protectora de metal reciclado y soldado a mano. "
                 + "Cable textil trenzado ajustable en altura. Bombilla Edison de filamento "
                 + "de carbono visible que emite una luz ámbar cálida y envolvente.";
        }

        @Override
        public String getColor() { return "Negro mate con cable textil rojo"; }

        @Override
        public double getPrice() { return 220.00; }
    }
}
