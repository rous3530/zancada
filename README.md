# Zancada — Aplicación Móvil de Seguimiento de Actividad Física

**Zancada** es una plataforma integral móvil y backend diseñada para incentivar y monitorear la actividad física diaria (caminatas y carreras) mediante rastreo por GPS en tiempo real, cumplimiento de misiones y sincronización híbrida (*offline-first*) con la nube.

---

## Integrantes del Equipo

| Nombre Completo |
| :--- |
| `Flores Miranda José Eduardo` |
| `Valentin Ortiz Oswaldo` |
| `Pantaleón Ávila Josué Salvador` |

---

## Problemática y Objetivo

* **Problemática:** Muchas aplicaciones de monitoreo deportivo pierden el registro de los entrenamientos cuando el usuario se queda sin conexión a internet en exteriores o carecen de dinámicas de progreso que fomenten la constancia.
* **Objetivo:** Desarrollar una aplicación móvil nativa en Android con arquitectura *offline-first* conectada a una API REST en Spring Boot, capaz de registrar distancias y tiempos reales mediante GPS, gestionar misiones personalizadas y sincronizar automáticamente los recorridos con una base de datos centralizada en MySQL.

---

## Arquitectura y Componentes Utilizados

El repositorio está organizado en dos módulos principales:

### 1. Aplicación Móvil (`/android`)
* **Lenguaje y UI:** Kotlin con Jetpack Compose (Material 3) y navegación inferior.
* **Arquitectura:** MVVM (*Model-View-ViewModel*) con patrón Repositorio y flujo reactivo mediante `StateFlow` y Corrutinas.
* **Sensores:** Sensor de ubicación (**GPS / FusedLocationProvider**) para el cálculo de distancia recorrida en kilómetros y tiempo de actividad.
* **Persistencia Local (*Offline-First*):** Base de datos SQLite mediante **Room** (`UsuarioEntity`, `RecorridoEntity`, `MisionEntity`) que almacena los recorridos localmente y los marca como pendientes (`sincronizado = false`) hasta sincronizarlos con el servidor.
* **Consumo de API:** **Retrofit 2** + **OkHttp** + **Gson** apuntando a `http://127.0.0.1:8080/` para conexión universal mediante puente USB (`adb reverse`), evitando depender de cambios de red Wi-Fi o direcciones IP dinámicas.

### 2. Servidor API REST (`/backend`)
* **Framework:** Java 21 con **Spring Boot** (Spring Web, Spring Data JPA).
* **Base de Datos:** **MySQL** (`zancada_db`) con mapeo objeto-relacional (Hibernate/JPA).
* **Controladores principales:** `AuthController`, `UsuarioController`, `RecorridoController` y `MisionController`.
