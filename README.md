<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Icono de Bloqueo400: un martillo golpea el número 400">

# Bloqueo400

**Bloquea llamadas comerciales y spam en Android por prefijo, sin entregar tus datos a nadie.**

**Español** · [English](README-EN.md)

![Android 10 o superior](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Sin permiso de Internet](https://img.shields.io/badge/Internet-sin%20permiso-064050)
[![Licencia GPL-3.0](https://img.shields.io/badge/Licencia-GPL--3.0-blue)](LICENSE)

[![Descargar APK](https://img.shields.io/badge/Descargar%20APK-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/D4vRAM369/Bloqueo400/releases/latest)
[![Añadir a Obtainium](https://img.shields.io/badge/Obtainium-6A3DE8?style=for-the-badge&logo=obtainium&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.d4vram369.bloqueo400%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FD4vRAM369%2FBloqueo400%22%2C%22author%22%3A%22D4vRAM369%22%2C%22name%22%3A%22Bloqueo400%22%7D)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black)](https://www.buymeacoffee.com/D4vRAM369)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-FF6433?style=for-the-badge&logo=kofi&logoColor=white)](https://ko-fi.com/d4vram369)

<img src="info/capturas/principal.png" width="23%" alt="Pantalla principal con el filtro activo y dos prefijos bloqueados">
<img src="info/capturas/anadir.png" width="23%" alt="Hoja para añadir un prefijo, con un ejemplo de lo que bloqueará">
<img src="info/capturas/ayuda.png" width="23%" alt="Pantalla de ayuda y enlaces del proyecto">
<img src="info/capturas/oscuro.png" width="23%" alt="Pantalla principal en modo oscuro">

</div>

## Por qué el 400

En España, las llamadas comerciales deben hacerse desde números que empiezan por **400** desde el 17 de octubre de 2026, salvo excepciones transitorias ([BOE](https://www.boe.es/diario_boe/txt.php?id=BOE-A-2026-8409)). Bloqueo400 rechaza esas llamadas y trae la regla `400` puesta de serie.

También puedes bloquear otros prefijos, desde 3 cifras, o un número concreto.

La app está en español y en inglés, según el idioma del teléfono.

> **¿No quieres instalar nada?** Tu operadora puede ofrecerte desconectar las llamadas del rango 400. Pregúntale si ya lo hace.

## Instalar

1. Descarga el APK de la [última versión](https://github.com/D4vRAM369/Bloqueo400/releases/latest) y ábrelo en el teléfono. Android te pedirá permiso para instalar apps desde el navegador.
2. Abre Bloqueo400 y pulsa **Autorizar filtro**.
3. Elige Bloqueo400 en el diálogo de Android. Solo una app puede ser el filtro de llamadas.

Cuando la tarjeta diga **Protegido**, ya está funcionando.

**¿No sale el diálogo?** Android deja de mostrarlo si lo rechazas varias veces. Elige Bloqueo400 en Ajustes › Aplicaciones predeterminadas › Identificación de llamadas y spam. El nombre puede cambiar según el teléfono.

### Comprobar que funciona

Añade como regla las 5 primeras cifras de otro teléfono y llámate desde él: no debería sonar. **Ese número no puede estar en tus contactos**, porque Android no los filtra. Después, borra la regla.

**Actualizaciones:** la app no se conecta a Internet, así que no puede avisarte. Si quieres recibir avisos, añádela a [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.d4vram369.bloqueo400%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FD4vRAM369%2FBloqueo400%22%2C%22author%22%3A%22D4vRAM369%22%2C%22name%22%3A%22Bloqueo400%22%7D), una app que vigila las versiones nuevas en GitHub. Es opcional.

## Qué puedes bloquear

| Regla | Qué bloquea |
|---|---|
| `400` | Todos los números 400 xxx xxx |
| `62023` | Los números 620 23x xxx |
| `612345678` | Solo ese número |
| `+44` | Los números del Reino Unido y de otros territorios que usan +44 |

Las reglas sin `+` se aplican a números españoles, lleguen con +34 o sin él.

### Una regla, muchos números

Una misma empresa puede llamarte desde números que empiezan igual y acaban distinto. A mí me han llamado de Movistar desde números que empiezan por 62023: con esas 5 cifras los bloqueo de una vez.

El 400 es solo para llamadas comerciales. Un prefijo de móvil, como 62023, también puede incluir a particulares. Usa **Probar un número** para comprobar tus reglas.

¿Esperas una llamada? El interruptor de la tarjeta pone tus reglas en pausa sin borrarlas.

## Bloqueos temporales (desde la v1.3)

Para rachas de llamadas que duran unos días, como varios móviles que empiezan por 614 y cuelgan al contestar. Bloquear ese prefijo para siempre también cortaría a particulares.

1. Pulsa **Añadir** y escribe el prefijo o número.
2. En **Durante**, elige **1, 3, 7 o 30 días**, u **Otro** (de 1 a 999 horas, o de 1 a 365 días). **Siempre** es la opción marcada.
3. La lista muestra el tiempo que queda.

Desde la v1.3.1, el **lápiz** de cada regla permite cambiar su número o su duración. Si solo cambias el número, la cuenta atrás sigue igual.

Al terminar, la regla deja de bloquear y aparece como **Terminado**. Con **Repetir** vuelve a empezar con la misma duración. Para alargarla o cambiarla, añade otra vez el mismo prefijo.

El tiempo se mide con la hora del teléfono.

La v1.3 trae además una **guía de filtros** (la primera vez y desde Ayuda) y un botón para cambiar entre tema claro y oscuro.

## Privacidad

- Sin permiso de Internet, contactos, SMS ni registro de llamadas.
- Sin anuncios, analíticas ni cuentas.
- Tus reglas se guardan solo en el teléfono. La app no guarda quién te llama.

## Qué no puede hacer

- **Contactos guardados:** Android solo consulta al filtro por un contacto si la app puede leer tu agenda, y Bloqueo400 no pide ese permiso. Para bloquear a alguien guardado, usa el bloqueo de tu app Teléfono.
- **Números ocultos:** siempre pasan.
- **WhatsApp y otras apps:** sus llamadas no llegan al filtro.
- **Suplantación:** la app compara el número que aparece en pantalla, no quién llama de verdad.

Las llamadas rechazadas pueden seguir apareciendo en el historial del teléfono. Más detalle en [normativa y límites](info/NORMATIVA.md) y [pruebas realizadas](info/PRUEBAS.md).

## Compilar

Necesitas JDK 17 y Android SDK 37.

```sh
git clone https://github.com/D4vRAM369/Bloqueo400.git
cd Bloqueo400
./gradlew assembleDebug testDebugUnitTest
```

El APK queda en `app/build/outputs/apk/debug/`. Se instala como «Bloqueo400 (prueba)», aparte de la app normal.

## Apoyar el proyecto

Bloqueo400 es gratis. Si te ahorra llamadas, puedes invitarme a un café en [Buy Me a Coffee](https://www.buymeacoffee.com/D4vRAM369) o [Ko-fi](https://ko-fi.com/d4vram369). ¿Has encontrado un fallo? [Abre una incidencia](https://github.com/D4vRAM369/Bloqueo400/issues).

## Licencia

[GPL-3.0](LICENSE). Los iconos de marcas proceden de [Simple Icons](https://simpleicons.org) y pertenecen a sus propietarios. El nombre del arranque usa [Lilita One](https://fonts.google.com/specimen/Lilita+One), de Juan Montoreano (OFL 1.1).
