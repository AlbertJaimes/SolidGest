// dashboard-admin.js

// ============================================
// PROTECCIÓN DE ACCESO
// ============================================
const token = localStorage.getItem("token");
const rol = localStorage.getItem("rol");

if (!token || rol !== "ADMINISTRADOR") {
    window.location.href = "login.html";
}

document.getElementById("nombreUsuario").textContent = localStorage.getItem("nombre") || "Administrador";

// ============================================
// CERRAR SESIÓN
// ============================================
document.getElementById("btnCerrarSesion").addEventListener("click", () => {
    localStorage.removeItem("token");
    localStorage.removeItem("rol");
    localStorage.removeItem("nombre");
    window.location.href = "login.html";
});

// ============================================
// SIDEBAR RESPONSIVE
// ============================================
document.getElementById("btnToggleSidebar").addEventListener("click", () => {
    document.querySelector(".dash-sidebar").classList.toggle("abierto");
});

// esc(): escapa HTML de todo texto que viene del backend antes de
// insertarlo con innerHTML (evita que un texto malicioso se ejecute: XSS)
function esc(texto) {
    return String(texto ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}
// humanizar(): "URGENTE" -> "Urgente"
function humanizar(valor) {
    const t = String(valor ?? "");
    return t.charAt(0) + t.slice(1).toLowerCase();
}

// ============================================
// NAVEGACIÓN ENTRE SECCIONES
// ============================================
const botonesNav = document.querySelectorAll(".dash-nav-item");
const secciones = document.querySelectorAll(".dash-seccion");

botonesNav.forEach((boton) => {
    boton.addEventListener("click", () => {
        const seccionId = boton.dataset.seccion;

        botonesNav.forEach((b) => b.classList.remove("activo"));
        boton.classList.add("activo");

        secciones.forEach((s) => s.classList.add("d-none"));
        document.getElementById(`seccion-${seccionId}`).classList.remove("d-none");

        document.querySelector(".dash-sidebar").classList.remove("abierto");

        if (seccionId === "resumen" && typeof cargarResumen === "function") cargarResumen();
        if (seccionId === "solicitudes-registro" && typeof cargarSolicitudesRegistro === "function") cargarSolicitudesRegistro();
        if (seccionId === "solicitudes-suministro" && typeof cargarSolicitudesSuministro === "function") cargarSolicitudesSuministro();
        if (seccionId === "catalogo" && typeof cargarCatalogo === "function") cargarCatalogo();
    });
});

// Formatea fecha ISO a texto legible en español (mismo helper que en
// el dashboard del responsable, lo repetimos aquí porque son archivos
// JS independientes que no comparten estado entre sí)
function formatearFecha(fechaIso) {
    if (!fechaIso) return "";
    const texto = String(fechaIso);
    const tieneZona = /(?:Z|[+-]\d{2}:\d{2})$/.test(texto);
    const fecha = new Date(tieneZona ? texto : texto + "Z");
    if (Number.isNaN(fecha.getTime())) return texto;
    return fecha.toLocaleString("es-CO", {
        timeZone: "America/Bogota",
        day: "2-digit", month: "2-digit", year: "numeric",
        hour: "2-digit", minute: "2-digit"
    });
}

// ============================================
// SECCIÓN: RESUMEN GENERAL (estadísticas)
// ============================================
// Todos los datos vienen de UN solo endpoint del backend:
// GET /api/admin/estadisticas  (EstadisticasController)

// Paleta de los gráficos. Los colores tienen significado fijo en todo el
// panel: rojo SOLO para urgente/rechazado, ámbar para pendiente/alta,
// salvia para lo positivo, teal para lo neutro
const COLOR = {
    teal: "#1B3A3F", ambar: "#E2A33B", ambarOscuro: "#C88A28",
    salvia: "#4C7A63", urgente: "#B5432E", gris: "#B9C2BD", texto: "#4A5A5E",
};
const COLOR_PRIORIDAD = { BAJA: COLOR.gris, MEDIA: COLOR.salvia, ALTA: COLOR.ambar, URGENTE: COLOR.urgente };
const COLOR_ESTADO_NEC = { ACTIVA: COLOR.salvia, CUBIERTA: COLOR.teal, CANCELADA: COLOR.gris };
const COLOR_ESTADO_SOL = { PENDIENTE: COLOR.ambar, APROBADA: COLOR.salvia, RECHAZADA: COLOR.urgente };

// Guardamos los gráficos creados para destruirlos al volver a la sección:
// Chart.js no permite dibujar dos veces sobre el mismo canvas
let graficosActivos = [];

// Tipografía y estilo base de todos los gráficos
Chart.defaults.font.family = "'Archivo', sans-serif";
Chart.defaults.font.size = 12;
Chart.defaults.color = COLOR.texto;

async function cargarResumen() {
    const contenedor = document.getElementById("contenidoResumen");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const e = await apiFetch("/admin/estadisticas");

        // Los badges del sidebar salen de las mismas estadísticas
        actualizarBadge("badgeSolicitudesRegistro", e.solicitudesRegistroPendientes);
        actualizarBadge("badgeSolicitudesSuministro", e.solicitudesSuministroPendientes);

        contenedor.innerHTML = `
            <!-- Indicadores -->
            <div class="row g-3 mb-4">
                ${tarjetaKpi(e.puntosActivos, "Puntos activos", "bi-geo-alt")}
                ${tarjetaKpi(e.responsablesActivos, "Responsables", "bi-people")}
                ${tarjetaKpi(e.necesidadesActivas, "Necesidades activas", "bi-clipboard2-heart")}
                ${tarjetaKpi(e.suministrosCatalogo, "Suministros en catálogo", "bi-box-seam")}
                ${tarjetaKpi(e.solicitudesRegistroPendientes, "Registros pendientes", "bi-person-check", e.solicitudesRegistroPendientes > 0)}
                ${tarjetaKpi(e.solicitudesSuministroPendientes, "Propuestas pendientes", "bi-inbox", e.solicitudesSuministroPendientes > 0)}
            </div>

            <!-- Gráficos: 2 por fila en pantallas grandes -->
            <div class="row g-3">
                ${panelGrafico("Necesidades activas por prioridad", "gPrioridad", "col-lg-6")}
                ${panelGrafico("Estado de todas las necesidades", "gEstado", "col-lg-6")}
                ${panelGrafico("Categorías más solicitadas", "gCategoria", "col-lg-6")}
                ${panelGrafico("Puntos con más necesidades activas", "gPunto", "col-lg-6")}
                ${panelGrafico("Movimientos de inventario (últimos 6 meses)", "gMovimientos", "col-12")}
                ${panelGrafico("Solicitudes de registro", "gSolReg", "col-lg-6")}
                ${panelGrafico("Propuestas de suministro", "gSolSum", "col-lg-6")}
            </div>
        `;

        // Destruimos los gráficos de la visita anterior
        graficosActivos.forEach(g => g.destroy());
        graficosActivos = [];

        graficosActivos.push(
            crearDona("gPrioridad", e.necesidadesPorPrioridad, COLOR_PRIORIDAD, humanizar),
            crearDona("gEstado", e.necesidadesPorEstado, COLOR_ESTADO_NEC, humanizar),
            crearBarrasHorizontales("gCategoria", e.necesidadesPorCategoria, COLOR.teal),
            crearBarrasHorizontales("gPunto", e.necesidadesPorPunto, COLOR.ambarOscuro),
            crearLineaMovimientos("gMovimientos", e),
            crearBarrasEstados("gSolReg", e.solicitudesRegistroPorEstado),
            crearBarrasEstados("gSolSum", e.solicitudesSuministroPorEstado),
        );
        graficosActivos = graficosActivos.filter(Boolean);

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// Tarjeta numérica. "destacar" la marca en ámbar (algo pendiente por atender)
function tarjetaKpi(valor, etiqueta, icono, destacar = false) {
    return `
        <div class="col-6 col-md-4 col-xl-2">
            <div class="kpi ${destacar ? "kpi-destacado" : ""}">
                <i class="bi ${icono}"></i>
                <div class="kpi-numero">${valor}</div>
                <div class="kpi-etiqueta">${etiqueta}</div>
            </div>
        </div>`;
}

// Panel con título + canvas dentro de un contenedor de altura fija.
// La altura fija + maintainAspectRatio:false evita los gráficos
// "pixelados" o deformados que teníamos antes
function panelGrafico(titulo, idCanvas, columnas) {
    return `
        <div class="${columnas}">
            <div class="dash-card h-100">
                <p class="dash-card-titulo">${titulo}</p>
                <div class="grafico-contenedor"><canvas id="${idCanvas}"></canvas></div>
            </div>
        </div>`;
}

// Si todos los valores son 0 no dibujamos nada: mostramos un mensaje
function sinDatos(idCanvas, valores) {
    if (valores.some(v => v > 0)) return false;
    const cont = document.getElementById(idCanvas).parentElement;
    cont.innerHTML = `<div class="grafico-vacio">Aún no hay datos para mostrar</div>`;
    return true;
}

// --- DONA: para pocas categorías que suman un total ---
function crearDona(idCanvas, datos, colores, etiquetaFn) {
    const claves = Object.keys(datos);
    const valores = claves.map(k => datos[k]);
    if (sinDatos(idCanvas, valores)) return null;

    return new Chart(document.getElementById(idCanvas), {
        type: "doughnut",
        data: {
            labels: claves.map(etiquetaFn),
            datasets: [{ data: valores, backgroundColor: claves.map(k => colores[k]), borderColor: "#fff", borderWidth: 3 }],
        },
        options: {
            responsive: true, maintainAspectRatio: false, cutout: "62%",
            plugins: { legend: { position: "right", labels: { usePointStyle: true, padding: 14 } } },
        },
    });
}

// --- BARRAS HORIZONTALES: para rankings con nombres largos ---
function crearBarrasHorizontales(idCanvas, datos, color) {
    const claves = Object.keys(datos);
    const valores = claves.map(k => datos[k]);
    if (sinDatos(idCanvas, valores)) return null;

    return new Chart(document.getElementById(idCanvas), {
        type: "bar",
        data: { labels: claves, datasets: [{ data: valores, backgroundColor: color, borderRadius: 3, barThickness: 22 }] },
        options: {
            indexAxis: "y", responsive: true, maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { beginAtZero: true, ticks: { stepSize: 1, precision: 0 }, grid: { color: "#E6EAE8" } },
                y: { grid: { display: false } },
            },
        },
    });
}

// --- BARRAS por estado de solicitud (colores con significado) ---
function crearBarrasEstados(idCanvas, datos) {
    const claves = Object.keys(datos);
    const valores = claves.map(k => datos[k]);
    if (sinDatos(idCanvas, valores)) return null;

    return new Chart(document.getElementById(idCanvas), {
        type: "bar",
        data: {
            labels: claves.map(humanizar),
            datasets: [{ data: valores, backgroundColor: claves.map(k => COLOR_ESTADO_SOL[k]), borderRadius: 3, maxBarThickness: 64 }],
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1, precision: 0 }, grid: { color: "#E6EAE8" } },
                x: { grid: { display: false } },
            },
        },
    });
}

// --- LÍNEAS: entradas vs salidas por mes ---
function crearLineaMovimientos(idCanvas, e) {
    if (sinDatos(idCanvas, [...e.entradasPorMes, ...e.salidasPorMes])) return null;

    const serie = (nombre, datos, color) => ({
        label: nombre, data: datos, borderColor: color, backgroundColor: color,
        borderWidth: 2.5, tension: 0.3, pointRadius: 4, pointBackgroundColor: "#fff", pointBorderWidth: 2,
    });

    return new Chart(document.getElementById(idCanvas), {
        type: "line",
        data: {
            labels: e.mesesEtiquetas,
            datasets: [serie("Entradas", e.entradasPorMes, COLOR.salvia), serie("Salidas", e.salidasPorMes, COLOR.ambarOscuro)],
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            interaction: { mode: "index", intersect: false },
            plugins: { legend: { position: "top", align: "end", labels: { usePointStyle: true } } },
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1, precision: 0 }, grid: { color: "#E6EAE8" } },
                x: { grid: { display: false } },
            },
        },
    });
}

function actualizarBadge(idElemento, cantidad) {
    const badge = document.getElementById(idElemento);
    if (cantidad > 0) {
        badge.textContent = cantidad;
        badge.classList.remove("d-none");
    } else {
        badge.classList.add("d-none");
    }
}

// ============================================
// SECCIÓN: SOLICITUDES DE REGISTRO
// ============================================

async function cargarSolicitudesRegistro() {
    const contenedor = document.getElementById("contenidoSolicitudesRegistro");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const solicitudes = await apiFetch("/admin/solicitudes-registro");
        actualizarBadge("badgeSolicitudesRegistro", solicitudes.length);

        if (solicitudes.length === 0) {
            contenedor.innerHTML = `<div class="dash-card"><div class="estado-vacio"><i class="bi bi-check2-circle"></i><p><strong>Todo al día</strong>No hay solicitudes de registro pendientes.</p></div></div>`;
            return;
        }

        contenedor.innerHTML = `
            <div class="dash-card">
                <table class="table dash-tabla mb-0">
                    <thead>
                        <tr>
                            <th>Solicitante</th>
                            <th>Correo</th>
                            <th>Organización</th>
                            <th>Fecha</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        ${solicitudes.map(s => `
                            <tr>
                                <td>${esc(s.usuario.nombre)} ${esc(s.usuario.apellido)}</td>
                                <td>${esc(s.usuario.email)}</td>
                                <td class="text-muted">${s.organizacion ? esc(s.organizacion.nombre) : "-"}</td>
                                <td class="text-muted">${formatearFecha(s.fechaSolicitud)}</td>
                                <td class="text-nowrap">
                                    <button class="btn btn-sm btn-acento" data-aprobar-registro="${s.id}">
                                        <i class="bi bi-check2"></i> Aprobar
                                    </button>
                                    <button class="btn btn-sm btn-outline-danger" data-rechazar-registro="${s.id}">
                                        <i class="bi bi-x"></i> Rechazar
                                    </button>
                                </td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;

        contenedor.querySelectorAll("[data-aprobar-registro]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.aprobarRegistro;
                if (!(await confirmarAccion("¿Confirmas aprobar esta solicitud de registro?", { titulo: "Aprobar registro", textoOk: "Aprobar" }))) return;

                try {
                    await apiFetch(`/admin/solicitudes-registro/${id}/aprobar`, { method: "PUT" });
                    cargarSolicitudesRegistro();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

        contenedor.querySelectorAll("[data-rechazar-registro]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.rechazarRegistro;

                // El backend EXIGE una observación al rechazar (lo validamos
                // en SolicitudRegistroService.rechazar), así que la pedimos
                // aquí con prompt() — simple pero suficiente para este caso
                const observacion = await pedirTexto("Motivo del rechazo (obligatorio)", { titulo: "Rechazar solicitud", textoOk: "Rechazar" });
                if (observacion === null) return; // el admin canceló el prompt
                if (!observacion.trim()) {
                    mostrarToast("Debes indicar un motivo para rechazar la solicitud.", "error");
                    return;
                }

                try {
                    await apiFetch(`/admin/solicitudes-registro/${id}/rechazar`, {
                        method: "PUT",
                        body: JSON.stringify({ observacionAdmin: observacion }),
                    });
                    cargarSolicitudesRegistro();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// ============================================
// SECCIÓN: SOLICITUDES DE SUMINISTRO
// ============================================

async function cargarSolicitudesSuministro() {
    const contenedor = document.getElementById("contenidoSolicitudesSuministro");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        // Necesitamos categorías y unidades disponibles para el formulario
        // de aprobación (el admin debe asignar una unidad base obligatoria)
        const [solicitudes, categorias, unidades] = await Promise.all([
            apiFetch("/admin/solicitudes-suministro"),
            apiFetch("/admin/catalogo/categorias"),
            apiFetch("/admin/catalogo/unidades"),
        ]);

        if (solicitudes.length === 0) {
            contenedor.innerHTML = `<div class="dash-card"><div class="estado-vacio"><i class="bi bi-check2-circle"></i><p><strong>Todo al día</strong>No hay solicitudes de registro pendientes.</p></div></div>`;
            return;
        }

        contenedor.innerHTML = solicitudes.map(s => `
            <div class="dash-card">
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <div>
                        <strong>${esc(s.nombrePropuesto)}</strong>
                        <p class="text-muted mb-0 small">
                            Propuesto por ${esc(s.usuarioNombre)} — ${formatearFecha(s.fechaSolicitud)}
                        </p>
                    </div>
                </div>
                <p class="text-muted">${s.descripcion || "Sin descripción"}</p>

                <form class="row g-2 align-items-end" data-form-aprobar="${s.id}">
                    <div class="col-md-4">
                        <label class="form-label small">Categoría</label>
                        <select class="form-select form-select-sm" name="categoriaId">
                            ${categorias.map(c => `
                                <option value="${c.id}" ${s.categoriaNombre === c.nombre ? "selected" : ""}>
                                    ${esc(c.nombre)}
                                </option>
                            `).join("")}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small">Unidad base</label>
                        <select class="form-select form-select-sm" name="unidadBaseId" required>
                            <option value="">Selecciona...</option>
                            ${unidades.map(u => `<option value="${u.id}">${esc(u.nombre)} (${esc(u.abreviatura)})</option>`).join("")}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small">Nombre final</label>
                        <input type="text" class="form-control form-control-sm" name="nombreFinal" value="${esc(s.nombrePropuesto)}">
                    </div>
                    <div class="col-md-2 d-flex gap-1">
                        <button type="submit" class="btn btn-sm btn-acento w-100">Aprobar</button>
                    </div>
                </form>
                <button class="btn btn-sm btn-outline-danger mt-2" data-rechazar-suministro="${s.id}">
                    <i class="bi bi-x"></i> Rechazar propuesta
                </button>
            </div>
        `).join("");

        // Un formulario de aprobación por cada tarjeta
        contenedor.querySelectorAll("[data-form-aprobar]").forEach(form => {
            form.addEventListener("submit", async (evento) => {
                evento.preventDefault();
                const id = form.dataset.formAprobar;
                const datosForm = new FormData(form);

                const datos = {
                    unidadBaseId: parseInt(datosForm.get("unidadBaseId")),
                    categoriaId: parseInt(datosForm.get("categoriaId")),
                    nombreFinal: datosForm.get("nombreFinal"),
                };

                try {
                    await apiFetch(`/admin/solicitudes-suministro/${id}/aprobar`, {
                        method: "PUT",
                        body: JSON.stringify(datos),
                    });
                    cargarSolicitudesSuministro();
                } catch (error) {
                    mostrarToast("Error al aprobar: " + error.message, "error");
                }
            });
        });

        contenedor.querySelectorAll("[data-rechazar-suministro]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.rechazarSuministro;
                const observacion = await pedirTexto("Motivo del rechazo (obligatorio)", { titulo: "Rechazar solicitud", textoOk: "Rechazar" });
                if (observacion === null) return;
                if (!observacion.trim()) {
                    mostrarToast("Debes indicar un motivo para rechazar la propuesta.", "error");
                    return;
                }

                try {
                    await apiFetch(`/admin/solicitudes-suministro/${id}/rechazar`, {
                        method: "PUT",
                        body: JSON.stringify({ observacionAdmin: observacion }),
                    });
                    cargarSolicitudesSuministro();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// ============================================
// SECCIÓN: CATÁLOGO
// ============================================

// Guardamos qué pestaña del catálogo está activa, para poder recargar
// solo esa al hacer cambios, sin perder la posición del usuario
let catalogoTabActiva = "categorias";

function cargarCatalogo() {
    const contenedor = document.getElementById("contenidoCatalogo");

    contenedor.innerHTML = `
        <ul class="nav nav-pills mb-4" id="catalogoTabs">
            <li class="nav-item">
                <button class="nav-link catalogo-tab active" data-tab="categorias">Categorías</button>
            </li>
            <li class="nav-item">
                <button class="nav-link catalogo-tab" data-tab="unidades">Unidades de medida</button>
            </li>
            <li class="nav-item">
                <button class="nav-link catalogo-tab" data-tab="suministros">Suministros</button>
            </li>
        </ul>
        <div id="catalogoContenido"></div>
    `;

    contenedor.querySelectorAll(".catalogo-tab").forEach(tab => {
        tab.addEventListener("click", () => {
            contenedor.querySelectorAll(".catalogo-tab").forEach(t => t.classList.remove("active"));
            tab.classList.add("active");
            catalogoTabActiva = tab.dataset.tab;
            renderizarTabCatalogo();
        });
    });

    renderizarTabCatalogo();
}

function renderizarTabCatalogo() {
    if (catalogoTabActiva === "categorias") cargarCategorias();
    if (catalogoTabActiva === "unidades") cargarUnidades();
    if (catalogoTabActiva === "suministros") cargarSuministrosAdmin();
}

// --- CATEGORÍAS ---
async function cargarCategorias() {
    const contenedor = document.getElementById("catalogoContenido");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const categorias = await apiFetch("/admin/catalogo/categorias");

        contenedor.innerHTML = `
            <div class="dash-card">
                <p class="dash-card-titulo">Nueva categoría</p>
                <form id="formCategoria" class="row g-2 align-items-end">
                    <div class="col-md-4">
                        <input type="text" class="form-control" id="catNombre" placeholder="Nombre" required>
                    </div>
                    <div class="col-md-6">
                        <input type="text" class="form-control" id="catDescripcion" placeholder="Descripción (opcional)">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-acento w-100">Crear</button>
                    </div>
                </form>
            </div>
            <div class="dash-card">
                <table class="table dash-tabla mb-0">
                    <thead><tr><th>Nombre</th><th>Descripción</th><th>Estado</th><th></th></tr></thead>
                    <tbody>
                        ${categorias.map(c => `
                            <tr>
                                <td>${esc(c.nombre)}</td>
                                <td class="text-muted">${c.descripcion || "-"}</td>
                                <td><span class="badge-estado badge-${c.activo ? 'activa' : 'cancelada'}">${c.activo ? 'Activa' : 'Inactiva'}</span></td>
                                <td>
                                    <button class="btn btn-sm btn-outline-hero" data-toggle-categoria="${c.id}" data-activo="${c.activo}">
                                        ${c.activo ? "Desactivar" : "Reactivar"}
                                    </button>
                                </td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;

        document.getElementById("formCategoria").addEventListener("submit", async (evento) => {
            evento.preventDefault();
            try {
                await apiFetch("/admin/catalogo/categorias", {
                    method: "POST",
                    body: JSON.stringify({
                        nombre: document.getElementById("catNombre").value,
                        descripcion: document.getElementById("catDescripcion").value,
                    }),
                });
                cargarCategorias();
            } catch (error) {
                mostrarToast("Error: " + error.message, "error");
            }
        });

        contenedor.querySelectorAll("[data-toggle-categoria]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.toggleCategoria;
                const estaActivo = boton.dataset.activo === "true";
                const accion = estaActivo ? "desactivar" : "reactivar";
                try {
                    await apiFetch(`/admin/catalogo/categorias/${id}/${accion}`, { method: "PUT" });
                    cargarCategorias();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// --- UNIDADES DE MEDIDA ---
async function cargarUnidades() {
    const contenedor = document.getElementById("catalogoContenido");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const unidades = await apiFetch("/admin/catalogo/unidades");

        contenedor.innerHTML = `
            <div class="dash-card">
                <p class="dash-card-titulo">Nueva unidad</p>
                <form id="formUnidad" class="row g-2 align-items-end">
                    <div class="col-md-3">
                        <input type="text" class="form-control" id="uniNombre" placeholder="Nombre (ej: Litro)" required>
                    </div>
                    <div class="col-md-2">
                        <input type="text" class="form-control" id="uniAbreviatura" placeholder="Abrev. (L)" required>
                    </div>
                    <div class="col-md-3">
                        <select class="form-select" id="uniTipo" required>
                            <option value="CANTIDAD">Cantidad</option>
                            <option value="MASA">Masa</option>
                            <option value="VOLUMEN">Volumen</option>
                            <option value="LONGITUD">Longitud</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-acento w-100">Crear</button>
                    </div>
                </form>
            </div>
            <div class="dash-card">
                <table class="table dash-tabla mb-0">
                    <thead><tr><th>Nombre</th><th>Abrev.</th><th>Tipo</th><th>Estado</th><th></th></tr></thead>
                    <tbody>
                        ${unidades.map(u => `
                            <tr>
                                <td>${esc(u.nombre)}</td>
                                <td>${esc(u.abreviatura)}</td>
                                <td class="text-muted">${esc(u.tipo)}</td>
                                <td><span class="badge-estado badge-${u.activo ? 'activa' : 'cancelada'}">${u.activo ? 'Activa' : 'Inactiva'}</span></td>
                                <td>
                                    <button class="btn btn-sm btn-outline-hero" data-toggle-unidad="${u.id}" data-activo="${u.activo}">
                                        ${u.activo ? "Desactivar" : "Reactivar"}
                                    </button>
                                </td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;

        document.getElementById("formUnidad").addEventListener("submit", async (evento) => {
            evento.preventDefault();
            try {
                await apiFetch("/admin/catalogo/unidades", {
                    method: "POST",
                    body: JSON.stringify({
                        nombre: document.getElementById("uniNombre").value,
                        abreviatura: document.getElementById("uniAbreviatura").value,
                        tipo: document.getElementById("uniTipo").value,
                    }),
                });
                cargarUnidades();
            } catch (error) {
                mostrarToast("Error: " + error.message, "error");
            }
        });

        contenedor.querySelectorAll("[data-toggle-unidad]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.toggleUnidad;
                const estaActivo = boton.dataset.activo === "true";
                const accion = estaActivo ? "desactivar" : "reactivar";
                try {
                    await apiFetch(`/admin/catalogo/unidades/${id}/${accion}`, { method: "PUT" });
                    cargarUnidades();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// --- SUMINISTROS + PRESENTACIONES ---
async function cargarSuministrosAdmin() {
    const contenedor = document.getElementById("catalogoContenido");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const [suministros, categorias, unidades] = await Promise.all([
            apiFetch("/admin/catalogo/suministros"),
            apiFetch("/admin/catalogo/categorias"),
            apiFetch("/admin/catalogo/unidades"),
        ]);

        contenedor.innerHTML = `
            <div class="dash-card">
                <p class="dash-card-titulo">Nuevo suministro</p>
                <form id="formSuministro" class="row g-2 align-items-end">
                    <div class="col-md-3">
                        <input type="text" class="form-control" id="supNombre" placeholder="Nombre" required>
                    </div>
                    <div class="col-md-3">
                        <input type="text" class="form-control" id="supDescripcion" placeholder="Descripción">
                    </div>
                    <div class="col-md-3">
                        <select class="form-select" id="supCategoria" required>
                            ${categorias.map(c => `<option value="${c.id}">${esc(c.nombre)}</option>`).join("")}
                        </select>
                    </div>
                    <div class="col-md-2">
                        <select class="form-select" id="supUnidadBase" required>
                            ${unidades.map(u => `<option value="${u.id}">${esc(u.abreviatura)}</option>`).join("")}
                        </select>
                    </div>
                    <div class="col-md-1">
                        <button type="submit" class="btn btn-acento w-100">+</button>
                    </div>
                </form>
            </div>

            ${suministros.map(s => `
                <div class="dash-card">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <strong>${esc(s.nombre)}</strong>
                        <span class="text-muted small">${esc(s.categoriaNombre)} · base: ${esc(s.unidadBaseAbreviatura)}</span>
                    </div>

                    <table class="table dash-tabla mb-3">
                        <thead><tr><th>Presentación</th><th>Cantidad</th><th>Factor conversión</th></tr></thead>
                        <tbody>
                            ${s.presentaciones.length > 0 ? s.presentaciones.map(p => `
                                <tr>
                                    <td>${esc(p.nombre)}</td>
                                    <td>${p.cantidad} ${esc(p.unidadAbreviatura)}</td>
                                    <td class="text-muted">${p.factorConversion}</td>
                                </tr>
                            `).join("") : `<tr><td colspan="3" class="text-muted">Sin presentaciones aún</td></tr>`}
                        </tbody>
                    </table>

                    <form class="row g-2 align-items-end" data-form-presentacion="${s.id}">
                        <div class="col-md-3">
                            <input type="text" class="form-control form-control-sm" name="nombre" placeholder="Ej: Garrafa 5 L" required>
                        </div>
                        <div class="col-md-2">
                            <input type="number" step="any" class="form-control form-control-sm" name="cantidad" placeholder="Cantidad" required>
                        </div>
                        <div class="col-md-2">
                            <select class="form-select form-select-sm" name="unidadId" required>
                                ${unidades.map(u => `<option value="${u.id}">${esc(u.abreviatura)}</option>`).join("")}
                            </select>
                        </div>
                        <div class="col-md-3">
                            <input type="number" step="any" class="form-control form-control-sm" name="factorConversion" placeholder="Factor de conversión" required>
                        </div>
                        <div class="col-md-2">
                            <button type="submit" class="btn btn-sm btn-outline-hero w-100">Agregar presentación</button>
                        </div>
                    </form>
                </div>
            `).join("")}
        `;

        document.getElementById("formSuministro").addEventListener("submit", async (evento) => {
            evento.preventDefault();
            try {
                await apiFetch("/admin/catalogo/suministros", {
                    method: "POST",
                    body: JSON.stringify({
                        nombre: document.getElementById("supNombre").value,
                        descripcion: document.getElementById("supDescripcion").value,
                        categoriaId: parseInt(document.getElementById("supCategoria").value),
                        unidadBaseId: parseInt(document.getElementById("supUnidadBase").value),
                    }),
                });
                cargarSuministrosAdmin();
            } catch (error) {
                mostrarToast("Error: " + error.message, "error");
            }
        });

        contenedor.querySelectorAll("[data-form-presentacion]").forEach(form => {
            form.addEventListener("submit", async (evento) => {
                evento.preventDefault();
                const suministroId = form.dataset.formPresentacion;
                const datosForm = new FormData(form);

                try {
                    await apiFetch("/admin/catalogo/presentaciones", {
                        method: "POST",
                        body: JSON.stringify({
                            suministroId: parseInt(suministroId),
                            nombre: datosForm.get("nombre"),
                            cantidad: parseFloat(datosForm.get("cantidad")),
                            unidadId: parseInt(datosForm.get("unidadId")),
                            factorConversion: parseFloat(datosForm.get("factorConversion")),
                        }),
                    });
                    cargarSuministrosAdmin();
                } catch (error) {
                    mostrarToast("Error al agregar presentación: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// Cargamos el resumen apenas entra a la página (es la sección inicial)
cargarResumen();