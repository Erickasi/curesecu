# Overlay Translate — Android app project

Native Android Studio project (Java). It is not a browser extension or a web app.

## What it does
- Draggable floating bubble (`文`) appears over other apps.
- Tap the bubble to toggle translation; hold it to open the personal dictionary.
- Accessibility service scans visible accessibility text nodes and places Portuguese overlays above them.
- Uses Google Cloud Translation API v2 (`source=en`, `target=pt-BR`).
- Dictionary mappings are stored persistently in Android SharedPreferences. They replace whole-word matches in the translated output (case-insensitive).

## Requirements / setup
1. Open this folder in Android Studio (Giraffe or newer; Android Gradle Plugin 8.6.1).
2. Let Gradle sync and build/install the app on an Android device (API 26+).
3. In Google Cloud Console, enable Cloud Translation API and create an API key with appropriate restrictions and billing. Enter the key in the app and save it.
4. In Android settings, grant **Display over other apps**.
5. In Android settings > Accessibility > Downloaded/Installed apps, enable **Overlay Translate**.
6. Return to the app and tap **Iniciar ícone flutuante**.

## Important limitations
- Android does not let an ordinary app rewrite another app's actual view hierarchy. This app uses accessibility data and a non-interactive overlay positioned over detected text; the original English text may remain underneath or show through if the target app redraws.
- Only text exposed through Android Accessibility nodes can be detected. Games, video, canvas-rendered text, secure/protected screens, some WebViews, and apps that block accessibility are not supported.
- The current implementation scans visible text and translates individual nodes. It is a practical prototype, not a guarantee of perfect screen-wide localization. Overlays may need tuning for particular apps, scrolling, and complex layouts.
- API requests send detected English text to Google Cloud Translation. Secure your API key; do not publish it in a public repository. API usage may incur charges.
- Android may restrict background services or overlay behavior depending on device manufacturer/version.
- Tap bubble: toggle translation. Long-press bubble: dictionary.
