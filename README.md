# 🪑 Furniture Design Studio — Patrón Abstract Factory con Agente IA

> **Taller de Patrones de Software — Cuarto Semestre (2026)**  
> Implementación del patrón creacional **Abstract Factory** en Java, integrado con un **Agente IA en tiempo de ejecución** (Groq API con modelo `llama-3.3-70b-versatile` / fallback heurístico) y una interfaz web con diseño visual basado en paleta de grises.

---

## 📌 Caso de Estudio

**Estudio de Diseño de Muebles Personalizados**:
Un agente de decisión de Inteligencia Artificial analiza los requerimientos espaciales, de presupuesto y ambientales de un cliente en tiempo de ejecución. Con base en este análisis, el agente selecciona dinámicamente la fábrica concreta adecuada para construir una familia completa y armónica de productos: **Silla**, **Mesa** y **Lámpara**.

> [!NOTE]
> **No es un chatbot**: La IA opera en runtime como un motor de toma de decisiones que instancia y ensambla objetos mediante el patrón de diseño.

---

## 🎨 Paleta de Colores

| Color | Código Hex | Aplicación |
|---|---|---|
| **Charcoal Noir** | `#2B2B2B` | Fondo de tarjetas, contenedores estructurales |
| **Ironclad Grey** | `#565656` | Bordes activos, barras de desplazamiento, botones |
| **Urban Fog** | `#848484` | Partículas interactivas, iconos y etiquetas secundarias |
| **Moonlit Silver** | `#B3B3B3` | Acentos luminosos, bordes destacados, subtítulos |
| **Cloud Veil** | `#E0E0E0` | Tipografía principal y títulos destacados |

---

## 🏛️ Familias de Productos y Fábricas

| Fábrica Concreta | Estilo | Silla | Mesa | Lámpara |
|---|---|---|---|---|
| `ModernFactory` | **Moderno** | Silla Eames Lounge (Acero y cuero) | Mesa Cristal Minimal (Vidrio y acero) | Lámpara Arc LED (Aluminio y acrílico) |
| `RusticFactory` | **Rústico** | Silla Windsor Artesanal (Roble y mimbre) | Mesa Live Edge (Roble macizo) | Lámpara Cerámica Campestre (Cerámica y pino) |
| `IndustrialFactory` | **Industrial** | Silla Tolix Raw (Hierro y cuero) | Mesa Concrete Pipeline (Hormigón y tuberías) | Lámpara Edison Cage (Metal reciclado) |

---

## 🧩 Diagrama de Clases UML

```mermaid
classDiagram
    class Silla {
        <<interface>>
        +getName() String
        +getStyle() String
        +getMaterial() String
        +getDescription() String
        +getColor() String
        +getPrice() double
    }
    class Mesa {
        <<interface>>
        +getName() String
        +getStyle() String
        +getMaterial() String
        +getDescription() String
        +getColor() String
        +getPrice() double
    }
    class Lampara {
        <<interface>>
        +getName() String
        +getStyle() String
        +getMaterial() String
        +getDescription() String
        +getColor() String
        +getPrice() double
    }
    
    class FurnitureFactory {
        <<interface>>
        +crearSilla() Silla
        +crearMesa() Mesa
        +crearLampara() Lampara
        +getEstilo() String
    }
    
    class ModernFactory {
        +crearSilla() Silla
        +crearMesa() Mesa
        +crearLampara() Lampara
        +getEstilo() String
    }
    
    class RusticFactory {
        +crearSilla() Silla
        +crearMesa() Mesa
        +crearLampara() Lampara
        +getEstilo() String
    }
    
    class IndustrialFactory {
        +crearSilla() Silla
        +crearMesa() Mesa
        +crearLampara() Lampara
        +getEstilo() String
    }
    
    class AIDesignAgent {
        +disenarMuebles(tipoEspacio, presupuesto, ambiente) String
        -consultarIA_raw(...) String
        -seleccionarFabrica(estilo) FurnitureFactory
        -inferirEstiloHeuristico(...) String
    }
    
    FurnitureFactory <|.. ModernFactory
    FurnitureFactory <|.. RusticFactory
    FurnitureFactory <|.. IndustrialFactory
    
    AIDesignAgent ..> FurnitureFactory : Selecciona e instancia en runtime
    ModernFactory ..> Silla
    ModernFactory ..> Mesa
    ModernFactory ..> Lampara
    RusticFactory ..> Silla
    RusticFactory ..> Mesa
    RusticFactory ..> Lampara
    IndustrialFactory ..> Silla
    IndustrialFactory ..> Mesa
    IndustrialFactory ..> Lampara
```

---

## 📁 Estructura del Código

```
.
├── src/
│   ├── interfaces/
│   │   ├── Silla.java             # Interfaz de producto abstracto
│   │   ├── Mesa.java              # Interfaz de producto abstracto
│   │   └── Lampara.java           # Interfaz de producto abstracto
│   ├── factory/
│   │   ├── FurnitureFactory.java  # Interfaz Abstract Factory
│   │   ├── ModernFactory.java     # Fábrica concreta y clases de productos Modernos
│   │   ├── RusticFactory.java     # Fábrica concreta y clases de productos Rústicos
│   │   └── IndustrialFactory.java # Fábrica concreta y clases de productos Industriales
│   ├── ai/
│   │   └── AIDesignAgent.java     # Agente IA (Groq API LLaMA 3.3 + Agente Heurístico)
│   ├── server/
│   │   └── FurnitureServer.java   # Servidor HTTP nativo en Java
│   └── TestClient.java            # Suite de pruebas automatizadas
├── frontend/
│   ├── index.html                 # Interfaz visual de usuario
│   ├── styles.css                 # Estilos, efectos y paleta de colores
│   └── app.js                     # Controlador JavaScript cliente
└── README.md
```

---

## 🚀 Guía de Ejecución

### 1. Compilación
Compilar todos los archivos fuente Java:
```bash
javac -d out src/interfaces/*.java src/factory/*.java src/ai/*.java src/server/*.java src/*.java
```

### 2. Iniciar el Servidor

#### Opción A: Con Groq API (Recomendado)
Configura tu clave gratuita de [Groq Console](https://console.groq.com):
```powershell
$env:GROQ_API_KEY="gsk_tu_clave_aqui"
java -cp out server.FurnitureServer
```

#### Opción B: Modo Híbrido (Sin variable de entorno previa)
Puedes iniciar directamente el servidor e ingresar la API Key en el formulario web o permitir que el motor heurístico resuelva las peticiones:
```powershell
java -cp out server.FurnitureServer
```

### 3. Abrir la Aplicación
Abre en tu navegador:
```
http://localhost:8080
```

### 4. Ejecución de Pruebas Automatizadas
Para ejecutar las pruebas en consola de los 3 estilos y la verificación de endpoints:
```bash
java -cp out TestClient
```
