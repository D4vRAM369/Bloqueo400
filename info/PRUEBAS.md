# Pruebas de la versión 1.2

Fecha: 24 de diciembre de 2026. Emulador Pixel 9a con Android API 37.

## Automáticas

- 12 pruebas JUnit sobre formatos de número, prefijos, números completos, reglas repetidas y estados del filtro.
- Android Lint: 0 errores.

## En el emulador

Reglas activas: `400`, `62023` y `612345678`.

| Llamada simulada | Resultado |
|---|---|
| 400123456 | Rechazada |
| 620231234 | Rechazada |
| 612345678 | Rechazada |
| 620241234 | Permitida |
| 400123456, con las reglas en pausa | Permitida |

- La versión final reducida con R8 repite los resultados de `400` y `62023`.
- El diálogo de Android para elegir el filtro funciona. Al revocarlo desde fuera, la app muestra «Aún no protege».
- También se han probado añadir, borrar, deshacer, modo oscuro, letra al 200 %, giro de pantalla y teléfono sin navegador.

## Qué no demuestran estas pruebas

Un emulador no reproduce una red móvil ni las modificaciones de cada fabricante. No se ha probado en Android 10 ni con doble SIM.
