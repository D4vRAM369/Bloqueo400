<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Bloqueo400 icon: a hammer hitting the number 400">

# Bloqueo400

**Block sales and spam calls on Android by prefix, without handing your data to anyone.**

[Español](README.md) · **English**

![Android 10 or later](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![No Internet permission](https://img.shields.io/badge/Internet-no%20permission-064050)
[![GPL-3.0 license](https://img.shields.io/badge/License-GPL--3.0-blue)](LICENSE)

[![Download APK](https://img.shields.io/badge/Download%20APK-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/D4vRAM369/Bloqueo400/releases/latest)
[![Add to Obtainium](https://img.shields.io/badge/Obtainium-6A3DE8?style=for-the-badge&logo=obtainium&logoColor=white)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.d4vram369.bloqueo400%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FD4vRAM369%2FBloqueo400%22%2C%22author%22%3A%22D4vRAM369%22%2C%22name%22%3A%22Bloqueo400%22%7D)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black)](https://www.buymeacoffee.com/D4vRAM369)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-FF6433?style=for-the-badge&logo=kofi&logoColor=white)](https://ko-fi.com/d4vram369)

<img src="info/capturas/en/principal.png" width="23%" alt="Main screen with the filter active and two blocked prefixes">
<img src="info/capturas/en/anadir.png" width="23%" alt="Sheet for adding a prefix, showing what it will block">
<img src="info/capturas/en/ayuda.png" width="23%" alt="Help screen, with privacy and why contacts are not blocked">
<img src="info/capturas/en/oscuro.png" width="23%" alt="Main screen in dark mode">

</div>

## Why 400

In Spain, sales calls must come from numbers starting with **400** since 17 October 2026, with some transitional exceptions ([official gazette, in Spanish](https://www.boe.es/diario_boe/txt.php?id=BOE-A-2026-8409)). Bloqueo400 (“Block400”) rejects those calls and comes with the `400` rule already set.

You can also block other prefixes, from 3 digits, or a specific number.

The app is in Spanish and English, following your phone's language.

> **Would you rather not install anything?** Your Spanish carrier may offer to disconnect calls from the 400 range. Ask whether it already does.

## Install

1. Download the APK from the [latest release](https://github.com/D4vRAM369/Bloqueo400/releases/latest) and open it on your phone. Android will ask for permission to install apps from your browser.
2. Open Bloqueo400 and tap **Authorize filter**.
3. Choose Bloqueo400 in the Android dialog. Only one app can be the call filter.

Once the card says **Protected**, it is working.

**No dialog?** Android stops showing it if you decline several times. Choose Bloqueo400 in Settings › Default apps › Caller ID & spam app. The name may vary by phone.

### Check that it works

Add the first 5 digits of another phone as a rule and call yourself from it: your phone should not ring. **That number must not be in your contacts**, because Android does not filter them. Then remove the rule.

For a phone from outside Spain, start the rule with `+` and the country code.

**Updates:** the app never connects to the Internet, so it cannot tell you about new versions. If you want to be notified, add it to [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22io.github.d4vram369.bloqueo400%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FD4vRAM369%2FBloqueo400%22%2C%22author%22%3A%22D4vRAM369%22%2C%22name%22%3A%22Bloqueo400%22%7D), an app that watches for new releases on GitHub. It is optional.

## What you can block

| Rule | What it blocks |
|---|---|
| `400` | All 400 xxx xxx numbers |
| `62023` | 620 23x xxx numbers |
| `612345678` | Only that number |
| `+44` | Numbers from the United Kingdom and other territories that use +44 |

Rules without `+` apply to Spanish numbers, whether they arrive with +34 or not.

### One rule, many numbers

The same company may call you from numbers that start the same and end differently. I have had calls from Movistar, a Spanish carrier, from numbers starting with 62023: those 5 digits block them all at once.

In Spain, 400 is only for sales calls. A mobile prefix such as 62023 can also include private individuals. Use **Test a number** to check your rules.

Expecting a call? The switch on the card pauses your rules without deleting them.

## Temporary rules (since v1.3)

For bursts of calls that last a few days, such as several mobiles starting with 614 that hang up when you answer. Blocking that prefix forever would also block private individuals.

1. Tap **Add** and type the prefix or number.
2. Under **For how long**, choose **1, 3, 7 or 30 days**, or **Other** (1 to 999 hours, or 1 to 365 days). **Always** is selected by default.
3. The list shows the time left.

Since v1.3.1, the **pencil** on each rule lets you change its number or duration. If you only change the number, the countdown carries on.

When it ends, the rule stops blocking and shows as **Finished**. **Repeat** starts it again for the same length. To extend or change it, add the same prefix again.

Time is measured with your phone's clock.

v1.3 also adds a **filter guide** (on first launch and from Help) and a button to switch between light and dark themes.

## Privacy

- No Internet, contacts, SMS or call log permission.
- No ads, analytics or accounts.
- Your rules are stored only on your phone. The app does not record who calls you.

## What it cannot do

- **Saved contacts:** Android only asks the filter about a contact if the app can read your address book, and Bloqueo400 does not request that permission. To block someone you have saved, use the blocking in your Phone app.
- **Hidden numbers:** they always get through.
- **WhatsApp and other apps:** their calls never reach the filter.
- **Spoofing:** the app checks the number shown on screen, not who is really calling.

Rejected calls may still appear in your call history. More detail, in Spanish: [regulation and limits](info/NORMATIVA.md) and [tests](info/PRUEBAS.md).

## Build

You need JDK 17 and Android SDK 37.

```sh
git clone https://github.com/D4vRAM369/Bloqueo400.git
cd Bloqueo400
./gradlew assembleDebug testDebugUnitTest
```

The APK is written to `app/build/outputs/apk/debug/`. It installs as “Bloqueo400 (prueba)” (“test”), separate from the regular app.

## Support the project

Bloqueo400 is free. If it saves you some calls, you can buy me a coffee on [Buy Me a Coffee](https://www.buymeacoffee.com/D4vRAM369) or [Ko-fi](https://ko-fi.com/d4vram369). Found a bug? [Open an issue](https://github.com/D4vRAM369/Bloqueo400/issues).

## License

[GPL-3.0](LICENSE). Brand icons come from [Simple Icons](https://simpleicons.org) and belong to their owners. The name on the splash screen uses [Lilita One](https://fonts.google.com/specimen/Lilita+One) by Juan Montoreano (OFL 1.1).
