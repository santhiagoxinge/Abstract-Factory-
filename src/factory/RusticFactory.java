package factory;

import interfaces.Silla;
import interfaces.Mesa;
import interfaces.Lampara;

/**
 * Fábrica concreta para muebles de estilo RÚSTICO.
 * 
 * Produce una familia coherente de muebles rústicos con materiales como
 * madera maciza de roble, mimbre natural y cerámica artesanal.
 * Texturas naturales, tonos cálidos y acabados artesanales.
 */
public class RusticFactory implements FurnitureFactory {

    @Override
    public Silla crearSilla() {
        return new SillaRustica();
    }

    @Override
    public Mesa crearMesa() {
        return new MesaRustica();
    }

    @Override
    public Lampara crearLampara() {
        return new LamparaRustica();
    }

    @Override
    public String getEstilo() {
        return "Rústico";
    }

    // ──────────────────────────────────────────────
    // Productos concretos del estilo Rústico
    // ──────────────────────────────────────────────

    /**
     * Silla rústica tallada a mano en madera de roble con asiento de mimbre.
     */
    static class SillaRustica implements Silla {
        @Override
        public String getName() { return "Silla Windsor Artesanal"; }

        @Override
        public String getStyle() { return "Rústico"; }

        @Override
        public String getMaterial() { return "Madera de roble macizo y mimbre natural"; }

        @Override
        public String getDescription() {
            return "Silla Windsor tallada a mano en madera de roble macizo con acabado "
                 + "envejecido natural. Asiento trenzado en mimbre con respaldo de "
                 + "varillas torneadas. Cada pieza es única con vetas naturales visibles.";
        }

        @Override
        public String getColor() { return "Roble natural envejecido"; }

        @Override
        public double getPrice() { return 280.00; }
    }

    /**
     * Mesa rústica de madera maciza con borde vivo (live edge).
     */
    static class MesaRustica implements Mesa {
        @Override
        public String getName() { return "Mesa Live Edge Roble"; }

        @Override
        public String getStyle() { return "Rústico"; }

        @Override
        public String getMaterial() { return "Madera de roble macizo con borde vivo"; }

        @Override
        public String getDescription() {
            return "Mesa de comedor con tablero de roble macizo de borde vivo (live edge), "
                 + "preservando la forma orgánica del tronco original. Base de caballete "
                 + "cruzado con ensambles de caja y espiga. Acabado con aceite de tung natural.";
        }

        @Override
        public String getColor() { return "Marrón miel con vetas doradas"; }

        @Override
        public double getPrice() { return 950.00; }
    }

    /**
     * Lámpara rústica con pantalla de cerámica artesanal y base de madera.
     */
    static class LamparaRustica implements Lampara {
        @Override
        public String getName() { return "Lámpara Cerámica Campestre"; }

        @Override
        public String getStyle() { return "Rústico"; }

        @Override
        public String getMaterial() { return "Cerámica artesanal y madera de pino"; }

        @Override
        public String getDescription() {
            return "Lámpara de mesa con cuerpo de cerámica artesanal esmaltada a mano. "
                 + "Base torneada en madera de pino con acabado cera de abejas. "
                 + "Pantalla de lino crudo que filtra una luz cálida y acogedora.";
        }

        @Override
        public String getColor() { return "Terracota con pantalla lino crudo"; }

        @Override
        public double getPrice() { return 180.00; }
    }
}
