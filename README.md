# Moto Pilot 

**Moto Pilot** es una aplicación Android moderna diseñada específicamente para conductores de mototaxis y servicios de transporte ligero. Permite gestionar de manera eficiente los ingresos diarios, controlar los gastos operativos y visualizar estadísticas de rendimiento en tiempo real.

##  Características Principales

*   **Gestión de Ingresos:** Registra cada carrera detallando origen, destino, precio y método de pago (Efectivo o Yape/Plin).
*   **Control de Gastos:** Clasifica tus gastos en categorías como Gasolina, Mantenimiento, Comida y Hogar.
*   **Panel de Control (Home):** 
    *   Visualización de meta diaria con barra de progreso.
    *   Resumen rápido de ganancias y balance del día.
    *   Mini gráfico comparativo de ingresos vs gastos.
*   **Historial y Reportes:** Filtra tus actividades por Hoy, Ayer, Semana o Mes para un análisis detallado de tu rentabilidad.
*   **Sincronización en la Nube:** Gracias a la integración con **Firebase Firestore**, tus datos siempre están respaldados. Si cambias de celular, solo inicia sesión y recupera toda tu información.
*   **Autenticación Segura:** Inicio de sesión y registro mediante Correo/Contraseña o **Google Sign-In**.
*   **Modo Offline:** La app utiliza **Room Database** para funcionar sin internet y sincronizar los datos automáticamente cuando recuperes la señal.

##  Tecnologías Utilizadas

*   **Lenguaje:** Kotlin
*   **Interfaz de Usuario:** Jetpack Compose (Material 3)
*   **Arquitectura:** MVVM (Model-View-ViewModel)
*   **Base de Datos Local:** Room Persistence Library
*   **Backend & Nube:** Firebase Authentication & Cloud Firestore
*   **Inyección de Dependencias:** Manual (Repository Pattern)
*   **Navegación:** Compose Navigation

##  Estructura del Proyecto

*   `ui/screen/`: Contiene las pantallas de la aplicación (Home, Login, Historial, etc.).
*   `ui/viewmodel/`: Lógica de negocio y gestión de estado de la interfaz.
*   `data/entity/`: Definición de las tablas de la base de datos (Carreras, Gastos, Usuarios).
*   `data/dao/`: Interfaces de acceso a datos para Room.
*   `data/auth/`: Gestor de autenticación con Firebase.
*   `repository/`: Punto único de acceso a datos (Local + Nube).

## Seguridad y Privacidad

Moto Pilot implementa reglas de seguridad de nivel de producción en Firebase, garantizando que cada piloto tenga acceso **únicamente a sus propios datos** mediante su identificador único (UID).

---
Desarrollado con  para los pilotos que mueven la ciudad.
