# AudioNorte – Gestión de Producción Sonora (EFT DSY1102)

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX 21** y **MySQL 8.0** para gestionar órdenes de **Grabación** y **Mezcla** vinculadas a artistas, siguiendo arquitectura en capas (MVC + DAO + Repository).

## Integrantes
* **Leonor Bugueño** 
* **Antonia Caro** 

## Variantes Asignadas (R1 / I4)
* **R1 (Flujo de estados):** Las órdenes avanzan de forma secuencial (`Pendiente` → `En proceso` → `Finalizada`). Cuando una orden llega a `Finalizada`, queda bloqueada y no se puede editar ni eliminar.
* **I4 (Indicadores en pantalla):** La vista principal mantiene visibles en todo momento la cantidad total de solicitudes y la suma acumulada de sus valores en pesos.

## Organización del Proyecto
```text
Examen-POO/
├── database/
│   ├── mer_audionorte.png          # Diagrama MER normalizado (3FN)
│   └── audionorte_script.sql       # Script de creación de tablas y datos de prueba
├── src/main/
│   ├── java/cl/audionorte/
│   │   ├── App.java                # Punto de entrada JavaFX
│   │   ├── database/               # Conexión centralizada a MySQL (ConexionMySQL)
│   │   ├── model/                  # Clases del dominio (OrdenAudio, Grabacion, Mezcla, Artista)
│   │   ├── dao/                    # Interfaces DAO, consultas MySQL y PersistenciaException
│   │   ├── repository/             # AudioRepository (ObservableList, validaciones y regla R1)
│   │   └── controller/             # Controladores de las vistas FXML
│   └── resources/
│       └── view/                   # Archivos FXML y hoja de estilos CSS
└── pom.xml                         # Dependencias Maven (JavaFX 21 y MySQL Connector)
```

## Cómo ejecutarlo
1. Cargar la base de datos en MySQL 8.0:
   ```bash
   mysql -h 127.0.0.1 -u audionorte -paudionorte < database/audionorte_script.sql
   ```
2. Compilar el proyecto:
   ```bash
   mvn clean compile
   ```
3. Iniciar la aplicación:
   ```bash
   mvn clean javafx:run
   ```
