package factory;

import interfaces.Silla;
import interfaces.Mesa;
import interfaces.Lampara;

/**
 * Fábrica concreta para muebles de estilo MODERNO.
 * 
 * Produce una familia coherente de muebles modernos con materiales como
 * acero cromado, vidrio templado y acrílico translúcido.
 * Líneas limpias, formas geométricas y acabados pulidos.
 */
public class ModernFactory implements FurnitureFactory {

    @Override
    public Silla crearSilla() {
        return new SillaModerna();
    }

    @Override
    public Mesa crearMesa() {
        return new MesaModerna();
    }

    @Override
    public Lampara crearLampara() {
        return new LamparaModerna();
    }

    @Override
    public String getEstilo() {
        return "Moderno";
    }

    // ──────────────────────────────────────────────
    // Productos concretos del estilo Moderno
    // ──────────────────────────────────────────────

    /**
     * Silla moderna con estructura de acero cromado y asiento ergonómico de cuero sintético.
     */
    static class SillaModerna implements Silla {
        @Override
        public String getName() { return "Silla Eames Lounge"; }

        @Override
        public String getStyle() { return "Moderno"; }

        @Override
        public String getMaterial() { return "Acero cromado y cuero sintético"; }

        @Override
        public String getDescription() {
            return "Silla ergonómica de líneas limpias con base giratoria de acero cromado. "
                 + "Asiento moldeado en cuero sintético premium con soporte lumbar integrado. "
                 + "Inspirada en el diseño escandinavo contemporáneo.";
        }

        @Override
        public String getColor() { return "Gris platino"; }

        @Override
        public double getPrice() { return 450.00; }
    }

    /**
     * Mesa moderna con superficie de vidrio templado y patas de acero inoxidable.
     */
    static class MesaModerna implements Mesa {
        @Override
        public String getName() { return "Mesa Cristal Minimal"; }

        @Override
        public String getStyle() { return "Moderno"; }

        @Override
        public String getMaterial() { return "Vidrio templado y acero inoxidable"; }

        @Override
        public String getDescription() {
            return "Mesa de comedor con superficie de vidrio templado de 12mm y estructura "
                 + "de acero inoxidable pulido. Diseño minimalista que permite ver a través, "
                 + "creando una sensación de amplitud en el espacio.";
        }

        @Override
        public String getColor() { return "Transparente con detalles plateados"; }

        @Override
        public double getPrice() { return 780.00; }
    }

    /**
     * Lámpara moderna con difusor de acrílico y cuerpo de aluminio anodizado.
     */
    static class LamparaModerna implements Lampara {
        @Override
        public String getName() { return "Lámpara Arc LED"; }

        @Override
        public String getStyle() { return "Moderno"; }

        @Override
        public String getMaterial() { return "Aluminio anodizado y acrílico translúcido"; }

        @Override
        public String getDescription() {
            return "Lámpara de pie con arco extensible de aluminio anodizado mate. "
                 + "Difusor esférico de acrílico translúcido con luz LED regulable. "
                 + "Control táctil de intensidad y temperatura de color.";
        }

        @Override
        public String getColor() { return "Negro mate con difusor blanco"; }

        @Override
        public double getPrice() { return 320.00; }
    }
}
