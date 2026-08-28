/**
 * Furniture Design Studio — Frontend Application
 * 
 * Lógica del frontend:
 * - Partículas animadas de fondo
 * - Carga dinámica de estilos disponibles
 * - Envío del formulario al agente IA
 * - Renderizado animado de resultados
 */

// ═══════════════════════════════════════════════
// Configuración
// ═══════════════════════════════════════════════
const API_BASE = window.location.origin;

// ═══════════════════════════════════════════════
// Partículas de fondo
// ═══════════════════════════════════════════════
function initParticles() {
    const container = document.getElementById('particles');
    if (!container) return;

    const particleCount = 40;
    for (let i = 0; i < particleCount; i++) {
        const particle = document.createElement('div');
        particle.classList.add('particle');
        particle.style.left = Math.random() * 100 + '%';
        particle.style.animationDuration = (Math.random() * 15 + 10) + 's';
        particle.style.animationDelay = (Math.random() * 10) + 's';
        particle.style.width = (Math.random() * 3 + 1) + 'px';
        particle.style.height = particle.style.width;
        container.appendChild(particle);
    }
}

// ═══════════════════════════════════════════════
// Navbar scroll effect
// ═══════════════════════════════════════════════
function initNavbar() {
    const navbar = document.getElementById('navbar');
    if (!navbar) return;

    window.addEventListener('scroll', () => {
        if (window.scrollY > 50) {
            navbar.classList.add('scrolled');
        } else {
            navbar.classList.remove('scrolled');
        }
    });
}

// ═══════════════════════════════════════════════
// Cargar estilos disponibles
// ═══════════════════════════════════════════════
const STYLES_DATA = [
    {
        nombre: "Moderno",
        icon: "✦",
        descripcion: "Líneas limpias, formas geométricas, materiales como acero, vidrio y acrílico. Diseño minimalista que prioriza la funcionalidad.",
        materiales: ["Acero cromado", "Vidrio templado", "Aluminio anodizado", "Acrílico"]
    },
    {
        nombre: "Rústico",
        icon: "🌿",
        descripcion: "Texturas naturales, tonos cálidos, materiales como madera maciza, mimbre y cerámica. Artesanía que celebra lo orgánico.",
        materiales: ["Madera de roble", "Mimbre natural", "Cerámica artesanal", "Lino"]
    },
    {
        nombre: "Industrial",
        icon: "⚙️",
        descripcion: "Estética de fábrica, acabados raw, materiales como hierro forjado, hormigón y metal reciclado. Carácter urbano auténtico.",
        materiales: ["Hierro forjado", "Hormigón pulido", "Metal reciclado", "Cable textil"]
    }
];

function renderStyles() {
    const grid = document.getElementById('stylesGrid');
    if (!grid) return;

    grid.innerHTML = STYLES_DATA.map(style => `
        <div class="style-card">
            <div class="style-card-icon">${style.icon}</div>
            <h3 class="style-card-name">${style.nombre}</h3>
            <p class="style-card-desc">${style.descripcion}</p>
            <div class="style-materials">
                ${style.materiales.map(m => `<span class="material-tag">${m}</span>`).join('')}
            </div>
        </div>
    `).join('');
}

// ═══════════════════════════════════════════════
// Formulario de diseño
// ═══════════════════════════════════════════════
// ═══════════════════════════════════════════════
// Formulario de diseño
// ═══════════════════════════════════════════════
function initForm() {
    const form = document.getElementById('designForm');
    if (!form) return;

    // API Key toggle accordion
    const apiKeyToggle = document.getElementById('apiKeyToggle');
    const apiKeyContainer = document.getElementById('apiKeyContainer');
    const groqApiKeyInput = document.getElementById('groqApiKey');

    // Cargar API key guardada si existe
    const savedApiKey = localStorage.getItem('groq_api_key');
    if (savedApiKey && groqApiKeyInput) {
        groqApiKeyInput.value = savedApiKey;
        apiKeyToggle.classList.add('active');
        apiKeyContainer.classList.add('open');
    }

    if (apiKeyToggle && apiKeyContainer) {
        apiKeyToggle.addEventListener('click', () => {
            apiKeyToggle.classList.toggle('active');
            apiKeyContainer.classList.toggle('open');
        });
    }

    if (groqApiKeyInput) {
        groqApiKeyInput.addEventListener('change', () => {
            const val = groqApiKeyInput.value.trim();
            if (val) {
                localStorage.setItem('groq_api_key', val);
            } else {
                localStorage.removeItem('groq_api_key');
            }
        });
    }

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        await handleDesignRequest();
    });

    // New Design button
    const newDesignBtn = document.getElementById('newDesignBtn');
    if (newDesignBtn) {
        newDesignBtn.addEventListener('click', () => {
            document.getElementById('results').style.display = 'none';
            document.getElementById('designer').scrollIntoView({ behavior: 'smooth' });
            form.reset();
            // Restaurar API key si estaba guardada
            if (savedApiKey && groqApiKeyInput) {
                groqApiKeyInput.value = savedApiKey;
            }
        });
    }
}

async function handleDesignRequest() {
    const submitBtn = document.getElementById('submitBtn');
    const btnText = submitBtn.querySelector('.btn-text');
    const btnLoading = submitBtn.querySelector('.btn-loading');

    // Obtener valores
    const tipoEspacio = document.getElementById('tipoEspacio').value;
    const presupuesto = document.querySelector('input[name="presupuesto"]:checked');
    const ambiente = document.getElementById('ambiente').value;
    const groqApiKeyInput = document.getElementById('groqApiKey');
    const apiKey = groqApiKeyInput ? groqApiKeyInput.value.trim() : '';

    // Validación
    if (!tipoEspacio || !presupuesto || !ambiente) {
        showNotification('Por favor completa todos los campos requeridos', 'error');
        return;
    }

    // Estado de carga
    submitBtn.disabled = true;
    btnText.style.display = 'none';
    btnLoading.style.display = 'flex';

    try {
        const response = await fetch(`${API_BASE}/api/design`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                tipoEspacio: tipoEspacio,
                presupuesto: presupuesto.value,
                ambiente: ambiente,
                apiKey: apiKey
            })
        });

        if (!response.ok) {
            throw new Error(`Error del servidor: ${response.status}`);
        }

        const data = await response.json();

        if (data.success) {
            renderResults(data);
        } else {
            showNotification(data.error || 'Error al procesar el diseño', 'error');
        }

    } catch (error) {
        console.error('Error:', error);
        showNotification('Error de conexión. ¿Está el servidor Java ejecutándose en localhost:8080?', 'error');
    } finally {
        // Restaurar botón
        submitBtn.disabled = false;
        btnText.style.display = 'flex';
        btnLoading.style.display = 'none';
    }
}

// ═══════════════════════════════════════════════
// Renderizar resultados
// ═══════════════════════════════════════════════
function renderResults(data) {
    const resultsSection = document.getElementById('results');
    
    // Update AI Decision
    const decisionStyle = document.getElementById('decisionStyle');
    const decisionReason = document.getElementById('decisionReason');
    
    decisionStyle.textContent = `Estilo seleccionado: ${data.estilo}`;
    decisionReason.textContent = data.razonIA || 'El agente IA seleccionó el estilo más adecuado basándose en tus requisitos.';

    // Update section title
    document.getElementById('resultTitle').textContent = `Colección ${data.estilo}`;
    document.getElementById('resultReason').textContent = `Diseño generado para: ${data.requisitos.tipoEspacio} · Presupuesto ${data.requisitos.presupuesto} · ${data.requisitos.ambiente}`;

    // Furniture cards
    const furnitureGrid = document.getElementById('furnitureGrid');
    const muebles = data.muebles;

    const icons = {
        silla: '🪑',
        mesa: '🪵',
        lampara: '💡'
    };

    const types = {
        silla: 'Silla',
        mesa: 'Mesa',
        lampara: 'Lámpara'
    };

    furnitureGrid.innerHTML = Object.entries(muebles).map(([key, mueble]) => `
        <div class="furniture-card">
            <div class="furniture-card-header">
                <span class="furniture-type">${types[key] || key}</span>
                <span class="furniture-icon">${icons[key] || '🪑'}</span>
            </div>
            <h3 class="furniture-name">${mueble.nombre}</h3>
            <p class="furniture-desc">${mueble.descripcion}</p>
            <div class="furniture-details">
                <div class="furniture-detail">
                    <span class="detail-label">Material</span>
                    <span class="detail-value">${mueble.material}</span>
                </div>
                <div class="furniture-detail">
                    <span class="detail-label">Color</span>
                    <span class="detail-value">${mueble.color}</span>
                </div>
                <div class="furniture-detail">
                    <span class="detail-label">Estilo</span>
                    <span class="detail-value">${mueble.estilo}</span>
                </div>
            </div>
            <div class="furniture-price">
                <span class="price-label">Precio</span>
                <span class="price-value">$${mueble.precio.toFixed(2)}</span>
            </div>
        </div>
    `).join('');

    // Total price
    document.getElementById('totalPrice').textContent = `$${data.precioTotal.toFixed(2)}`;

    // Show results section with animation
    resultsSection.style.display = 'block';
    
    // Scroll to results
    setTimeout(() => {
        resultsSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 100);
}

// ═══════════════════════════════════════════════
// Notificaciones
// ═══════════════════════════════════════════════
function showNotification(message, type = 'info') {
    // Eliminar notificación existente
    const existing = document.querySelector('.notification');
    if (existing) existing.remove();

    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.innerHTML = `
        <span class="notification-icon">${type === 'error' ? '⚠️' : 'ℹ️'}</span>
        <span class="notification-text">${message}</span>
        <button class="notification-close" onclick="this.parentElement.remove()">✕</button>
    `;

    // Estilos inline para la notificación
    Object.assign(notification.style, {
        position: 'fixed',
        bottom: '24px',
        right: '24px',
        zIndex: '9999',
        display: 'flex',
        alignItems: 'center',
        gap: '12px',
        padding: '16px 24px',
        background: type === 'error' 
            ? 'linear-gradient(135deg, #3d2020, #2B2B2B)' 
            : 'linear-gradient(135deg, #2B2B2B, #565656)',
        border: `1px solid ${type === 'error' ? '#6b3030' : '#565656'}`,
        borderRadius: '12px',
        color: '#E0E0E0',
        fontFamily: "'Inter', sans-serif",
        fontSize: '0.9rem',
        boxShadow: '0 8px 32px rgba(0,0,0,0.4)',
        backdropFilter: 'blur(10px)',
        animation: 'slideInRight 0.4s ease-out'
    });

    // Estilo del botón de cerrar
    const closeBtn = notification.querySelector('.notification-close');
    Object.assign(closeBtn.style, {
        background: 'none',
        border: 'none',
        color: '#848484',
        cursor: 'pointer',
        fontSize: '1rem',
        padding: '4px'
    });

    document.body.appendChild(notification);

    // Agregar keyframe animation
    if (!document.getElementById('notif-style')) {
        const style = document.createElement('style');
        style.id = 'notif-style';
        style.textContent = `
            @keyframes slideInRight {
                from { opacity: 0; transform: translateX(100px); }
                to { opacity: 1; transform: translateX(0); }
            }
        `;
        document.head.appendChild(style);
    }

    // Auto-remove after 6s
    setTimeout(() => {
        if (notification.parentElement) {
            notification.style.transition = '0.4s ease-out';
            notification.style.opacity = '0';
            notification.style.transform = 'translateX(100px)';
            setTimeout(() => notification.remove(), 400);
        }
    }, 6000);
}

// ═══════════════════════════════════════════════
// Intersection Observer para animaciones
// ═══════════════════════════════════════════════
function initScrollAnimations() {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('animate-in');
            }
        });
    }, {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    });

    document.querySelectorAll('.section-header, .uml-box, .style-card').forEach(el => {
        observer.observe(el);
    });
}

// ═══════════════════════════════════════════════
// Inicialización
// ═══════════════════════════════════════════════
document.addEventListener('DOMContentLoaded', () => {
    initParticles();
    initNavbar();
    renderStyles();
    initForm();
    initScrollAnimations();

    console.log('%c🪑 Furniture Design Studio', 'font-size: 24px; font-weight: bold; color: #B3B3B3;');
    console.log('%cAbstract Factory + AI Agent (Groq API)', 'font-size: 12px; color: #848484;');
});
