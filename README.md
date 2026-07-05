# HIDRAFOR · APK con Capacitor

Aplicación Android para bomberos forestales: cronómetro de intervención con alarma de hidratación cada 15 minutos, parada técnica con checklist de conciencia situacional cada 30 minutos, contador de pasos y registro CSV de cada activación.

La versión APK usa **notificaciones nativas de Android**, de modo que las alarmas suenan y vibran **aunque la pantalla esté bloqueada o la app en segundo plano**, cada una con su sonido propio (`hidra.wav` y `parada.wav`).

## Cómo obtener el APK (sin Android Studio)

El repositorio incluye un workflow de GitHub Actions que compila el APK en la nube.

1. Crea un repositorio nuevo en GitHub (por ejemplo `hidrafor`) y sube **todo el contenido de esta carpeta**, incluida la carpeta oculta `.github`.
2. Al hacer el primer push, GitHub compila automáticamente. También puedes lanzarlo a mano en la pestaña **Actions → Compilar APK de HIDRAFOR → Run workflow**.
3. Cuando termine (unos 5–8 minutos), entra en la ejecución y descarga el artefacto **hidrafor-apk** (contiene `app-debug.apk`).
4. Pasa el APK al móvil (cable, Drive, Telegram...) e instálalo. Android pedirá permitir la instalación de orígenes desconocidos: acéptalo solo para esta instalación.

## Primer arranque en el móvil

- Acepta el permiso de **notificaciones** cuando la app lo pida: es imprescindible para que las alarmas suenen con la pantalla bloqueada.
- Recomendado: en Ajustes → Aplicaciones → HIDRAFOR → Batería, selecciona **Sin restricciones**, para que el sistema no retrase las alarmas.
- En algunos Android 12+ conviene además activar **Alarmas y recordatorios** para HIDRAFOR (Ajustes → Aplicaciones → Acceso especial), lo que garantiza la puntualidad exacta de los avisos.
- Usa los botones **Probar alarma** antes de salir a intervención para verificar volumen y vibración.

## Estructura del proyecto

```
hidrafor/
├── www/index.html            ← la aplicación completa (HTML/CSS/JS)
├── sounds/hidra.wav          ← sonido de hidratación (doble pitido agudo ×3)
├── sounds/parada.wav         ← sonido de parada técnica (sirena bitonal ×4)
├── capacitor.config.json     ← identidad de la app (org.previfor.hidrafor)
├── package.json              ← dependencias de Capacitor
├── icons/android/mipmap-*   ← icono de la app en todas las densidades
└── .github/workflows/build-apk.yml  ← compilación automática del APK
```

## Notas de funcionamiento

- **Alarmas en segundo plano:** al pulsar *Iniciar intervención* se programan 8 horas de avisos (32 marcas cada 15 min). *Pausa* las cancela y *Reanudar* las reprograma desde el punto exacto. *Finalizar* las cancela todas.
- **Registro CSV:** al finalizar (o con *Exportar CSV*) el archivo se guarda en `Documentos/HIDRAFOR/` y se abre la hoja de compartir para enviarlo por correo, WhatsApp, etc. Formato: fecha ISO; hora; tiempo de intervención; evento; detalle; pasos acumulados; paradas; hidrataciones.
- **Pasos:** estimación por acelerómetro; requiere la app en primer plano (la pantalla se mantiene encendida automáticamente durante la intervención).
- **Compilación local (opcional):** si algún día prefieres Android Studio: `npm install`, `npx cap add android`, copiar los `.wav` a `android/app/src/main/res/raw/`, `npx cap sync android` y abrir la carpeta `android/`.

## Versión firmada (opcional, para distribuir)

El APK generado es *debug*: perfectamente válido para uso propio y de la cuadrilla. Si en el futuro quieres publicarlo (Play Store o distribución amplia), habrá que generar un *keystore* y firmar una versión *release*; puedo prepararte ese paso cuando lo necesites.
