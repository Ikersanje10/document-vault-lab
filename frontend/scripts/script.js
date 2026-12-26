const loginContainer = document.getElementById("login-container");
const documentsContainer = document.getElementById("documents-container");
const loginForm = document.getElementById("login-form");
const logoutButton = document.getElementById("logout");
const message = document.getElementById("message");
const documentsList = document.getElementById("documents");
const emptyDocuments = document.getElementById("empty-documents");
const api = "http://localhost:8080";
let csrfToken = null;
let csrfRequest = null;

async function loadCsrfToken() {
    const response = await fetch(`${api}/csrf`, {
        cache: "no-store",
        credentials: "include"
    });
    if (!response.ok) throw new Error("No se pudo obtener el token CSRF.");
    const token = await response.json();
    if (typeof token.token !== "string" || !token.token
            || typeof token.headerName !== "string" || !token.headerName) {
        throw new Error("La respuesta del token CSRF no es válida.");
    }
    csrfToken = token;
}

async function csrfHeaders() {
    if (!csrfToken) {
        if (!csrfRequest) csrfRequest = loadCsrfToken();
        try {
            await csrfRequest;
        } finally {
            csrfRequest = null;
        }
    }
    return { [csrfToken.headerName]: csrfToken.token };
}

function showLogin() {
    loginContainer.hidden = false;
    documentsContainer.hidden = true;
    documentsList.replaceChildren();
}

async function loadDocuments() {
    const response = await fetch(`${api}/documents`, {
        cache: "no-store",
        credentials: "include"
    });
    if (response.status === 401 || response.status === 403) {
        showLogin();
        return false;
    }
    if (!response.ok) throw new Error("No se pudieron cargar los documentos.");

    const documents = await response.json();
    documentsList.replaceChildren();
    for (const doc of documents) {
        const item = document.createElement('li');
        item.textContent = doc.text;
        documentsList.append(item);
    }
    emptyDocuments.hidden = documents.length !== 0;
    loginContainer.hidden = true;
    documentsContainer.hidden = false;
    return true;
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    message.textContent = "";
    const button = loginForm.querySelector("button");
    button.disabled = true;
    try {
        const response = await fetch(`${api}/login`, {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json", ...await csrfHeaders() },
            body: JSON.stringify({
                Username: loginForm.elements.username.value,
                password: loginForm.elements.password.value
            })
        });
        if (response.status === 401) throw new Error("Usuario o contraseña incorrectos.");
        if (!response.ok) throw new Error("No se pudo iniciar sesión.");
        loginForm.reset();
        csrfToken = null;
        await csrfHeaders();
        if (!await loadDocuments()) message.textContent = "La sesión ha caducado. Inicia sesión de nuevo.";
    } catch (error) {
        message.textContent = error.message || "No se pudo conectar con el servidor.";
    } finally {
        button.disabled = false;
    }
});

logoutButton.addEventListener("click", async () => {
    message.textContent = "";
    logoutButton.disabled = true;
    try {
        const response = await fetch(`${api}/logout`, {
            method: "POST",
            credentials: "include",
            headers: await csrfHeaders()
        });
        if (!response.ok && !(response.redirected && new URL(response.url).pathname === "/login")) {
            throw new Error("No se pudo cerrar la sesión.");
        }
        csrfToken = null;
        showLogin();
        await csrfHeaders();
    } catch (error) {
        message.textContent = error.message || "No se pudo conectar con el servidor.";
    } finally {
        logoutButton.disabled = false;
    }
});

async function initialize() {
    await csrfHeaders();
    await loadDocuments();
}

initialize().catch((error) => {
    showLogin();
    message.textContent = error.message || "No se pudo conectar con el servidor.";
});
