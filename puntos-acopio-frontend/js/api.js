// api.js
// Depende de que config.js se cargue ANTES que este archivo en el HTML
// (definiremos el orden correcto de <script> en cada página)

// Función reutilizable para hacer peticiones a la API.
// Centraliza: la URL base, el envío automático del token si existe,
// y el manejo básico de errores — así cada página solo llama a
// apiFetch(...) sin repetir esta lógica una y otra vez

async function apiFetch(endpoint, opciones = {}) {

    // Recuperamos el token guardado en el navegador (si el usuario
    // ya inició sesión). localStorage persiste entre recargas de página,
    // a diferencia de una variable JS normal que se perdería al refrescar
    const token = localStorage.getItem("token");

    // Armamos los headers, combinando los que ya venían en "opciones"
    // (si los hay) con el Content-Type y el Authorization
    const headers = {
        "Content-Type": "application/json",
        ...opciones.headers,
    };

    // Solo agregamos el header Authorization si hay un token guardado
    // (las rutas públicas, como /api/puntos, no lo necesitan)
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const respuesta = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...opciones,
        headers,
    });

    // Si el backend responde con error (4xx o 5xx), intentamos leer
    // el mensaje que armó nuestro GlobalExceptionHandler, para poder
    // mostrarle al usuario algo claro en vez de un error genérico
    if (!respuesta.ok) {
        let mensajeError = "Ocurrió un error inesperado";
        try {
            const datosError = await respuesta.json();
            mensajeError = datosError.mensaje || mensajeError;
        } catch (e) {
            // Si la respuesta de error ni siquiera trae JSON válido,
            // nos quedamos con el mensaje genérico de arriba
        }
        throw new Error(mensajeError);
    }

    // Algunos endpoints (como el de descarga de PDF) no devuelven JSON,
    // así que dejamos que quien llama a apiFetch decida cómo leer la
    // respuesta cuando lo necesite (ver nota abajo)
    const contentType = respuesta.headers.get("content-type");
    if (contentType && contentType.includes("application/json")) {
        return respuesta.json();
    }

    return respuesta; // para casos especiales (PDFs, texto plano, etc.)
}