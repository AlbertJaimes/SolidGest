// dialogs.js
// Ruta: puntos-acopio-frontend/js/dialogs.js
// Reemplaza alert()/confirm()/prompt() del navegador por componentes
// propios con el estilo de SolidGest. Se carga DESPUÉS de bootstrap.bundle
// y ANTES de los js de cada página (usa el Modal de Bootstrap).

// ---------- TOAST: aviso breve en la esquina ----------
// tipo: "ok" | "error" | "info"
function mostrarToast(mensaje, tipo = "info") {
    let zona = document.getElementById("zonaToasts");
    if (!zona) {
        zona = document.createElement("div");
        zona.id = "zonaToasts";
        zona.className = "zona-toasts";
        zona.setAttribute("role", "status");
        zona.setAttribute("aria-live", "polite");
        document.body.appendChild(zona);
    }
    const toast = document.createElement("div");
    toast.className = `toast-sg toast-sg-${tipo}`;
    const icono = tipo === "ok" ? "bi-check-circle-fill" : tipo === "error" ? "bi-exclamation-octagon-fill" : "bi-info-circle-fill";
    toast.innerHTML = `<i class="bi ${icono}"></i><span></span>`;
    toast.querySelector("span").textContent = mensaje; // textContent: nunca interpreta HTML
    zona.appendChild(toast);
    // Los errores duran más para que dé tiempo de leerlos
    setTimeout(() => toast.remove(), tipo === "error" ? 6000 : 3500);
}

// ---------- Modal genérico reutilizado por confirm y prompt ----------
function crearModalDialogo({ titulo, mensaje, cuerpoHtml, textoOk, peligro }) {
    return new Promise(resolve => {
        const el = document.createElement("div");
        el.className = "modal fade";
        el.tabIndex = -1;
        el.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title"></h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
                    </div>
                    <div class="modal-body">${cuerpoHtml}</div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-outline-hero btn-sm" data-bs-dismiss="modal">Cancelar</button>
                        <button type="button" class="btn btn-sm ${peligro ? "btn-outline-danger" : "btn-acento"}" data-ok>${textoOk}</button>
                    </div>
                </div>
            </div>`;
        el.querySelector(".modal-title").textContent = titulo;
        // El mensaje va en el primer elemento con data-mensaje, como texto plano
        const destino = el.querySelector("[data-mensaje]");
        if (destino) destino.textContent = mensaje;
        document.body.appendChild(el);
        const modal = new bootstrap.Modal(el);
        let aceptado = false;
        el.querySelector("[data-ok]").addEventListener("click", () => {
            // Si hay campo de texto, no dejamos aceptar vacío
            const campo = el.querySelector("textarea");
            if (campo && !campo.value.trim()) { campo.classList.add("is-invalid"); campo.focus(); return; }
            aceptado = true;
            modal.hide();
        });
        el.addEventListener("shown.bs.modal", () => (el.querySelector("textarea") || el.querySelector("[data-ok]")).focus());
        el.addEventListener("hidden.bs.modal", () => {
            const campo = el.querySelector("textarea");
            const valor = aceptado ? (campo ? campo.value.trim() : true) : (campo ? null : false);
            el.remove();
            resolve(valor);
        });
        modal.show();
    });
}

// Devuelve true/false. Uso: if (!(await confirmarAccion("¿Seguro?"))) return;
function confirmarAccion(mensaje, { titulo = "Confirmar", textoOk = "Confirmar", peligro = false } = {}) {
    return crearModalDialogo({ titulo, mensaje, cuerpoHtml: `<p class="mb-0" data-mensaje></p>`, textoOk, peligro });
}

// Devuelve el texto escrito, o null si cancelan. Uso: const motivo = await pedirTexto("Motivo del rechazo");
function pedirTexto(mensaje, { titulo = "Motivo", textoOk = "Enviar" } = {}) {
    return crearModalDialogo({
        titulo, mensaje, textoOk, peligro: true,
        cuerpoHtml: `<label class="form-label" data-mensaje></label>
                     <textarea class="form-control" rows="3" maxlength="400"></textarea>
                     <div class="invalid-feedback">Este campo es obligatorio.</div>`,
    });
}
