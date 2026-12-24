# Bloqueo de prefijos

App nativa Kotlin, Android 10 o superior. Versión 1.1 con icono 400/martillo y pantalla de inicio nativa. Rechaza llamadas telefónicas entrantes que coinciden con reglas locales. Incluye `400` de inicio. Sin permisos de contactos, llamadas, SMS, micrófono ni Internet; sin servicios externos ni registro propio de números.

## Instalar y activar

1. Instala el APK de prueba incluido. Es una versión debug, no una publicación firmada para tienda.
2. Abre **Bloqueo de prefijos** y pulsa **Autorizar filtro de llamadas**.
3. Selecciona esta aplicación en el diálogo de Android. Solo puede haber una app con ese rol.
4. Mantén **Activar mis reglas** encendido. Comprueba el estado al volver a la pantalla.
5. Añade o elimina reglas. Quitar todas permite todas las llamadas. Desactivar reglas deja el rol concedido, pero permite las llamadas.

La regla `400` coincide con `400123456`, `+34400123456` y `0034400123456`. Solo se consideran nacionales españoles los números de nueve cifras, o +34/0034 seguido de nueve cifras. No se elimina un código de país extranjero. Las reglas internacionales empiezan con `+` (también se acepta `00` al introducirlas). Mínimo tres cifras para reglas nacionales; máximo cien reglas.

**Sin permiso de contactos Android no entrega llamadas de contactos guardados.** Los ocultos, llamadas de apps y otras llamadas que el sistema no entregue quedan fuera. La app compara el identificador, no autentica al emisor. El historial y los avisos de bloqueo dependen del marcador/fabricante; el servicio no solicita ocultarlos.

## Compilar

Abre esta carpeta en Android Studio, instala Android SDK 36 y utiliza JDK 17. El proyecto utiliza AGP 9.1.1 con soporte Kotlin incorporado; no necesita plugin Kotlin adicional. Gradle Wrapper 9.3.1 incluido.

```sh
export ANDROID_HOME=/ruta/al/Android/Sdk
./gradlew assembleDebug testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

La primera compilación necesita descargar las herramientas declaradas desde Google/Maven Central. No hay librerías de ejecución externas; JUnit se utiliza únicamente en pruebas.

## Estructura

- `MainActivity.kt`: autorización del rol, estado, edición y comprobador de reglas.
- `RuleStore.kt`: preferencias privadas, sin copia de seguridad de la aplicación.
- `PrefixMatcher.kt`: comparación pura, sin acceso a Android.
- `PrefixScreeningService.kt`: respuesta inmediata local; solo entrantes, identidad visible y esquema tel. Ante error interno permite la llamada.
- `docs/NORMATIVA.md`: revisión de fuentes oficiales y límites.
- `docs/PRUEBAS.md`: resultados y protocolo manual.

No se ha publicado en Google Play. Para distribuir una versión final, configura una clave privada de firma y revisa las declaraciones de privacidad y requisitos vigentes de la tienda.
