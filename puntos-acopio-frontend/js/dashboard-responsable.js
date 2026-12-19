// dashboard-responsable.js

// ============================================
// PROTECCIÓN DE ACCESO
// ============================================
// Antes de mostrar cualquier cosa, verificamos que exista un token
// Y que el rol guardado sea específicamente RESPONSABLE. Si alguien
// intenta entrar a esta página sin login, o siendo ADMINISTRADOR,
// lo mandamos de vuelta al login inmediatamente
const token = localStorage.getItem("token");
const rol = localStorage.getItem("rol");

if (!token || rol !== "RESPONSABLE") {
    window.location.href = "login.html";
}

// Mostramos el nombre del usuario guardado en localStorage desde el login
document.getElementById("nombreUsuario").textContent = localStorage.getItem("nombre") || "Responsable";

// ============================================
// CERRAR SESIÓN
// ============================================
document.getElementById("btnCerrarSesion").addEventListener("click", () => {
    // Limpiamos todo lo relacionado a la sesión, no solo el token,
    // para no dejar datos de un usuario "pegados" para el siguiente login
    localStorage.removeItem("token");
    localStorage.removeItem("rol");
    localStorage.removeItem("nombre");
    window.location.href = "login.html";
});


// ============================================
// UTILIDADES DE VISTA
// ============================================
// esc(): escapa HTML. TODO texto que venga del backend (nombres,
// descripciones, motivos...) debe pasar por aquí antes de ir a innerHTML,
// o un texto como "<img onerror=...>" se ejecutaría como código (XSS)
function esc(texto) {
    return String(texto ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}

// humanizar(): "URGENTE" -> "Urgente", "ACTIVA" -> "Activa"
function humanizar(valor) {
    const t = String(valor ?? "");
    return t.charAt(0) + t.slice(1).toLowerCase();
}

// vacio(): bloque de "no hay nada aún" con ícono, título y texto
function vacio(icono, titulo, texto) {
    return `<div class="estado-vacio"><i class="bi ${icono}"></i><p><strong>${titulo}</strong>${texto}</p></div>`;
}

// ============================================
// SIDEBAR RESPONSIVE (mostrar/ocultar en móvil)
// ============================================
document.getElementById("btnToggleSidebar").addEventListener("click", () => {
    document.querySelector(".dash-sidebar").classList.toggle("abierto");
});

// ============================================
// NAVEGACIÓN ENTRE SECCIONES
// ============================================
const botonesNav = document.querySelectorAll(".dash-nav-item");
const secciones = document.querySelectorAll(".dash-seccion");

botonesNav.forEach((boton) => {
    boton.addEventListener("click", () => {
        const seccionId = boton.dataset.seccion;

        // Actualizamos qué botón se ve como "activo"
        botonesNav.forEach((b) => b.classList.remove("activo"));
        boton.classList.add("activo");

        // Mostramos solo la sección correspondiente, ocultamos las demás
        secciones.forEach((s) => s.classList.add("d-none"));
        document.getElementById(`seccion-${seccionId}`).classList.remove("d-none");

        // En móvil, cerramos el sidebar automáticamente al elegir una sección,
        // para no tapar el contenido después de navegar
        document.querySelector(".dash-sidebar").classList.remove("abierto");

        // Llamamos a la función de carga de datos correspondiente a esa
        // sección, para traer información fresca cada vez que se visita
        // (las funciones cargarSeccionX() las definimos en los pasos siguientes)
        if (seccionId === "mi-punto" && typeof cargarMiPunto === "function") cargarMiPunto();
        if (seccionId === "inventario" && typeof cargarInventario === "function") cargarInventario();
        if (seccionId === "necesidades" && typeof cargarNecesidades === "function") cargarNecesidades();
        if (seccionId === "notificaciones" && typeof cargarNotificaciones === "function") cargarNotificaciones();
        if (seccionId === "informes" && typeof cargarInformes === "function") cargarInformes();
    });
});
// ============================================
// SECCIÓN: MI PUNTO
// ============================================

const DIAS_SEMANA = ["LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES", "SABADO", "DOMINGO"];
const DIAS_LABEL = {
    LUNES: "Lunes", MARTES: "Martes", MIERCOLES: "Miércoles",
    JUEVES: "Jueves", VIERNES: "Viernes", SABADO: "Sábado", DOMINGO: "Domingo"
};

async function cargarMiPunto() {
    const contenedor = document.getElementById("contenidoMiPunto");

    try {
        // Intentamos obtener el punto del responsable
        const punto = await apiFetch("/responsable/punto");
        renderizarPuntoExistente(contenedor, punto);

    } catch (error) {
        // Si el error es porque aún no tiene punto, mostramos el formulario
        // de creación en vez de un mensaje de error crudo
        if (error.message.includes("Aún no has registrado")) {
            renderizarFormularioCrearPunto(contenedor);
        } else {
            contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
        }
    }
}

// --- Vista cuando YA existe el punto ---
function renderizarPuntoExistente(contenedor, punto) {
    contenedor.innerHTML = `
        <div class="dash-card">
            <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                <div>
                    <h2 class="h4 mb-2">${esc(punto.nombre)}</h2>
                    <span class="badge-estado badge-${esc(punto.estado.toLowerCase())}">${humanizar(punto.estado)}</span>
                </div>
                <button class="btn btn-outline-hero btn-sm" id="btnEditarPunto">
                    <i class="bi bi-pencil"></i> Editar datos
                </button>
            </div>
            <!-- Lista de datos: etiqueta a la izquierda, valor a la derecha -->
            <dl class="dato-lista">
                <dt>Dirección</dt><dd>${esc(punto.direccion)}, ${esc(punto.municipio)}, ${esc(punto.departamento)}</dd>
                <dt>Teléfono</dt><dd>${esc(punto.telefono) || '<span class="text-muted">No registrado</span>'}</dd>
                <dt>Correo</dt><dd>${esc(punto.email) || '<span class="text-muted">No registrado</span>'}</dd>
                ${punto.descripcion ? `<dt>Descripción</dt><dd>${esc(punto.descripcion)}</dd>` : ""}
            </dl>
        </div>

        <div class="dash-card">
            <p class="dash-card-titulo">Horario de atención</p>
            <p class="text-muted small">Define la hora de apertura y cierre de cada día. Marca "Cerrado" si ese día no atiendes. Los ciudadanos verán este horario en el mapa.</p>
            <form id="formHorario">
                <div id="listaHorarios" class="estado-cargando">Cargando horario...</div>
                <button type="submit" class="btn btn-acento mt-3" id="btnGuardarHorario">
                    <i class="bi bi-check2"></i> Guardar horario
                </button>
            </form>
        </div>
    `;

    cargarHorarios();

    document.getElementById("btnEditarPunto").addEventListener("click", () => {
        renderizarFormularioEditarPunto(contenedor, punto);
    });

    // Guardamos los 7 días (uno por petición, igual que antes: el endpoint
    // recibe un día a la vez y crea o actualiza según exista)
    document.getElementById("formHorario").addEventListener("submit", async (evento) => {
        evento.preventDefault();
        const boton = document.getElementById("btnGuardarHorario");
        boton.disabled = true;

        try {
            for (const dia of DIAS_SEMANA) {
                const cerrado = document.getElementById(`h-${dia}-cerrado`).checked;
                const apertura = document.getElementById(`h-${dia}-ap`).value;
                const cierre = document.getElementById(`h-${dia}-ci`).value;

                // Si no hay horas y no está marcado cerrado, no hay nada que guardar
                if (!cerrado && (!apertura || !cierre)) continue;

                await apiFetch("/responsable/punto/horarios", {
                    method: "POST",
                    body: JSON.stringify({
                        diaSemana: dia,
                        // CORRECCIÓN: antes se hacía (valor + ":00" || null), pero un
                        // texto vacío + ":00" nunca es falso y se enviaba ":00".
                        horaApertura: cerrado ? null : apertura + ":00",
                        horaCierre: cerrado ? null : cierre + ":00",
                        cerrado: cerrado,
                    }),
                });
            }
            mostrarToast("Horario guardado", "ok");
            cargarHorarios();
        } catch (error) {
            mostrarToast("No se pudo guardar el horario: " + error.message, "error");
        } finally {
            boton.disabled = false;
        }
    });
}

// Dibuja una fila editable por cada día de la semana, precargada con
// lo que el responsable ya configuró
async function cargarHorarios() {
    const contenedor = document.getElementById("listaHorarios");
    try {
        const horarios = await apiFetch("/responsable/punto/horarios");
        const porDia = {};
        horarios.forEach(h => { porDia[h.diaSemana] = h; });

        contenedor.className = "";
        contenedor.innerHTML = DIAS_SEMANA.map(dia => {
            const h = porDia[dia] || {};
            return `
                <div class="horario-fila">
                    <span class="dia">${DIAS_LABEL[dia]}</span>
                    <input type="time" class="form-control form-control-sm" id="h-${dia}-ap" aria-label="Apertura del ${DIAS_LABEL[dia]}"
                           value="${h.horaApertura ? esc(h.horaApertura.slice(0, 5)) : ""}" ${h.cerrado ? "disabled" : ""}>
                    <input type="time" class="form-control form-control-sm" id="h-${dia}-ci" aria-label="Cierre del ${DIAS_LABEL[dia]}"
                           value="${h.horaCierre ? esc(h.horaCierre.slice(0, 5)) : ""}" ${h.cerrado ? "disabled" : ""}>
                    <div class="form-check mb-0">
                        <input class="form-check-input" type="checkbox" id="h-${dia}-cerrado" ${h.cerrado ? "checked" : ""}>
                        <label class="form-check-label" for="h-${dia}-cerrado">Cerrado</label>
                    </div>
                </div>`;
        }).join("");

        // Al marcar "Cerrado" se desactivan las horas de ese día
        DIAS_SEMANA.forEach(dia => {
            document.getElementById(`h-${dia}-cerrado`).addEventListener("change", (e) => {
                document.getElementById(`h-${dia}-ap`).disabled = e.target.checked;
                document.getElementById(`h-${dia}-ci`).disabled = e.target.checked;
            });
        });
    } catch (error) {
        contenedor.className = "";
        contenedor.innerHTML = `<p class="text-danger small">No se pudieron cargar los horarios.</p>`;
    }
}

// --- Formulario para CREAR el punto (cuando aún no existe) ---
function renderizarFormularioCrearPunto(contenedor) {
    contenedor.innerHTML = `
        <div class="dash-card">
            <p class="dash-card-titulo">Aún no has registrado tu punto de acopio</p>
            <p class="text-muted">Completa estos datos para activarlo. Podrás editarlo después.</p>
            <form id="formPunto">
                ${formularioCamposPunto()}
                <button type="submit" class="btn btn-acento mt-3">Crear punto de acopio</button>
            </form>
        </div>
    `;

    document.getElementById("formPunto").addEventListener("submit", async (evento) => {
        evento.preventDefault();
        const datos = leerDatosFormularioPunto();

        try {
            await apiFetch("/responsable/punto", {
                method: "POST",
                body: JSON.stringify(datos),
            });
            cargarMiPunto(); // recarga la sección, ahora mostrando el punto ya creado
        } catch (error) {
            mostrarToast("Error al crear el punto: " + error.message, "error");
        }
    });
}

// --- Formulario para EDITAR el punto existente ---
function renderizarFormularioEditarPunto(contenedor, punto) {
    contenedor.innerHTML = `
        <div class="dash-card">
            <p class="dash-card-titulo">Editar datos del punto</p>
            <form id="formPunto">
                ${formularioCamposPunto(punto)}
                <button type="submit" class="btn btn-acento mt-3">Guardar cambios</button>
                <button type="button" class="btn btn-outline-hero mt-3" id="btnCancelarEdicion">Cancelar</button>
            </form>
        </div>
    `;

    document.getElementById("btnCancelarEdicion").addEventListener("click", () => cargarMiPunto());

    document.getElementById("formPunto").addEventListener("submit", async (evento) => {
        evento.preventDefault();
        const datos = leerDatosFormularioPunto();

        try {
            await apiFetch("/responsable/punto", {
                method: "PUT",
                body: JSON.stringify(datos),
            });
            cargarMiPunto();
        } catch (error) {
            mostrarToast("Error al actualizar el punto: " + error.message, "error");
        }
    });
}

// Genera el HTML de los campos del formulario, reutilizado tanto por
// crear como por editar. Si se le pasa un "punto", precarga los valores
// existentes (modo edición); si no, queda vacío (modo creación)
function formularioCamposPunto(punto = null) {
    return `
        <div class="row g-3">
            <div class="col-md-6">
                <label class="form-label">Nombre del punto</label>
                <input type="text" class="form-control" id="pNombre" value="${esc(punto?.nombre || "")}" required>
            </div>
            <div class="col-md-6">
                <label class="form-label">Teléfono</label>
                <input type="text" class="form-control" id="pTelefono" value="${esc(punto?.telefono || "")}">
            </div>
            <div class="col-12">
                <label class="form-label">Descripción</label>
                <textarea class="form-control" id="pDescripcion" rows="2">${esc(punto?.descripcion)}</textarea>
            </div>
            <div class="col-md-6">
                <label class="form-label">Correo de contacto</label>
                <input type="email" class="form-control" id="pEmail" value="${esc(punto?.email || "")}">
            </div>
            <div class="col-md-6">
                <label class="form-label">Dirección</label>
                <input type="text" class="form-control" id="pDireccion" value="${esc(punto?.direccion || "")}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">Municipio</label>
                <input type="text" class="form-control" id="pMunicipio" value="${esc(punto?.municipio || "Bucaramanga")}" required>
            </div>
            <div class="col-md-4">
                <label class="form-label">Departamento</label>
                <input type="text" class="form-control" id="pDepartamento" value="${esc(punto?.departamento || "Santander")}" required>
            </div>
            <div class="col-md-2">
                <label class="form-label">Latitud</label>
                <input type="number" step="any" class="form-control" id="pLatitud" value="${esc(punto?.latitud || "")}" required>
            </div>
            <div class="col-md-2">
                <label class="form-label">Longitud</label>
                <input type="number" step="any" class="form-control" id="pLongitud" value="${esc(punto?.longitud || "")}" required>
            </div>
        </div>
        <p class="text-muted small mt-2">
            <i class="bi bi-info-circle"></i> Tip: puedes obtener la latitud/longitud exacta haciendo click derecho en
            <a href="https://www.google.com/maps" target="_blank">Google Maps</a> sobre tu ubicación → "¿Qué hay aquí?".
        </p>
    `;
}

function leerDatosFormularioPunto() {
    return {
        nombre: document.getElementById("pNombre").value,
        descripcion: document.getElementById("pDescripcion").value,
        telefono: document.getElementById("pTelefono").value,
        email: document.getElementById("pEmail").value,
        direccion: document.getElementById("pDireccion").value,
        municipio: document.getElementById("pMunicipio").value,
        departamento: document.getElementById("pDepartamento").value,
        latitud: parseFloat(document.getElementById("pLatitud").value),
        longitud: parseFloat(document.getElementById("pLongitud").value),
    };
}

// ============================================
// SECCIÓN: INVENTARIO
// ============================================

async function cargarInventario() {
    const contenedor = document.getElementById("contenidoInventario");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        // Pedimos en paralelo el inventario actual, el historial de
        // movimientos, y el catálogo (para poblar el selector de
        // presentaciones en el formulario) — Promise.all evita que las
        // tres peticiones se hagan una detrás de otra innecesariamente
        const [inventario, movimientos, catalogo, misSolicitudes, categorias] = await Promise.all([
            apiFetch("/responsable/inventario"),
            apiFetch("/responsable/inventario/movimientos"),
            apiFetch("/catalogo/suministros"),
            apiFetch("/responsable/solicitudes-suministro"),
            apiFetch("/catalogo/categorias"),
        ]);

        contenedor.innerHTML = `
            <div class="dash-card">
                <p class="dash-card-titulo">Registrar movimiento</p>
                <form id="formMovimiento" class="row g-3">
                    <div class="col-md-5">
                        <label class="form-label">Suministro / Presentación</label>
                        <select class="form-select" id="movPresentacion" required>
                            <option value="">Selecciona...</option>
                            ${construirOpcionesPresentaciones(catalogo)}
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Tipo</label>
                        <select class="form-select" id="movTipo" required>
                            <option value="ENTRADA">Entrada</option>
                            <option value="SALIDA">Salida</option>
                            <option value="AJUSTE">Ajuste</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Cantidad</label>
                        <input type="number" step="any" min="0" class="form-control" id="movCantidad" required>
                        <div class="form-text">En entradas y salidas la cantidad debe ser mayor que cero. El ajuste sí puede quedar en cero.</div>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Motivo</label>
                        <input type="text" class="form-control" id="movMotivo" placeholder="Ej: Donación recibida">
                    </div>
                    <div class="col-12">
                        <button type="submit" class="btn btn-acento"><i class="bi bi-plus-lg"></i> Registrar movimiento</button>
                    </div>
                </form>
            </div>

            <div class="dash-card">
                <p class="dash-card-titulo">Inventario actual</p>
                ${construirTablaInventario(inventario)}
            </div>

            <div class="dash-card">
                <p class="dash-card-titulo">Historial de movimientos</p>
                ${construirTablaMovimientos(movimientos)}
            </div>
            <div class="dash-card">
                <p class="dash-card-titulo">¿No encuentras el suministro que necesitas?</p>
                <p class="text-muted small">Propón uno nuevo para que el administrador lo agregue al catálogo.</p>
                <form id="formSolicitudSuministro" class="row g-2 align-items-end">
                    <div class="col-md-4">
                        <input type="text" class="form-control" id="solNombre" placeholder="Nombre propuesto" required>
                    </div>
                    <div class="col-md-3">
                        <select class="form-select" id="solCategoria">
                            <option value="">Sin categoría sugerida</option>
                            ${categorias.map(c => `<option value="${c.id}">${esc(c.nombre)}</option>`).join("")}
                        </select>
                    </div>
                    <div class="col-md-3">
                        <input type="text" class="form-control" id="solDescripcion" placeholder="Descripción">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-outline-hero w-100">Proponer</button>
                    </div>
                </form>

                ${misSolicitudes.length > 0 ? `
                    <table class="table dash-tabla mt-3 mb-0">
                        <thead><tr><th>Propuesta</th><th>Estado</th><th>Observación</th></tr></thead>
                        <tbody>
                            ${misSolicitudes.map(s => `
                                <tr>
                                    <td>${esc(s.nombrePropuesto)}</td>
                                    <td><span class="badge-estado badge-${claseSegunEstadoSolicitud(s.estado)}">${humanizar(s.estado)}</span></td>
                                    <td class="text-muted">${esc(s.observacionAdmin) || "-"}</td>
                                </tr>
                            `).join("")}
                        </tbody>
                    </table>
                ` : ""}
            </div>
        `;
                // Dentro de cargarInventario(), junto al listener de formMovimiento:
        document.getElementById("formSolicitudSuministro").addEventListener("submit", async (evento) => {
            evento.preventDefault();

            const categoriaId = document.getElementById("solCategoria").value;
            const datos = {
                nombrePropuesto: document.getElementById("solNombre").value,
                categoriaId: categoriaId ? parseInt(categoriaId) : null,
                descripcion: document.getElementById("solDescripcion").value,
            };

            try {
                await apiFetch("/responsable/solicitudes-suministro", {
                    method: "POST",
                    body: JSON.stringify(datos),
                });
                cargarInventario(); // recarga toda la sección, mostrando la nueva propuesta en la tabla
            } catch (error) {
                mostrarToast("Error al enviar la propuesta: " + error.message, "error");
            }
        });

        document.getElementById("formMovimiento").addEventListener("submit", async (evento) => {
            evento.preventDefault();

            const datos = {
                presentacionId: parseInt(document.getElementById("movPresentacion").value),
                tipo: document.getElementById("movTipo").value,
                cantidad: parseFloat(document.getElementById("movCantidad").value),
                motivo: document.getElementById("movMotivo").value,
            };

            try {
                await apiFetch("/responsable/inventario/movimientos", {
                    method: "POST",
                    body: JSON.stringify(datos),
                });
                cargarInventario(); // recarga toda la sección con los datos frescos
            } catch (error) {
                mostrarToast("Error al registrar el movimiento: " + error.message, "error");
            }
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// Como función independiente, en cualquier parte del archivo:
function claseSegunEstadoSolicitud(estado) {
    if (estado === "APROBADA") return "activa";
    if (estado === "RECHAZADA") return "urgente";
    return "media"; // PENDIENTE
}

// Recorre el catálogo (suministros con sus presentaciones anidadas) y
// arma <option> agrupados con <optgroup>, para que el select sea
// legible aunque haya muchos suministros distintos
function construirOpcionesPresentaciones(catalogo) {
    return catalogo.map(suministro => `
        <optgroup label="${esc(suministro.nombre)}">
            ${suministro.presentaciones.map(p => `
                <option value="${p.id}">${esc(p.nombre)} (${p.cantidad} ${esc(p.unidadAbreviatura)})</option>
            `).join("")}
        </optgroup>
    `).join("");
}

function construirTablaInventario(inventario) {
    if (inventario.length === 0) {
        return `${vacio("bi-box-seam","Todavía no hay inventario","Registra tu primer movimiento arriba para empezar.")}`;
    }

    return `
        <table class="table dash-tabla mb-0">
            <thead>
                <tr>
                    <th>Suministro</th>
                    <th>Presentación</th>
                    <th>Cantidad</th>
                    <th>Equivalente</th>
                </tr>
            </thead>
            <tbody>
                ${inventario.map(item => `
                    <tr>
                        <td>${esc(item.suministroNombre)}</td>
                        <td>${esc(item.presentacionNombre)}</td>
                        <td>${item.cantidad} ${esc(item.unidadPresentacionAbreviatura)}</td>
                        <td class="text-muted">${item.cantidadBase} ${esc(item.unidadBaseAbreviatura)}</td>
                    </tr>
                `).join("")}
            </tbody>
        </table>
    `;
}

function construirTablaMovimientos(movimientos) {
    if (movimientos.length === 0) {
        return `${vacio("bi-arrow-left-right","Sin movimientos","Aquí verás las entradas y salidas que registres.")}`;
    }

    // Solo mostramos los 10 más recientes en el dashboard, para no
    // alargar demasiado la pantalla — el historial completo, si se
    // necesita, se puede consultar directamente en el informe PDF
    const recientes = movimientos.slice(0, 10);

    return `
        <table class="table dash-tabla mb-0">
            <thead>
                <tr>
                    <th>Fecha</th>
                    <th>Presentación</th>
                    <th>Tipo</th>
                    <th>Cantidad</th>
                    <th>Motivo</th>
                </tr>
            </thead>
            <tbody>
                ${recientes.map(m => `
                    <tr>
                        <td class="text-muted">${formatearFecha(m.fechaMovimiento)}</td>
                        <td>${esc(m.presentacionNombre)}</td>
                        <td><span class="badge-estado badge-${claseSegunTipo(m.tipo)}">${humanizar(m.tipo)}</span></td>
                        <td>${m.cantidad}</td>
                        <td class="text-muted">${esc(m.motivo) || "-"}</td>
                    </tr>
                `).join("")}
            </tbody>
        </table>
    `;
}

// Reutilizamos las clases de badge ya definidas en dashboard.css,
// mapeando cada tipo de movimiento al color más intuitivo:
// verde para entrada (positivo), rojo para salida (negativo), gris para ajuste (neutro)
function claseSegunTipo(tipo) {
    if (tipo === "ENTRADA") return "activa";
    if (tipo === "SALIDA") return "urgente";
    return "media";
}

// Formatea una fecha ISO (la que manda el backend) a un formato
// legible en español, sin depender de ninguna librería externa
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
// Al cargar la página por primera vez, mostramos "Mi Punto"
// (las funciones de las demás secciones se agregan en los siguientes pasos)

// ============================================
// SECCIÓN: NECESIDADES
// ============================================

async function cargarNecesidades() {
    const contenedor = document.getElementById("contenidoNecesidades");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const [necesidades, catalogo] = await Promise.all([
            apiFetch("/responsable/necesidades"),
            apiFetch("/catalogo/suministros"),
        ]);

        contenedor.innerHTML = `
            <div class="dash-card">
                <p class="dash-card-titulo">Registrar necesidad</p>
                <form id="formNecesidad" class="row g-3">
                    <div class="col-md-5">
                        <label class="form-label">Suministro / Presentación</label>
                        <select class="form-select" id="necPresentacion" required>
                            <option value="">Selecciona...</option>
                            ${construirOpcionesPresentaciones(catalogo)}
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Cantidad necesaria</label>
                        <input type="number" step="any" min="0.01" class="form-control" id="necCantidad" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Prioridad</label>
                        <select class="form-select" id="necPrioridad">
                            <option value="BAJA">Baja</option>
                            <option value="MEDIA" selected>Media</option>
                            <option value="ALTA">Alta</option>
                            <option value="URGENTE">Urgente</option>
                        </select>
                    </div>
                    <div class="col-md-12">
                        <label class="form-label">Descripción</label>
                        <input type="text" class="form-control" id="necDescripcion" placeholder="Opcional: para cuántas familias, para qué uso...">
                    </div>
                    <div class="col-12">
                        <button type="submit" class="btn btn-acento"><i class="bi bi-plus-lg"></i> Guardar necesidad</button>
                    </div>
                </form>
            </div>

            <div class="dash-card">
                <p class="dash-card-titulo">Mis necesidades</p>
                ${construirTablaNecesidades(necesidades)}
            </div>
        `;

        document.getElementById("formNecesidad").addEventListener("submit", async (evento) => {
            evento.preventDefault();

            const datos = {
                presentacionId: parseInt(document.getElementById("necPresentacion").value),
                cantidadNecesaria: parseFloat(document.getElementById("necCantidad").value),
                prioridad: document.getElementById("necPrioridad").value,
                descripcion: document.getElementById("necDescripcion").value,
            };

            try {
                await apiFetch("/responsable/necesidades", {
                    method: "POST",
                    body: JSON.stringify(datos),
                });
                cargarNecesidades();
            } catch (error) {
                // Este es justo el caso de la regla de negocio: "ya existe
                // una necesidad activa para esta presentación" — el mensaje
                // que llega aquí es exactamente el que armamos en el backend
                mostrarToast("Error al registrar la necesidad: " + error.message, "error");
            }
        });

        // Enganchamos los botones de "Cubrir" y "Cancelar" de cada fila.
        // Usamos delegación de eventos sobre el contenedor en vez de un
        // listener por botón, porque las filas se regeneran cada vez que
        // se recarga la sección
        contenedor.querySelectorAll("[data-accion]").forEach(boton => {
            boton.addEventListener("click", async () => {
                const id = boton.dataset.id;
                const accion = boton.dataset.accion; // "cubrir" o "cancelar"

                if (accion === "cancelar" && !(await confirmarAccion("Esta necesidad dejará de mostrarse a los ciudadanos.", { titulo: "Cancelar necesidad", textoOk: "Sí, cancelar", peligro: true }))) {
                    return; // el usuario se arrepintió, no hacemos nada
                }

                try {
                    await apiFetch(`/responsable/necesidades/${id}/${accion}`, { method: "PUT" });
                    cargarNecesidades();
                } catch (error) {
                    mostrarToast("Error: " + error.message, "error");
                }
            });
        });

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

function construirTablaNecesidades(necesidades) {
    if (necesidades.length === 0) {
        return `${vacio("bi-clipboard2-heart","Aún no has publicado necesidades","Las que registres aparecerán en el mapa público.")}`;
    }

    return `
        <table class="table dash-tabla mb-0">
            <thead>
                <tr>
                    <th>Suministro</th>
                    <th>Cantidad</th>
                    <th>Prioridad</th>
                    <th>Estado</th>
                    <th>Descripción</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
                ${necesidades.map(n => `
                    <tr>
                        <td>${esc(n.suministroNombre)} - ${esc(n.presentacionNombre)}</td>
                        <td>${n.cantidadNecesaria} ${esc(n.unidadAbreviatura)}</td>
                        <td><span class="badge-estado badge-${n.prioridad.toLowerCase()}">${humanizar(n.prioridad)}</span></td>
                        <td><span class="badge-estado badge-${n.estado.toLowerCase()}">${humanizar(n.estado)}</span></td>
                        <td class="text-muted">${esc(n.descripcion) || "-"}</td>
                        <td class="dash-acciones">
                            ${n.estado === "ACTIVA" ? `
                                <button class="btn btn-sm btn-outline-hero" data-accion="cubrir" data-id="${n.id}" title="Marcar como cubierta">
                                    <i class="bi bi-check2"></i> Cubierta
                                </button>
                                <button class="btn btn-sm btn-outline-danger" data-accion="cancelar" data-id="${n.id}" title="Cancelar necesidad">
                                    <i class="bi bi-x-lg"></i> Cancelar
                                </button>
                            ` : ""}
                        </td>
                    </tr>
                `).join("")}
            </tbody>
        </table>
    `;
}

// ============================================
// SECCIÓN: NOTIFICACIONES
// ============================================

async function cargarNotificaciones() {
    const contenedor = document.getElementById("contenidoNotificaciones");
    contenedor.innerHTML = `<p class="estado-cargando">Cargando...</p>`;

    try {
        const notificaciones = await apiFetch("/notificaciones");

        if (notificaciones.length === 0) {
            contenedor.innerHTML = `<div class="dash-card">${vacio("bi-bell","Sin notificaciones","Te avisaremos aquí cuando haya novedades sobre tu cuenta o tus propuestas.")}</div>`;
        } else {
            contenedor.innerHTML = `
                <div class="dash-card">
                    ${notificaciones.map(n => `
                        <div class="notif-item ${n.leida ? '' : 'notif-no-leida'}" data-id="${n.id}">
                            <div class="d-flex justify-content-between align-items-start">
                                <strong>${esc(n.titulo)}</strong>
                                <span class="text-muted small">${formatearFecha(n.fechaCreacion)}</span>
                            </div>
                            <p class="mb-0 text-muted">${esc(n.mensaje)}</p>
                            ${!n.leida ? `<button class="btn btn-sm btn-outline-hero mt-2" data-marcar-leida="${n.id}">Marcar como leída</button>` : ""}
                        </div>
                    `).join("")}
                </div>
            `;

            // Delegación de eventos para los botones "Marcar como leída"
            contenedor.querySelectorAll("[data-marcar-leida]").forEach(boton => {
                boton.addEventListener("click", async () => {
                    const id = boton.dataset.marcarLeida;
                    try {
                        await apiFetch(`/notificaciones/${id}/leer`, { method: "PUT" });
                        cargarNotificaciones();       // refresca la lista
                        actualizarBadgeNotificaciones(); // y el contador del sidebar
                    } catch (error) {
                        mostrarToast("Error: " + error.message, "error");
                    }
                });
            });
        }

    } catch (error) {
        contenedor.innerHTML = `<div class="alert alert-danger">${esc(error.message)}</div>`;
    }
}

// Actualiza el número rojo en el ítem "Notificaciones" del sidebar.
// La llamamos tanto al cargar el dashboard por primera vez, como cada
// vez que se marca una notificación como leída, para que el contador
// siempre refleje la realidad sin tener que recargar toda la página
async function actualizarBadgeNotificaciones() {
    try {
        const notificaciones = await apiFetch("/notificaciones");
        const noLeidas = notificaciones.filter(n => !n.leida).length;

        const badge = document.getElementById("badgeNotificaciones");
        if (noLeidas > 0) {
            badge.textContent = noLeidas;
            badge.classList.remove("d-none");
        } else {
            badge.classList.add("d-none");
        }
    } catch (error) {
        // Si falla, simplemente no mostramos el badge — no es crítico
        // para el resto del dashboard
        console.error("No se pudo actualizar el contador de notificaciones:", error);
    }
}

// La llamamos una vez al cargar la página, para que el contador ya
// aparezca sin que el usuario tenga que entrar manualmente a la sección
actualizarBadgeNotificaciones();

// ============================================
// SECCIÓN: INFORMES
// ============================================

function cargarInformes() {
    const contenedor = document.getElementById("contenidoInformes");
    contenedor.innerHTML = `
        <div class="dash-card">
            <p class="dash-card-titulo">Informe de Inventario</p>
            <p class="text-muted">Descarga un PDF con el estado actual de tu inventario.</p>
            <button class="btn btn-acento" id="btnPdfInventario">
                <i class="bi bi-file-earmark-pdf"></i> Descargar PDF
            </button>
        </div>
        <div class="dash-card">
            <p class="dash-card-titulo">Informe de Necesidades Activas</p>
            <p class="text-muted">Descarga un PDF con tus necesidades activas y su prioridad.</p>
            <button class="btn btn-acento" id="btnPdfNecesidades">
                <i class="bi bi-file-earmark-pdf"></i> Descargar PDF
            </button>
        </div>
    `;

    document.getElementById("btnPdfInventario").addEventListener("click", () =>
        descargarPdf("/responsable/informes/inventario", "informe_inventario.pdf"));

    document.getElementById("btnPdfNecesidades").addEventListener("click", () =>
        descargarPdf("/responsable/informes/necesidades", "informe_necesidades.pdf"));
}

// Descarga un archivo PDF a partir de un endpoint del backend.
// A diferencia del resto de llamadas (que esperan JSON), aquí la
// respuesta es el archivo binario en sí, así que la manejamos distinto:
// la convertimos en un Blob y simulamos un click en un link de descarga
async function descargarPdf(endpoint, nombreArchivo) {
    try {
        // apiFetch detecta que la respuesta NO es JSON (es un PDF) y
        // nos devuelve el objeto Response crudo, tal como lo dejamos
        // preparado desde que creamos api.js
        const respuesta = await apiFetch(endpoint);
        const blob = await respuesta.blob();

        // Creamos una URL temporal en memoria que apunta a ese blob,
        // y un link invisible que "clickeamos" por código para disparar
        // la descarga — es el patrón estándar en JS puro para esto
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement("a");
        link.href = url;
        link.download = nombreArchivo;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url); // liberamos la memoria usada
    } catch (error) {
        mostrarToast("Error al generar el PDF: " + error.message, "error");
    }
}



if (typeof cargarMiPunto === "function") cargarMiPunto();

