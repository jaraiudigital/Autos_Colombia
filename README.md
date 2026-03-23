Sistema de Parqueadero de Autos - Colombia

Sistema de gestión de parqueaderos desarrollado en Java utilizando Maven, con base de datos MySQL y una interfaz web construida con HTML, CSS y JavaScript. El proyecto está diseñado para ser ejecutado y gestionado desde IntelliJ IDEA.

📌 Características
Registro de entrada y salida de vehículos
Cálculo automático de tarifas por tiempo
Gestión de cupos disponibles
Administración de usuarios (opcional)
Historial de parqueo
Interfaz web amigable
Conexión a base de datos MySQL
🛠️ Tecnologías utilizadas
Java (JDK 8+)
Maven
MySQL
HTML5
CSS3
JavaScript
IntelliJ IDEA
📂 Estructura del proyecto
parqueadero-autos/
│
├── src/
│   ├── main/
│   │   ├── java/           # Lógica del sistema (controladores, modelos, servicios)
│   │   ├── resources/      # Configuración (application.properties, etc.)
│   │   └── webapp/         # Archivos web (HTML, CSS, JS)
│
├── pom.xml                 # Configuración de Maven
├── README.md
⚙️ Requisitos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

Java JDK 8 o superior
Maven
MySQL Server
IntelliJ IDEA
🧩 Configuración de la base de datos
Crear la base de datos en MySQL:
CREATE DATABASE parqueadero;
Importar el archivo SQL (si existe) o crear las tablas necesarias:
USE parqueadero;

CREATE TABLE vehiculos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(10) NOT NULL,
    tipo VARCHAR(20),
    hora_entrada DATETIME,
    hora_salida DATETIME,
    valor DOUBLE
);
Configurar la conexión en el archivo:
src/main/resources/application.properties

Ejemplo:

db.url=jdbc:mysql://localhost:3306/parqueadero
db.user=root
db.password=tu_password
▶️ Ejecución del proyecto
Desde IntelliJ IDEA:
Abrir el proyecto
Esperar a que Maven descargue las dependencias
Ejecutar la clase principal (Main.java o servidor)
Desde terminal:
mvn clean install
mvn exec:java
🌐 Acceso a la aplicación


http://localhost:8080
💡 Funcionalidades principales
🚘 Registrar ingreso de vehículo
🕒 Registrar salida y calcular costo
📊 Visualizar historial
📍 Control de espacios disponibles
