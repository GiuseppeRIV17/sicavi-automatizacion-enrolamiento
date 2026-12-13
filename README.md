# SICAVI — Automatización de Enrolamiento Nacional (37 OOAD)

Aplicación web empresarial desarrollada en **Java 21 (Jakarta Servlets, JSP, JDBC)** y **MySQL** para automatizar la recepción, validación, normalización y consolidación de solicitudes de enrolamiento de Nuevo Ingreso para las 37 Órganos de Operación Administrativa Desconcentrada (OOAD) del IMSS en la plataforma de capacitación SICAVI (Moodle).

## Arquitectura y Decisiones Técnicas

El sistema sigue un patrón **MVC en capas con acceso a datos mediante DAO y JDBC puro**, empaquetado como archivo `.war` estándar para despliegue ligero sobre servidores **Apache Tomcat 10+**:

* **Capa de Presentación (`src/main/webapp/vistas/`):** Vistas dinámicas en JSP con control de sesiones (`HttpSession`) y separación estricta de interfaces por rol (Administrador Central vs. 36 unidades regionales OOAD).
* **Capa de Control (`com.sicavi.servlet`):** Servlets (`LoginServlet`, `UploadServlet`, `DownloadServlet`, `CorteAdminServlet`) encargados del enrutamiento HTTP, validación de parámetros y control de acceso.
* **Capa de Servicio (`com.sicavi.servicio`):** Procesamiento y validación de archivos Excel (`.xlsx`) mediante **Apache POI**, normalización de matrículas y dominios institucionales, y generación de lotes de salida para carga masiva en Moodle e invitaciones.
* **Capa de Persistencia (`com.sicavi.dao` y `com.sicavi.conexion`):** Implementación manual del patrón DAO con `PreparedStatement` para prevenir inyección SQL y gestión de credenciales mediante variables de entorno (`MYSQL_SICAVI_PASS`).

## Stack Tecnológico

* **Lenguaje:** Java 21 (OpenJDK)
* **Web / Servidor:** Jakarta Servlet API 6.0, JSP, Apache Tomcat 10 (Cargo Maven Plugin)
* **Base de Datos:** MySQL 8+ (`SicaviEnrolamiento`)
* **Procesamiento de Archivos:** Apache POI (`poi-ooxml` 5.2.5)
* **Gestión de Dependencias:** Apache Maven 3.10

## Ejecución Local

1. Crear la base de datos `SicaviEnrolamiento` en MySQL con el catálogo de las 37 dependencias y roles.
2. Definir la variable de entorno con la contraseña de MySQL en la terminal:

"powershell"

$env:MYSQL_SICAVI_PASS="tu_password_mysql"
$env:MYSQL_SICAVI_PASS="tu_password_mysql"

PowerShell
mvn clean package cargo:run

Acceder desde el navegador a http://localhost:8080/sicavi_automatizacion_v1/vistas/login.jsp 
