# AudioNorte – Gestión de Producción Sonora (EFT DSY1102)

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX 21** y **MySQL 8.0** para gestionar órdenes de **Grabación** y **Mezcla** vinculadas a artistas, implementada bajo arquitectura en capas (**MVC + DAO + Repository**).

## Integrantes
- **Leonor Bugueño**
- **Antonia Caro**

## Variantes Asignadas (R1 / I4)
- **R1 (Flujo de estados):** Las órdenes avanzan de forma secuencial (`Pendiente` → `En proceso` → `Finalizada`). Cuando una orden alcanza el estado `Finalizada`, queda bloqueada y no puede editarse ni eliminarse.
- **I4 (Indicadores en pantalla):** La vista principal mantiene visibles en todo momento la cantidad total de solicitudes registradas y la suma acumulada de sus valores en pesos.

## Organización del Proyecto
```text
Examen-POO/
├── database/
│   ├── mer_audionorte.png               # Diagrama MER normalizado (3FN)
│   └── audionorte_script.sql            # Script DDL (tablas, PK, FK, CHECK) y datos iniciales
├── src/main/
│   ├── java/cl/audionorte/
│   │   ├── App.java                     # Punto de entrada JavaFX
│   │   ├── database/
│   │   │   └── ConexionMySQL.java       # Conexión JDBC centralizada a MySQL
│   │   ├── model/                       # OrdenAudio, Grabacion, Mezcla, Artista, EstadoOrden y Resumible
│   │   ├── dao/                         # Interfaces DAO, implementaciones MySQL y PersistenciaException
│   │   ├── repository/
│   │   │   └── AudioRepository.java     # Lógica de negocio, ObservableList, validaciones y regla R1
│   │   └── controller/
│   │       ├── MainController.java      # Vista principal, búsqueda en vivo y totales (I4)
│   │       └── FormOrdenController.java # Formulario de creación y edición de órdenes
│   └── resources/
│       ├── fxml/
│       │   ├── MainView.fxml            # Interfaz principal
│       │   └── FormOrdenView.fxml       # Ventana modal de creación/edición
│       └── css/
│           └── audionorte.css           # Hoja de estilos de la aplicación
└── pom.xml                              # Dependencias Maven (JavaFX 21 y MySQL Connector/J)
