# document-vault-lab

## Autenticación de desarrollo

La migración inicial de PostgreSQL crea el usuario de prueba `admin`, con
contraseña `1234` y rol `ADMIN`. La contraseña se guarda codificada con BCrypt.
Estas credenciales son únicamente para un entorno local de aprendizaje.

El endpoint `POST /login` autentica al usuario y guarda su contexto de
seguridad en la sesión HTTP. `GET /documents` devuelve solo los documentos del
usuario autenticado y `GET /documents/{id}` comprueba su propiedad. Los
documentos siguen estando en memoria: hay ejemplos para `Ana`, `Bruno` y
`admin`. El rol no modifica la comprobación de propiedad.

CSRF está desactivado temporalmente para las pruebas locales; esta
configuración no es adecuada para producción.

## Protección frente a la fijación de sesión

Una sesión puede existir antes del inicio de sesión, por ejemplo, para guardar
información de un usuario anónimo. Si un atacante consigue que la víctima use
un identificador de sesión que ya conoce y ese identificador se mantiene tras
el login, podría utilizarlo para acceder a la sesión autenticada.

Como el login está implementado en un controlador propio, después de autenticar
las credenciales se invoca `ChangeSessionIdAuthenticationStrategy` antes de
guardar el contexto de seguridad. Si ya existe una sesión, Spring cambia su
identificador y conserva sus atributos; el identificador anterior deja de ser
válido. Si no existe, no hay un identificador previo que cambiar.

Esta medida es preventiva: el riesgo requiere que un atacante pueda fijar o
conocer el identificador anterior. Conviene añadir una prueba que cree una
sesión anónima, inicie sesión y compruebe que el identificador ha cambiado.