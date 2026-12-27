# Política de Privacidad — SoftMix

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto de Soporte:** maanindersinghsidhu@gmail.com  
**URL de la política online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix

## 1. Operación Local
SoftMix (`com.northfield.softmix`) está diseñado para operar sin conexión en su dispositivo Android. Todos los presets de equipos, presupuestos, configuraciones de costos e historiales de cotizaciones se almacenan localmente en una base de datos Room SQLite y preferencias DataStore.

## 2. Permisos
SoftMix solicita **cero permisos sensibles en tiempo de ejecución** (sin cámara, ubicación, contactos o almacenamiento). Al elegir analizar una foto de mancha, SoftMix utiliza el selector de fotos del sistema Android, concediendo acceso temporal únicamente a la imagen seleccionada.

## 3. Sincronización en la Nube y Funciones de IA (Pro)
- **Inicio de sesión con Google y Sincronización:** Es estrictamente opcional. Si se activa, los presets y cotizaciones se almacenan en una base de datos Cloud Firestore (`soft-mix`) segura y vinculada a su ID de usuario (`uid`).
- **Firebase AI Logic:** Al enviar una foto de la propiedad para inspección en línea, la imagen se envía de forma segura a Google Firebase AI Logic (`gemini-2.5-flash`) únicamente para devolver recomendaciones de seguridad y SH %.
- **Google Play Billing:** Las suscripciones y desbloqueos vitalicios son procesados de forma exclusiva por Google Play Billing; Northfield Software LTD nunca recibe ni almacena sus datos de pago.

## 4. Eliminación y Exportación de Datos
Puede exportar sus datos como CSV o JSON en cualquier momento, eliminar registros locales o solicitar la eliminación completa de la cuenta enviando un correo a `maanindersinghsidhu@gmail.com`.
