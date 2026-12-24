# Normativa y límites del filtro

Revisión: 2 de noviembre de 2026. Fuentes primarias enlazadas; no se ha usado un borrador como norma vigente.

## España: rango 400

La [Resolución de 14 de abril de 2026 (BOE-A-2026-8409)](https://www.boe.es/diario_boe/txt.php?id=BOE-A-2026-8409), publicada el 16 de abril y con efectos desde el 17, atribuye el rango nacional 400 de nueve cifras a llamadas comerciales. Fija seis meses para su puesta en servicio. El [Ministerio confirmó el 16 de octubre](https://digital.gob.es/comunicacion/notas-prensa/secretaria-estado-telecomunicaciones-e-infraestructuras-digitales/2026/10/a-partir-de-manana-las-llamadas-comerciales-solo-podran-realizar) su aplicación desde el **17 de octubre de 2026**.

La resolución reserva ese rango para originar llamadas comerciales: no admite devolución de llamadas ni atención al cliente. Su apartado primero remite al ámbito y excepciones transitorias de la Ley 10/2025; no debe presentarse como prueba de que cualquier otra llamada es lícita o ilícita. El apartado tercero permite al operador ofrecer desconexión del rango previa solicitud.

La [Orden TDF/149/2025](https://www.boe.es/buscar/act.php?id=BOE-A-2025-2870) es el antecedente contra la suplantación telefónica. La [nota ministerial de octubre de 2026](https://digital.gob.es/comunicacion/notas-prensa/secretaria-estado-telecomunicaciones-e-infraestructuras-digitales/2026/10/a-partir-de-manana-las-llamadas-comerciales-solo-podran-realizar) diferencia atención al cliente: numeración geográfica, números cortos atribuidos y 800/900. No se bloquean estos rangos por defecto. Las reclamaciones pueden dirigirse a OAUT o CNMC.

## Android y permisos

Según la [referencia oficial de CallScreeningService](https://developer.android.com/reference/android/telecom/CallScreeningService):

- Android vincula el servicio de la aplicación elegida para el rol `ROLE_CALL_SCREENING`. La persona debe concederlo; instalar no activa el filtro.
- Cada llamada entrante exige respuesta en menos de cinco segundos. La decisión debe ser local y rápida.
- Sin `READ_CONTACTS`, Android no entrega al servicio las llamadas de números guardados en contactos: no se garantiza su bloqueo aunque coincidan.
- Sólo se entregan llamadas con esquema `tel`; números ocultos, desconocidos, no disponibles o de teléfono público quedan fuera. No cubre llamadas de WhatsApp u otras aplicaciones.
- Las salientes no se bloquean mediante esta respuesta. Los rechazos quedan registrados por el sistema como llamadas bloqueadas.

El proyecto usa Android 10/API 29 como mínimo para el flujo de roles. `BIND_SCREENING_SERVICE` protege el servicio en el manifiesto: no es un permiso de acceso que se solicite a la persona. No hace falta pedir acceso a contactos, registro de llamadas, micrófono, SMS o Internet para comparar prefijos.

## Alcance práctico y privacidad

El filtro compara el identificador recibido, no verifica quién llama. El fraude puede emplear otros rangos o identificadores falsificados. La ausencia de 400 no demuestra que una llamada sea segura. Los prefijos configurables pueden bloquear llamadas legítimas: añadirlos exige criterio de la persona.

Los ajustes se guardan en el dispositivo; no es necesario almacenar números recibidos. Antes de publicar, revisar la política de privacidad y las declaraciones exigidas por la tienda para la versión finalmente distribuida. Comprobar en dispositivo real el rol, reinicio, contactos, doble SIM y personalizaciones del fabricante; una compilación correcta no acredita la recepción real de llamadas.
