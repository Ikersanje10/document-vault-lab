# Guía: de Java Backend a sistemas grandes

*Ruta práctica para pasar de conocer Spring Boot a construir, medir y operar un backend.*

## Ruta principal: proyectos independientes para aprender y mostrar

Primero crea proyectos pequeños pero exigentes, cada uno centrado en un problema real. Después integra lo aprendido en una aplicación mayor. **Cada proyecto es un repositorio independiente**; no hace falta crearlos todos al principio. Empieza por el primero y usa el apartado de fases de más abajo como catálogo de técnicas y ejercicios, no como una lista obligatoria de herramientas.

**Cómo trabajar cada repositorio:**

1. Define las reglas de negocio y dos o tres casos que deban cumplirse antes de programar.
2. Construye una primera versión sencilla, provoca un problema en un entorno de pruebas y observa qué ocurre.
3. Investiga y aplica una solución; después, demuestra el comportamiento con tests o mediciones.
4. Documenta qué elegiste, qué alternativas descartaste y qué limitaciones quedan. Implementa tú cada paso; usa la guía como orientación, no como una solución que copiar.

**Qué incluir en cada README:** problema y funcionalidades, tecnologías y versiones, diagrama sencillo, requisitos, arranque y tests, decisiones y limitaciones. Para pruebas de carga añade escenario, entorno, datos, resultados y fecha. No subas contraseñas ni datos reales. Etiqueta los avances con releases o commits claros para poder comparar las variantes.

### Orden recomendado de repositorios

#### 1. Reservas de entradas: transacciones y concurrencia

**Pregunta:** ¿cómo evitas vender la misma última entrada a dos personas?

- **Base:** evento con un número limitado de plazas, creación y consulta de reservas, PostgreSQL, Flyway y API REST.
- **Reto 1 — transacciones:** una reserva y su descuento de plazas deben confirmarse juntos. Provoca un fallo entre ambos pasos y demuestra que no queda una reserva a medias.
- **Reto 2 — concurrencia:** coordina dos peticiones por la última plaza, reproduce una condición de carrera y prueba una solución con actualización condicional o bloqueo optimista. Compara después con bloqueo pesimista.
- **Reto 3 — operaciones repetidas:** estudia qué ocurre si un cliente reintenta la misma petición. Diseña una clave de idempotencia y una prueba concurrente que evite crear dos reservas.
- **Tecnologías:** Spring Web, Spring Data JPA, PostgreSQL, Flyway, JUnit y Testcontainers. Incluye Docker Compose para el entorno.
- **Para enseñar:** tests que verifican el stock y el estado de la base tras el fallo y tras las peticiones simultáneas; explica el comportamiento de cada alternativa.

Empieza aquí: ya sabes hacer el CRUD; la parte nueva son las garantías cuando las cosas fallan o suceden a la vez. No necesitas pagos, colas ni microservicios.

#### 2. Bóveda de documentos: autenticación y autorización

**Pregunta:** ¿cómo consigues que cada persona acceda solo a sus documentos?

- **Base:** usuarios y documentos con propietario; los documentos pueden ser metadatos o texto, sin necesidad de subir archivos reales.
- **Reto 1:** protege las rutas y comprueba que un usuario no puede leer ni modificar los documentos de otro, aunque conozca su ID. Distingue autenticación, permisos y comprobaciones de propiedad.
- **Reto 2:** compara usuarios en memoria y en PostgreSQL, con contraseñas protegidas mediante `PasswordEncoder`. Prueba usuarios anónimos, usuarios sin permiso y propietarios.
- **Reto 3 — sesión y cookies:** monta un frontend mínimo con una página de login, una lista de documentos y un botón para cerrar sesión. Empieza con Spring Security y una sesión de servidor: el navegador conserva un identificador de sesión en una cookie, no las credenciales. Comprueba `HttpOnly`, `Secure`, `SameSite`, la protección CSRF, la caducidad y la invalidación al cerrar sesión.
- **HTTPS pendiente del reto 3:** puedes empezar en HTTP local con datos ficticios, dejando la comprobación de `Secure` pendiente hasta el ejercicio de proxy y HTTPS de la fase 2 y del proyecto 6. No consideres esa comprobación realizada por funcionar en `localhost`: algunos navegadores aplican excepciones locales. Antes de exponer la aplicación a usuarios reales, utiliza HTTPS y cookies `Secure`.
- **Reto 4 — tokens y renovación:** compara la sesión con una variante de API protegida por Spring Security Resource Server. Usa un emisor de pruebas o un proveedor de identidad para emitir un JWT de acceso y valida firma, expiración, emisor, audiencia y permisos. Distingue el token de acceso del de renovación; prueba un acceso caducado, una renovación válida y el caso en que hay que volver a iniciar sesión. Estudia cómo la rotación y la revocación afectan al cierre de sesión, sin construir tu propio emisor.
- **Reto 5 — inicio de sesión social:** añade «Continuar con Google» al mismo frontend mediante Spring Security OAuth2 Login. Distingue OAuth 2.0 (acceso delegado) de OpenID Connect (identidad) y un ID token de un access token. El inicio de sesión externo puede terminar en una sesión local: el proveedor autentica al usuario, pero la aplicación sigue decidiendo quién puede acceder a cada documento. Apple o Facebook son extensiones opcionales para comparar qué identidad y permisos ofrece cada integración; no hace falta implementar los tres.
- **Comparación de almacenamiento en el navegador:** distingue cookie, sesión de servidor y JWT: son piezas distintas que se pueden combinar. Compara memoria, `localStorage` y una cookie `HttpOnly` según persistencia, exposición a JavaScript y envío automático. Usa datos ficticios y pruebas defensivas para comprobar qué valores quedan accesibles a JavaScript, si se rechazan peticiones sin protección CSRF y qué ocurre después de caducar o cerrar sesión. `HttpOnly` limita la lectura desde JavaScript, pero no evita por sí solo ni XSS ni CSRF. Como variante, estudia mantener los tokens del proveedor en el backend y exponer al navegador solo la cookie de sesión.
- **Para enseñar:** matriz de rutas y permisos, tabla breve de las alternativas y sus riesgos, y pruebas con `@WithMockUser` o `user(...)` para autorización, separadas de las pruebas de sesión, tokens y login externo. Mantén la misma regla de propiedad en todas las variantes para comparar los mecanismos, no aplicaciones distintas.

#### 3. Laboratorio de testing: pedidos y proveedor externo

**Pregunta:** ¿qué pruebas te dan confianza cuando dependen de capas y servicios diferentes?

- **Base:** un flujo de pedido pequeño que consulta un proveedor externo simulado. No tiene que reutilizar internamente el proyecto de reservas: cada repo debe poder arrancarse y probarse por sí solo.
- **Reto 1:** tests unitarios de reglas de negocio con JUnit, AssertJ y Mockito; cortes web con `@WebMvcTest` y persistencia con PostgreSQL y Testcontainers.
- **Reto 2:** usa WireMock para probar respuestas lentas, errores y datos inesperados del proveedor. Verifica qué ocurre con un timeout y que no se confirme incorrectamente un pedido.
- **Reto 3:** compara el valor de un test con una dependencia simulada frente a uno con PostgreSQL real. Prueba PIT o ArchUnit como ampliación, explicando qué problema detectan.
- **Para enseñar:** tabla de escenarios, qué prueba cada tipo de test y por qué; instrucciones para ejecutarlos sin depender de un servicio externo real.

#### 4. Laboratorio de rendimiento: medir antes de optimizar

**Pregunta:** ¿cuál es el cuello de botella de una API de catálogo y cómo demuestras una mejora?

- **Base:** API de lectura con PostgreSQL y un conjunto de datos generado y reproducible. Añade Actuator y métricas; k6 genera tráfico contra tu entorno de pruebas.
- **Reto 1:** define tasa de llegada, duración, mezcla de peticiones y tamaño de datos; mide latencia p50/p95/p99, errores y recursos. No lances carga contra sistemas ajenos sin autorización.
- **Reto 2:** identifica una consulta lenta o N+1, revisa `EXPLAIN ANALYZE`, modifica una cosa y repite exactamente el escenario.
- **Reto 3:** solo si los datos lo justifican, añade Redis y diseña TTL e invalidación. Comprueba qué ocurre si la caché falla; mide aciertos y errores además de latencia.
- **Para enseñar:** scripts k6, configuración y resultados antes/después, incluyendo máquina, versiones, fechas y limitaciones. Los números no son comparables si el escenario cambia.

#### 5. Procesamiento de notificaciones: colas e idempotencia

**Pregunta:** ¿cómo procesas trabajo en segundo plano si el consumidor falla?

- **Base:** una API acepta una solicitud de notificación y RabbitMQ la entrega a un consumidor. Simula el envío; no dependas de un servicio de correo real.
- **Reto 1:** configura confirmaciones, reintentos limitados y una cola de mensajes fallidos. Mata el consumidor en local y observa la recuperación.
- **Reto 2:** entrega el mismo mensaje más de una vez y evita duplicar el efecto. Explica por qué «procesado exactamente una vez» no se consigue simplemente activando una opción.
- **Reto 3:** si la base de datos y la publicación deben ser coherentes, añade outbox e investiga qué pasa al reintentar la publicación.
- **Para enseñar:** diagrama del flujo, decisiones de reintento y tests que comprueben estado final y recuperación. Kafka queda como variante posterior si necesitas retención o reproducción.

#### 6. Despliegue de una API en cloud: operación y costes

**Pregunta:** ¿puede otra persona ejecutar y observar una versión identificable de tu aplicación?

- **Base:** escoge una API anterior, empaquétala y crea un pipeline de GitHub Actions que ejecute tests y publique una imagen.
- **Ejercicio previo local — proxy y HTTPS (equivalente a la fase 2):** añade Nginx o Caddy en Docker Compose delante de Spring Boot. Termina HTTPS en el proxy con un certificado de desarrollo confiable para los nombres usados; conserva el backend en una red interna sin publicar su puerto HTTP. Sirve el frontend y la API bajo un mismo origen y aprende el enrutado del proxy. Mantén las claves privadas fuera de Git y configura las cabeceras reenviadas para que Spring reconozca el protocolo original, confiando solo en el proxy controlado. Comprueba HTTPS, la redirección de HTTP a HTTPS, login/logout y el atributo `Secure`; verifica en un entorno de prueba sin excepciones locales que la cookie no se envía por HTTP. No necesitas cloud para este ejercicio.
- **Reto 1:** despliega una versión identificada por digest en un entorno económico, con HTTPS, secretos fuera del código y una base de datos accesible solo desde donde corresponda.
- **Reto 2:** añade métricas, una alerta y una prueba de humo; practica un rollback de aplicación y una restauración de backup en un entorno de pruebas.
- **Reto 3:** reproduce la infraestructura con Terraform o AWS CDK si tiene sentido para el proveedor elegido.
- **Seguridad y costes:** antes de crear recursos en AWS, activa MFA, usa permisos mínimos y configura alertas de presupuesto. Las alertas no son límites de gasto; revisa y elimina recursos que no necesites.
- **Para enseñar:** diagrama, pipeline, decisiones, costes aproximados y pasos para crear y limpiar el entorno. Puedes hacer una primera versión local si todavía no quieres asumir gastos.

#### 7. System design: decisiones con números

**Pregunta:** ¿cómo evoluciona un sistema cuando cambian su tráfico y sus requisitos?

- Elige dos problemas, como reservas de entradas y notificaciones. Para cada uno documenta requisitos, estimaciones con supuestos, diseño inicial, cuellos de botella y evolución.
- Compara alternativas concretas: transacción local frente a eventos, índice frente a caché, monolito modular frente a servicios separados. Explica qué evidencia te haría cambiar de decisión.
- Incluye diagramas, ADRs y un pequeño experimento conectado a alguno de los repos anteriores. No necesitas implementar todos los componentes de cada diseño.

#### 8. Proyecto integrador: tienda o plataforma de reservas

Construye una aplicación con un objetivo claro y un MVP pequeño. Empieza como **monolito modular** y aplica lo aprendido donde aporte valor: reserva consistente, acceso por propietario, tests, pipeline, observabilidad y despliegue. Añade caché, colas, pagos o servicios separados solo cuando exista una necesidad documentada.

**Para enseñar:** un flujo funcional de extremo a extremo, instrucciones reproducibles, decisiones, límites conocidos, tests y mediciones. Más tecnologías no significan automáticamente un proyecto mejor.

## Referencia: temas y ejercicios para profundizar

Las siguientes fases conservan ideas de la guía original. Úsalas como material de consulta para los repositorios anteriores: **no es necesario completarlas en orden, usar todas las herramientas ni construir un único laboratorio con todas las tecnologías**. Si algún criterio o calendario resulta demasiado ambicioso, prioriza el comportamiento verificable y las necesidades de cada proyecto.

### Contexto del material de referencia

Tu punto de partida es lo que ya has estudiado: REST, JPA, validación, testing con Spring y Testcontainers, Spring Security, Docker, CI/CD y Twelve-Factor. Vuelve a los apuntes cuando tengas una duda concreta.

**Ejemplo de referencia:** una tienda pequeña con catálogo, stock y pedidos. Las fases describen cómo evolucionaría un solo laboratorio; adapta sus ejercicios al repositorio independiente que corresponda en la ruta principal.

**Ritmo orientativo:** a 6–8 horas por semana, piensa en varios meses, no en una fecha de entrega fija. Avanza cuando puedas demostrar el criterio de la fase. En el README guarda instrucciones, resultados medidos y decisiones; usa un ADR breve cuando haya alternativas con consecuencias importantes.

## Fase 0 · Proyecto base: un pedido de extremo a extremo

**Objetivo:** tener una primera versión ejecutable y fácil de reproducir.

- [ ] Monta Spring Boot, PostgreSQL y Flyway. Versiona el esquema; no uses `ddl-auto=update` como mecanismo de migración.
- [ ] Separa catálogo, inventario y pedidos por módulos o paquetes. Empieza con `POST /orders` para reservar stock y `GET /orders/{id}` para consultar el pedido. Usa DTO, `@Valid` y respuestas de error coherentes.
- [ ] Configura la aplicación por entorno y mantén los secretos fuera de Git. Usa credenciales descartables en desarrollo. Documenta el contrato HTTP en el README u OpenAPI.
- [ ] Añade una prueba de integración con PostgreSQL en Testcontainers y un workflow pequeño que ejecute los tests en cada PR. Empieza a aplicar las reglas de seguridad al crear las rutas, no justo antes de desplegar.

**Hecho cuando:** tras clonar el repo, un comando documentado arranca el entorno local y puedes crear y consultar un pedido. Otro comando ejecuta los tests sin depender de la base de desarrollo.

## Fase 1 · Corrección, concurrencia y seguridad

**Objetivo:** demostrar que el flujo sigue siendo correcto cuando hay errores, peticiones concurrentes o permisos insuficientes.

- [ ] Cubre reglas de negocio con JUnit 5 y AssertJ; usa Mockito cuando necesites aislar una dependencia. Prueba validación y acceso con `@WebMvcTest` y `MockMvc`, y consultas con `@DataJpaTest` cuando el corte JPA aporte valor. Para transacciones y concurrencia, usa PostgreSQL real con Testcontainers.
- [ ] Fuerza un fallo después de descontar stock y comprueba que la transacción revierte tanto el descuento como el pedido. Revisa los límites de `@Transactional`, la autoinvocación y cuándo se hace rollback.
- [ ] Coordina dos transacciones independientes que intenten reservar la última unidad. Primero reproduce el problema de concurrencia del laboratorio y luego compáralo con una actualización condicional atómica o un bloqueo optimista (`@Version`). Explora el bloqueo pesimista si quieres comparar contención y espera. El test debe comprobar el estado final, no solo los códigos HTTP.
- [ ] Comprueba que una llamada anónima a una ruta protegida obtiene `401`, que un usuario autenticado sin permiso recibe la respuesta prevista y que **A no puede consultar el pedido de B**. Si ocultas la existencia del recurso, documenta la elección de `404` en vez de `403`. Añade casos de validación y verifica que las consultas reciben datos como parámetros.
- [ ] Usa `@WithMockUser` o `user(...)` para probar permisos y prueba por separado la autenticación que realmente uses. Si eliges JWT, valida firma, caducidad, emisor y audiencia con Spring Security; usa un proveedor de identidad si quieres practicar OAuth2/OIDC. No hace falta implementar un servidor de identidad propio para completar la fase.
- [ ] Para el equivalente al reto 3 de la bóveda, añade un frontend mínimo con login, listado por propietario y logout. Comprueba `HttpOnly`, los modos de `SameSite`, CSRF, caducidad por inactividad y límite absoluto, cambio del identificador al autenticar e invalidación al cerrar sesión. Con login manual, integra las estrategias de sesión y renovación CSRF de Spring Security. Puedes dejar `Secure` pendiente hasta el ejercicio de HTTPS de la fase 2; distingue las pruebas cross-origin de las cross-site.

**Hecho cuando:** los tests demuestran que no vendes más stock del disponible, que un fallo no deja un pedido a medias y que cada cliente solo accede a sus propios pedidos. JaCoCo puede orientar dónde mirar, pero un porcentaje no sustituye estas pruebas.

**Ampliaciones:** compara pools y virtual threads en una carga de I/O medida; practica interbloqueos y su prevención en una base descartable. Usa PIT para evaluar tests de reglas críticas, ArchUnit si necesitas hacer cumplir los límites de módulos, WireMock al incorporar una API externa y Pact si hay consumidores independientes.

## Fase 2 · Docker y CI/CD

**Objetivo:** construir y desplegar la misma versión de forma repetible.

- [ ] Crea un Dockerfile multietapa, con `.dockerignore` y un usuario no root en ejecución. Usa Compose para aplicación y PostgreSQL, con volumen y comprobaciones de salud. Añade Redis cuando exista un caso de uso, no por adelantado.
- [ ] Como ejercicio local equivalente al del proyecto 6, añade Nginx o Caddy como proxy inverso con HTTPS en Compose. Usa un certificado de desarrollo confiable, sirve frontend y API bajo el mismo origen y no publiques el puerto HTTP interno del backend. Configura la confianza en las cabeceras del proxy, mantén claves fuera de Git y comprueba la redirección HTTP a HTTPS, login/logout y cookies `Secure`. Documenta el recorrido navegador → HTTPS → proxy → backend y completa así la prueba de `Secure` pendiente del reto 3 de la bóveda; no dependas de las excepciones de `localhost` para demostrar su comportamiento.
- [ ] Completa GitHub Actions: en PR, compila y ejecuta pruebas; al integrar, publica una imagen identificable en GHCR. Si despliegas en staging, promueve por digest la misma imagen que probaste.
- [ ] Añade una prueba de humo después del despliegue y practica volver a la imagen anterior en staging. Comprueba por separado la compatibilidad de las migraciones de base de datos.
- [ ] Revisa dependencias e imagen con una herramienta de análisis como Trivy; prioriza hallazgos relevantes. Mide el tamaño de la imagen, sin imponer un límite universal.

**Hecho cuando:** un PR comprueba el cambio automáticamente y puedes identificar qué commit, imagen y configuración están desplegados. Puedes hacer un despliegue sencillo aquí; la infraestructura avanzada viene después.

**Ampliaciones:** replica el pipeline en Jenkins si lo pide tu entorno laboral. Kubernetes, Sonar y los despliegues canary son opciones útiles, no requisitos para este primer pipeline.

## Fase 3 · Observabilidad y primera prueba de carga

**Objetivo:** saber cómo se comporta el sistema antes de optimizarlo o escalarlo.

- [ ] Añade Spring Boot Actuator y Micrometer. Recoge tasa de peticiones, latencia, errores y conexiones del pool; visualízalos con Prometheus y Grafana o una alternativa. Usa logs estructurados con ID de correlación, sin guardar secretos ni datos sensibles.
- [ ] Define un escenario repetible con k6: mezcla de lecturas y escrituras, tamaño de datos, tasa de peticiones, duración y entorno. Fija un objetivo razonable de p95 y errores según el caso y registra la primera línea base.
- [ ] Aumenta la carga de forma controlada e identifica qué recurso se satura primero. Distingue una prueba de carga esperada de una de estrés, pico o larga duración.
- [ ] Define una alerta que te diga qué revisar y prueba que llega. Añade trazas con OpenTelemetry cuando seguir llamadas entre componentes te ayude a diagnosticar un problema.

**Hecho cuando:** puedes enseñar el escenario, los resultados y el primer cuello de botella con datos. El número total de peticiones no es por sí solo un criterio de éxito.

## Fase 4 · PostgreSQL primero; Redis si aporta valor

**Objetivo:** corregir el cuello de botella medido, sin añadir infraestructura innecesaria.

- [ ] Busca consultas N+1 y revisa los planes con `EXPLAIN ANALYZE` en un entorno de pruebas. Evalúa índices y, si el caso lo necesita, paginación por cursor. No subas el tamaño del pool HikariCP sin medir el efecto en la base de datos.
- [ ] Cambia una cosa cada vez y repite el mismo escenario. Guarda p95, errores y carga de la base antes y después, también si el cambio no ayuda.
- [ ] Si una lectura repetida sigue siendo cara y tolera datos temporalmente obsoletos, prueba Redis con *cache-aside*: define la clave, el TTL, la invalidación y cómo responde la aplicación si Redis no está disponible. Prueba qué sucede al caducar una clave popular. No conviertas la caché en la fuente de verdad del stock.

**Hecho cuando:** sabes qué cambio mejoró el escenario y por qué. Si PostgreSQL ya satisface el objetivo, **no añadir Redis es un resultado válido**.

## Fase 5 · Mensajería fiable

**Objetivo:** sacar trabajo no esencial de la petición HTTP sin perderlo ni duplicar sus efectos.

- [ ] Empieza con RabbitMQ: envía una notificación tras confirmar el pedido. Aprende colas, enrutado, `ack`/`nack`, reintentos acotados y DLQ.
- [ ] Simula un fallo del consumidor en local. Reentrega el mismo mensaje y comprueba que su efecto no se duplica, por ejemplo, guardando un identificador de evento con una restricción de unicidad.
- [ ] Si perder la notificación entre el commit y la publicación no es aceptable, guarda el evento en una tabla *outbox* en la misma transacción que el pedido. Publícalo después y conserva la idempotencia: el publicador puede repetir un envío.
- [ ] Para llamadas externas, establece timeouts. Reintenta de forma acotada solo si la operación es segura de repetir. Evalúa un circuit breaker o un bulkhead si observas propagación de fallos.

**Hecho cuando:** el pedido sigue siendo correcto aunque falle el consumidor; puedes explicar si el mensaje se reintenta, queda en la DLQ o se procesa al recuperarse.

**Ampliaciones:** Kafka si necesitas retención, reproducción de eventos o varios grupos de consumidores independientes. Saga si una operación cruza servicios con transacciones propias y necesita compensaciones. No los añadas solo para reemplazar una transacción local.

## Fase 6 · AWS y operación

**Objetivo:** desplegar y operar el mismo proyecto con necesidades y costes conocidos.

- [ ] Antes de aprovisionar: activa MFA, evita usar la cuenta raíz a diario, aplica mínimo privilegio y configura AWS Budgets. Las alertas **no son un límite de gasto**; revisa costes y elimina recursos de práctica.
- [ ] Si eliges AWS, empieza con la infraestructura mínima. Publica en ECR con GitHub Actions y OIDC, sin claves AWS persistentes. Practica ECS/Fargate, HTTPS y PostgreSQL en RDS con acceso privado cuando el ejercicio lo justifique. Usa roles y un gestor de secretos. No añadas Redis gestionado ni un broker por defecto.
- [ ] Lleva contigo las métricas, pruebas de humo y alertas. Prueba restaurar una copia de seguridad en una instancia aparte y documenta el rollback. Si necesitas varias réplicas, configura el balanceo y comprueba el autoescalado con el escenario de carga ya definido.
- [ ] Cuando la configuración sea estable, versiona la infraestructura con Terraform o AWS CDK y documenta cómo crearla y limpiarla. Revisa costes persistentes de bases de datos, balanceadores y NAT.

**Hecho cuando:** puedes desplegar una versión identificable con HTTPS, comprobar su salud, recuperar los datos y explicar qué cuesta mantener el entorno. Si la carga no justifica autoescalado, no es requisito.

## System design · En paralelo desde el inicio

- [ ] Define primero requisitos: qué espera el usuario, qué debe ser consistente y qué objetivo de latencia y disponibilidad necesitas. Estima tráfico y almacenamiento con supuestos explícitos.
- [ ] Dibuja el camino de una petición y marca dónde puede fallar. Registra en ADRs las decisiones del laboratorio: monolito modular frente a extracción de servicios, PostgreSQL frente a caché, llamada síncrona frente a cola. Explica qué evidencia te haría cambiar de decisión.
- [ ] Estudia balanceo, replicación, particionado, CAP y consistencia eventual cuando ayuden a explicar un problema concreto. Practica en papel con un sistema de reservas, un acortador de URLs o un chat; no hace falta construir todos.

**Recursos:** *Designing Data-Intensive Applications*, *System Design Interview* y *System Design Primer*. Spring Modulith, JFR, CDC, CQRS o event sourcing quedan como exploraciones cuando haya una necesidad concreta.

## Antes de abrir la tienda a usuarios reales

- [ ] Comprueba autorización, protección básica contra abuso, backups con restauración probada, alertas, un runbook y el control de costes.
- [ ] Revisa qué datos personales guardas, su retención y las obligaciones aplicables. Si añades pagos, empieza en modo test con un proveedor; no almacenes datos de tarjeta y verifica las firmas de los webhooks. No confirmes un pago solo por la redirección del navegador.
- [ ] Lanza un MVP pequeño cuando puedas operarlo con seguridad; no esperes a completar todos los extras.

**Mapa:** proyecto base → corrección y seguridad → Docker y CI/CD → observabilidad y carga → PostgreSQL y Redis si aporta valor → mensajería → AWS avanzado. System design acompaña todo el recorrido.
