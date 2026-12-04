// auth.js
// Maneja la lógica de los formularios de login y registro.
// Este mismo archivo se usa en las dos páginas (login.html y registro.html);
// cada bloque revisa si su formulario existe en la página actual antes
// de intentar engancharle el evento, así no da error en la página que
// no lo tiene

// ============================================
// LOGIN
// ============================================
const formLogin = document.getElementById("formLogin");

if (formLogin) {
    formLogin.addEventListener("submit", async (evento) => {
        evento.preventDefault(); // evita que el navegador recargue la página al enviar el form

        const email = document.getElementById("email").value;
        const password = document.getElementById("password").value;
        const mensajeError = document.getElementById("mensajeError");
        const btnLogin = document.getElementById("btnLogin");

        // Ocultamos cualquier error previo antes de intentar de nuevo
        mensajeError.classList.add("d-none");

        // Deshabilitamos el botón mientras se procesa, para evitar que el
        // usuario haga doble click y se disparen dos peticiones de login
        btnLogin.disabled = true;
        btnLogin.textContent = "Ingresando...";

        try {
            const respuesta = await apiFetch("/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password }),
            });

            // Guardamos el token y los datos del usuario en localStorage,
            // para que persistan aunque el usuario recargue la página o
            // cierre y vuelva a abrir el navegador
            localStorage.setItem("token", respuesta.token);
            localStorage.setItem("rol", respuesta.rol);
            localStorage.setItem("nombre", respuesta.nombre);

            // Redirigimos según el rol: cada uno tiene su propio dashboard
            if (respuesta.rol === "ADMINISTRADOR") {
                window.location.href = "dashboard-admin.html";
            } else {
                window.location.href = "dashboard-responsable.html";
            }

        } catch (error) {
            mensajeError.textContent = error.message;
            mensajeError.classList.remove("d-none");
            btnLogin.disabled = false;
            btnLogin.textContent = "Ingresar";
        }
    });
}

// ============================================
// REGISTRO
// ============================================
const formRegistro = document.getElementById("formRegistro");

if (formRegistro) {
    formRegistro.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const mensajeError = document.getElementById("mensajeError");
        const mensajeExito = document.getElementById("mensajeExito");
        const btnRegistro = document.getElementById("btnRegistro");

        mensajeError.classList.add("d-none");
        mensajeExito.classList.add("d-none");

        const password = document.getElementById("password").value;
        const passwordConfirmar = document.getElementById("passwordConfirmar").value;

        // Validación simple en el frontend, antes de siquiera llamar al backend:
        // ahorra una petición innecesaria si las contraseñas no coinciden
        if (password !== passwordConfirmar) {
            mensajeError.textContent = "Las contraseñas no coinciden";
            mensajeError.classList.remove("d-none");
            return;
        }

        // Armamos el objeto exactamente con la forma que espera RegistroRequest
        // en el backend. Los campos de organización van como null si el
        // usuario los dejó vacíos (en vez de un string vacío ""), para que
        // el backend los trate correctamente como "no aplica"
        const datos = {
            nombre: document.getElementById("nombre").value,
            apellido: document.getElementById("apellido").value,
            email: document.getElementById("email").value,
            password: password,
            telefono: document.getElementById("telefono").value,
            organizacionTipo: document.getElementById("orgTipo").value || null,
            organizacionNombre: document.getElementById("orgNombre").value || null,
            organizacionIdentificacion: document.getElementById("orgIdentificacion").value || null,
        };

        btnRegistro.disabled = true;
        btnRegistro.textContent = "Enviando...";

        try {
            await apiFetch("/registro", {
                method: "POST",
                body: JSON.stringify(datos),
            });

            mensajeExito.textContent =
                "¡Solicitud enviada! Un administrador revisará tu registro y te notificaremos por correo.";
            mensajeExito.classList.remove("d-none");

            formRegistro.reset(); // limpia el formulario tras el envío exitoso
            btnRegistro.textContent = "Solicitud enviada";
            // Dejamos el botón deshabilitado para evitar que reenvíen la
            // misma solicitud sin querer

        } catch (error) {
            mensajeError.textContent = error.message;
            mensajeError.classList.remove("d-none");
            btnRegistro.disabled = false;
            btnRegistro.textContent = "Enviar solicitud de registro";
        }
    });
}