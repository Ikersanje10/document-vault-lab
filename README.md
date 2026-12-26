# document-vault-lab

## Autenticación de desarrollo

La migración inicial de PostgreSQL crea el usuario de prueba `admin`, con
contraseña `1234` y rol `ADMIN`. La contraseña se guarda codificada con BCrypt.
Estas credenciales son únicamente para un entorno local de aprendizaje.

El endpoint `POST /login` autentica al usuario, devuelve un JWT de acceso y
envía un refresh token en una cookie `HttpOnly` limitada a `/auth`.
`GET /documents` devuelve solo los documentos del
usuario autenticado y `GET /documents/{id}` comprueba su propiedad. Los
documentos siguen estando en memoria: hay ejemplos para `Ana`, `Bruno` y
`admin`. El rol no modifica la comprobación de propiedad.

Para facilitar las pruebas, el JWT de acceso caduca tras un minuto y la
tolerancia temporal del validador es cero. El frontend lo conserva en memoria;
si una consulta recibe `401`, intenta renovar una vez y repite la petición.
Al recargar la página intenta recuperar la sesión mediante el refresh token.
Un `403` por falta de permisos no provoca una renovación.

`POST /auth/refresh` requiere la cookie de refresh y un token CSRF válido
asociado a la sesión. Si el refresh token no ha caducado ni se ha revocado,
se revoca y se sustituyen ambos tokens. Un token inválido o reutilizado
recibe `401`; sin protección CSRF, la petición recibe `403`. El endpoint
funciona también antes de que caduque el token de acceso.

`POST /auth/logout` recibe la cookie y el token CSRF, revoca el refresh token
e invalida la sesión. El token de acceso puede seguir siendo válido hasta
caducar; la cookie de refresh permanece en el navegador, pero ya no sirve.
La cookie utiliza `Secure=false` para el laboratorio HTTP local; no uses esta
configuración en producción.

## Protección frente a la fijación de sesión

Una sesión puede existir antes del inicio de sesión, por ejemplo, para guardar
información de un usuario anónimo. Si un atacante consigue que la víctima use
un identificador de sesión que ya conoce y ese identificador se mantiene tras
el login, podría utilizarlo para acceder a la sesión autenticada.

En la variante anterior basada en sesión, el login manual invocaba
`ChangeSessionIdAuthenticationStrategy` para cambiar el identificador de una
sesión existente. El login JWT actual no invoca esa estrategia ni guarda la
autenticación en la sesión; la sesión se utiliza para el token CSRF.