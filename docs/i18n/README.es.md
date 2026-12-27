# SoftMix — Aplicación de Proporción y Presupuestos de Lavado a Presión

**SoftMix** (`com.northfield.softmix`) es un instrumento de campo de alto contraste y legible a la luz del sol, construido específicamente para contratistas de lavado a presión y lavado suave. Dosifique concentraciones exactas de Hipoclorito de Sodio (SH %) y cree presupuestos para entradas, techos y revestimientos en segundos y sin conexión.

## Capacidades Principales
- **Dial Proportioner de Doble Anillo (`0–5`):** Dial interactivo en Compose con detentores hápticos que simulan válvulas de SH, agua y surfactante, recetas de tanques y relaciones de inyectores downstream (`10:1`, `15:1`, `20:1`).
- **Presets de Seguridad de Superficies:** Rangos de SH y uso de galones para revestimientos de vinilo, estuco/EIFS, techos de tejas asfálticas, concreto, madera y ladrillo.
- **Pila de Tarjetas de Presupuesto:** Estimador de pies cuadrados y lineales con multiplicadores de pendiente (`1.00x`–`1.55x`), telemetría de margen bruto, paquetes Bueno/Mikel/Óptimo y exportación SMS / CSV / PDF Pro.
- **Widget Jetpack Glance:** Fije su preset de equipo activo directamente en su tableta o teléfono.
- **Asesor IA de Manchas y Sustratos (Pro):** Utiliza el selector de fotos de Android + Firebase AI Logic (`gemini-2.5-flash`) con vista previa heurística para clasificar manchas y proteger superficies delicadas.
- **Sincronización en la nube opcional (Pro):** Autenticación de Google Credential Manager + Firebase Auth y Cloud Firestore (`soft-mix`).

## Funcionamiento Sin Conexión y Privacidad
- Las calculadoras principales, la base de Room y las exportaciones funcionan 100% sin conexión con cero inicios de sesión obligatorios y sin anuncios.
- Cero permisos en tiempo de ejecución (selector de fotos solo al seleccionar voluntariamente una imagen).
- Consulte [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md) para más detalles.
