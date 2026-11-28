# Dylan Floating Menu

Proyecto Android para Android 6.0+ (probado como objetivo de compatibilidad para Android 12).

## Funciones
- Botón flotante circular con la letra **D**.
- Al tocarlo, abre una tarjeta compacta con el nombre **Dylan**.
- **−** minimiza la tarjeta y vuelve al botón flotante.
- **×** cierra el menú y detiene el servicio.
- Solicita el permiso de superposición de Android.
- Mantiene el servicio mediante una notificación persistente.

## Compilar automáticamente en la nube (GitHub Actions)
1. Crea un repositorio nuevo en GitHub.
2. Sube el contenido completo de esta carpeta a la rama `main` (incluida la carpeta oculta `.github`).
3. Abre la pestaña **Actions** del repositorio y selecciona **Build Dylan APK**.
4. Pulsa **Run workflow** si no se inició automáticamente al subir los archivos.
5. Cuando termine correctamente, abre la ejecución y descarga el artefacto **Dylan-Floating-Menu-APK**.
6. Dentro del ZIP descargado estará `app-debug.apk`.

La compilación usa Java 17, Gradle 8.2.1 y Android SDK 34. Este entorno de trabajo no tiene Android SDK ni Gradle instalados y no tiene acceso a tu cuenta de GitHub, por lo que no puede ejecutar la compilación remota ni adjuntar un APK ya compilado desde aquí.
