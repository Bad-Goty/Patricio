# Proyecto Patricio 🚗🅿️

Sistema inteligente de control de acceso y gestión de estacionamientos desarrollado en Android con **Jetpack Compose**.

## 🚀 Características
- **Escaneo de Hardware:** Integración con SDK de Datalogic para lectura de códigos de barras.
- **Navegación Segura:** Uso de `Navigation Compose` con serialización.
- **Arquitectura Moderna:** Implementación de `ViewModel`, `StateFlow` y `SharedFlow` para manejo de eventos.
- **Interfaz UI/UX:** Diseño tecnológico con animaciones de escaneo láser.

## 🛠️ Tecnologías Usadas
- **Kotlin**
- **Jetpack Compose**
- **Kotlinx Serialization**
- **Datalogic Android SDK**

## 📂 Estructura del Proyecto
- `presentation/screens`: Pantallas principales de la interfaz.
- `presentation/viewmodels`: Lógica de negocio y manejo de estado.
- `presentation/navigation`: Configuración del flujo de la app.
- `models`: Clases de datos (Boleto, etc).

## 📝 Notas de Desarrollo
- El escáner utiliza `SharedFlow` para evitar navegaciones duplicadas al regresar de la pantalla de detalles.
- Los folios se validan eliminando espacios en blanco (`trim()`) para evitar errores de lectura.

---
Desarrollado por [Leonardo Rodriguez Osorio]
