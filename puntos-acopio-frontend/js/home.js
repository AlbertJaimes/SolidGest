// home.js
// Se encarga de: inicializar el mapa del hero y cargar los puntos
// reales desde el backend, tanto para pintarlos en el mapa como
// para actualizar el contador "puntos activos ahora mismo"

// Inicializamos AOS (animaciones al hacer scroll) apenas carga la página
AOS.init({
    duration: 700,
    once: true, // la animación solo ocurre una vez, no cada vez que se hace scroll de vuelta
});

// Coordenadas aproximadas del centro de Bucaramanga, para centrar
// el mapa aunque todavía no haya puntos cargados

// Coordenadas aproximadas del centro de Bucaramanga, las sigue usando
// el mapa completo de la sección "Puntos activos" más abajo
const CENTRO_BUCARAMANGA = [7.1193, -73.1227];

// Solo actualizamos el contador del hero — el mapa real y sus
// marcadores viven únicamente en la sección "Puntos activos",
// evitando cargar Leaflet dos veces para lo mismo
async function actualizarContadorHero() {
    try {
        const puntos = await apiFetch("/puntos");
        document.querySelector("#statPuntos .hero-stat-numero").textContent = puntos.length;
        document.querySelector("#statPuntos .hero-stat-texto").textContent =
            puntos.length === 1 ? "punto activo ahora mismo" : "puntos activos ahora mismo";
    } catch (error) {
        console.error("Error al obtener el contador de puntos:", error);
        document.querySelector("#statPuntos .hero-stat-numero").textContent = "0";
    }
}

actualizarContadorHero();

// ============================================
// UTILIDAD: escapar HTML
// ============================================
// Todo texto que viene del backend y se inserta con innerHTML pasa
// por aquí. Sin esto, un nombre como "<img onerror=...>" se ejecutaría
// como código en el navegador de quien visita la página (ataque XSS)
function esc(texto) {
    return String(texto ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}

// Pone "1 punto" / "2 puntos" en singular o plural según corresponda
function pluralizar(n, singular, plural) {
    return `${n} ${n === 1 ? singular : plural}`;
}

// ============================================
// TABLERO DEL HERO: necesidades más urgentes (datos reales)
// ============================================
async function cargarTableroHero() {
    const cont = document.getElementById("tableroFichas");
    try {
        const puntos = await apiFetch("/puntos");

        // Pedimos las necesidades de todos los puntos en paralelo
        const listas = await Promise.all(puntos.map(async p => {
            try {
                const necesidades = await apiFetch(`/puntos/${p.id}/necesidades`);
                return necesidades.map(n => ({ ...n, puntoNombre: p.nombre }));
            } catch (e) { return []; }
        }));

        // Ordenamos por prioridad (urgente primero) y dejamos solo 4
        const orden = { URGENTE: 0, ALTA: 1, MEDIA: 2, BAJA: 3 };
        const top = listas.flat()
            .sort((a, b) => (orden[a.prioridad] ?? 9) - (orden[b.prioridad] ?? 9))
            .slice(0, 4);

        if (top.length === 0) {
            cont.innerHTML = `<p class="tablero-vacio mb-0">Por ahora ningún punto reporta necesidades activas.</p>`;
            return;
        }

        cont.innerHTML = top.map(n => `
            <div class="ficha">
                <span class="ficha-franja p-${esc(n.prioridad.toLowerCase())}"></span>
                <div>
                    <p class="ficha-nombre">${esc(n.suministroNombre)} <span class="fw-normal">· ${esc(n.presentacionNombre)}</span></p>
                    <p class="ficha-punto"><i class="bi bi-geo-alt"></i> ${esc(n.puntoNombre)}</p>
                </div>
                <div class="ficha-cantidad">${esc(n.cantidadNecesaria)} ${esc(n.unidadAbreviatura)}
                    <small>${esc(n.prioridad.charAt(0) + n.prioridad.slice(1).toLowerCase())}</small>
                </div>
            </div>
        `).join("");
    } catch (error) {
        cont.innerHTML = `<p class="tablero-vacio mb-0">No se pudo cargar el tablero. Intenta de nuevo en unos minutos.</p>`;
    }
}
cargarTableroHero();


// ============================================
// MAPA COMPLETO + LISTADO DE PUNTOS
// ============================================

// Creamos un segundo mapa, independiente del mapa del hero,
// para la sección de listado completo
const mapaCompleto = L.map("mapaCompleto").setView(CENTRO_BUCARAMANGA, 13);

L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    maxZoom: 19,
}).addTo(mapaCompleto);

// Guardamos los marcadores en un objeto, usando el id del punto como clave,
// para poder encontrarlos rápido cuando el usuario haga click en la lista
const marcadoresPorId = {};

async function cargarListadoCompleto() {
    const contenedorLista = document.getElementById("listaPuntos");

    try {
        const puntos = await apiFetch("/puntos");

        if (puntos.length === 0) {
            contenedorLista.innerHTML = `<p class="text-muted">Aún no hay puntos de acopio activos.</p>`;
            return;
        }

        // Limpiamos el "Cargando..." inicial
        contenedorLista.innerHTML = "";

        // Por cada punto: creamos su marcador en el mapa completo,
        // Y su tarjeta correspondiente en la lista lateral
        for (const punto of puntos) {

            const marcador = L.marker([punto.latitud, punto.longitud]).addTo(mapaCompleto);
            marcador.bindPopup(`<strong>${esc(punto.nombre)}</strong><br>${esc(punto.direccion)}, ${esc(punto.municipio)}`);
            marcadoresPorId[punto.id] = marcador;

            // Consultamos cuántas necesidades activas tiene este punto,
            // para mostrar la insignia en su tarjeta (dato real, no decorativo)
            let cantidadNecesidades = 0;
            try {
                const necesidades = await apiFetch(`/puntos/${punto.id}/necesidades`);
                cantidadNecesidades = necesidades.length;
            } catch (e) {
                // Si falla esta consulta puntual, seguimos sin la insignia,
                // no bloqueamos el resto de la lista por un solo punto
            }

            const item = document.createElement("div");
            item.className = "punto-item";
            item.innerHTML = `
                <p class="punto-item-nombre">${esc(punto.nombre)}</p>
                <p class="punto-item-direccion">
                    <i class="bi bi-geo-alt"></i> ${esc(punto.direccion)}, ${esc(punto.municipio)}
                </p>
                ${cantidadNecesidades > 0
                    ? `<span class="punto-item-badge">${pluralizar(cantidadNecesidades, "necesidad activa", "necesidades activas")}</span>`
                    : ""
                }
                <div><button class="btn btn-sm btn-outline-hero mt-2">Ver detalles</button></div>
            `;

            // Al hacer click en la tarjeta: centramos el mapa en ese punto,
            // abrimos su popup, y marcamos visualmente la tarjeta como "activa"
            item.addEventListener("click", () => {
                mapaCompleto.setView([punto.latitud, punto.longitud], 16);
                marcador.openPopup();

                document.querySelectorAll(".punto-item").forEach(el => el.classList.remove("activo"));
                item.classList.add("activo");

                abrirDetallePunto(punto.id);
            });

            contenedorLista.appendChild(item);
        }

    } catch (error) {
        console.error("Error al cargar el listado de puntos:", error);
        contenedorLista.innerHTML = `<p class="text-danger">No se pudo cargar la lista de puntos.</p>`;
    }
}
// ============================================
// MODAL DE DETALLE COMPLETO DE UN PUNTO
// ============================================

// Mismo mapa de traducción de días que usamos en el dashboard del
// responsable, para mostrar "Lunes" en vez de "LUNES" al ciudadano
const DIAS_LABEL_PUBLICO = {
    LUNES: "Lunes", MARTES: "Martes", MIERCOLES: "Miércoles",
    JUEVES: "Jueves", VIERNES: "Viernes", SABADO: "Sábado", DOMINGO: "Domingo"
};

// Orden fijo para mostrar los días de la semana en secuencia lógica,
// sin importar en qué orden el backend los haya devuelto
const ORDEN_DIAS = ["LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"];

async function abrirDetallePunto(puntoId) {
    const modalElemento = document.getElementById("modalDetallePunto");
    const modal = new bootstrap.Modal(modalElemento);
    const contenido = document.getElementById("modalPuntoContenido");

    // Reseteamos el contenido a "Cargando..." cada vez que se abre,
    // para no mostrar por un instante los datos del punto anterior
    document.getElementById("modalPuntoNombre").textContent = "Cargando...";
    contenido.innerHTML = `<p class="text-muted">Cargando información...</p>`;
    modal.show();

    try {
        // Pedimos en paralelo el detalle completo del punto (que ya
        // incluye horarios) y sus necesidades activas con su descripción real
        const [punto, necesidades] = await Promise.all([
            apiFetch(`/puntos/${puntoId}`),
            apiFetch(`/puntos/${puntoId}/necesidades`),
        ]);

        document.getElementById("modalPuntoNombre").textContent = punto.nombre; // textContent ya escapa solo

        contenido.innerHTML = `
            ${punto.descripcion ? `<p>${esc(punto.descripcion)}</p>` : ""}

            <div class="row g-3 mb-4">
                <div class="col-md-6">
                    <p class="mb-1"><i class="bi bi-geo-alt-fill text-muted"></i>
                        ${esc(punto.direccion)}, ${esc(punto.municipio)}, ${esc(punto.departamento)}</p>
                    <p class="mb-1"><i class="bi bi-telephone-fill text-muted"></i>
                        ${esc(punto.telefono) || "No registrado"}</p>
                    <p class="mb-0"><i class="bi bi-envelope-fill text-muted"></i>
                        ${esc(punto.email) || "No registrado"}</p>
                </div>
                <div class="col-md-6">
                    <p class="fw-bold mb-2">Horario de atención</p>
                    ${construirTablaHorarioPublico(punto.horarios)}
                </div>
            </div>

            <hr>

            <p class="fw-bold mb-2">Necesidades activas</p>
            ${construirListaNecesidadesPublico(necesidades)}
        `;

    } catch (error) {
        contenido.innerHTML = `<div class="alert alert-danger">No se pudo cargar la información: ${error.message}</div>`;
    }
}

function construirTablaHorarioPublico(horarios) {
    if (!horarios || horarios.length === 0) {
        return `<p class="text-muted small">Horario no registrado por el responsable.</p>`;
    }

    // Ordenamos los horarios según ORDEN_DIAS, en vez de mostrar el
    // orden en que el backend los haya devuelto (que depende de cuándo
    // el responsable los fue creando, no del orden natural de la semana)
    const horariosOrdenados = [...horarios].sort(
        (a, b) => ORDEN_DIAS.indexOf(a.diaSemana) - ORDEN_DIAS.indexOf(b.diaSemana)
    );

    return `
        <ul class="list-unstyled small mb-0">
            ${horariosOrdenados.map(h => `
                <li class="d-flex justify-content-between border-bottom py-1">
                    <span class="horario-dia">${DIAS_LABEL_PUBLICO[h.diaSemana] || h.diaSemana}</span>
                    <span class="horario-dia ${h.cerrado ? 'text-muted' : ''}">
                        ${h.cerrado ? 'Cerrado' : `${h.horaApertura?.slice(0,5)} - ${h.horaCierre?.slice(0,5)}`}
                    </span>
                </li>
            `).join("")}
        </ul>
    `;
}

function construirListaNecesidadesPublico(necesidades) {
    if (necesidades.length === 0) {
        return `<p class="text-muted">Este punto no tiene necesidades activas registradas por el momento.</p>`;
    }

    // Ordenamos por prioridad, de más urgente a menos, para que lo
    // más importante se vea primero sin que el ciudadano tenga que
    // leer toda la lista
    const ordenPrioridad = { URGENTE: 0, ALTA: 1, MEDIA: 2, BAJA: 3 };
    const ordenadas = [...necesidades].sort(
        (a, b) => ordenPrioridad[a.prioridad] - ordenPrioridad[b.prioridad]
    );

    return `
        <div class="list-group">
            ${ordenadas.map(n => `
                <div class="list-group-item d-flex justify-content-between align-items-start">
                    <div>
                        <strong>${esc(n.suministroNombre)} - ${esc(n.presentacionNombre)}</strong>
                        <p class="mb-0 text-muted small">
                            ${esc(n.cantidadNecesaria)} ${esc(n.unidadAbreviatura)}
                            ${n.descripcion ? ` · ${esc(n.descripcion)}` : ""}
                        </p>
                    </div>
                    <span class="punto-item-badge badge-prioridad-${n.prioridad.toLowerCase()}">${n.prioridad.charAt(0) + n.prioridad.slice(1).toLowerCase()}</span>
                </div>
            `).join("")}
        </div>
    `;
}

cargarListadoCompleto();

