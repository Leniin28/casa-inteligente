# Mejlora de Estimación de Dispositivos Activos y Alertas

## Resumen del Problema y Objetivos
Mejorar la interfaz de usuario (UI) y la experiencia de usuario (UX) en las pantallas de **Dispositivos** (`feature/devices`) y **Alertas** (`feature/alerts`), incorporando mejoras visuales (colores por severidad, estados, iconos, resumen superior) y filtros/acciones sin romper la arquitectura existente.

## User Review Required

> [!IMPORTANT]
> Estas mejoras mantendrán la compatibilidad con el diseño en Jetpack Compose y Material 3, asegurando que funcione tanto en modo Demo como en modo API real.

## Open Questions
- Ninguna pregunta pendiente. Las mejoras se centran en enriquecer la presentación visual y añadir filtros/resúmenes intuitivos.

## Proposed Changes

### Dispositivos (`feature/devices/`)
- #### [MODIFY] [DeviceItem.kt](file:///C:/Users/Edgar Solis/Documents/casa-inteligente/app/src/main/java/com/ecore/demo2/feature/devices/components/DeviceItem.kt)
  - Añadir indicadores visuales según el estado (`ACTIVE`, `PROBABLY_ACTIVE`, `INACTIVE`) con colores distintivos.
  - Mostrar la confianza con formato visual o porcentaje mejorado.
  - Mejorar la estructura de la tarjeta (`SectionCard`).
- #### [MODIFY] [DevicesScreen.kt](file:///C:/Users/Edgar Solis/Documents/casa-inteligente/app/src/main/java/com/ecore/demo2/feature/devices/DevicesScreen.kt)
  - Añadir un encabezado de resumen (KPI Header) que muestre el total de dispositivos activos y la potencia estimada total.
  - Añadir filtros rápidos (opcional: Todos, Activos, Inactivos).

### Alertas (`feature/alerts/`)
- #### [MODIFY] [AlertItem.kt](file:///C:/Users/Edgar Solis/Documents/casa-inteligente/app/src/main/java/com/ecore/demo2/feature/alerts/components/AlertItem.kt)
  - Diferenciar visualmente la severidad (`CRITICAL`, `WARNING`, `INFO`) mediante colores de contenedor y acentos (rojo, naranja, primario).
  - Añadir indicador visual de leída vs. no leída.
- #### [MODIFY] [AlertsScreen.kt](file:///C:/Users/Edgar Solis/Documents/casa-inteligente/app/src/main/java/com/ecore/demo2/feature/alerts/AlertsScreen.kt)
  - Añadir un botón o chip para filtrar alertas ("Todas" vs "Sin leer").
  - Mostrar contador de alertas sin leer de forma más destacada.

## Verification Plan

### Automated Tests
- Ejecutar pruebas de arquitectura y unitarias existentes:
  ```powershell
  .\gradlew.bat :app:testDebugUnitTest
  ```

### Manual Verification
- Comprobar las previews en Android Studio (`DevicesScreenPreview`, `AlertsScreenPreview`).
- Ejecutar la app en el emulador y verificar el comportamiento de ambas pantallas en Modo Demo.
