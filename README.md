<div align="center">
  <img src="src/main/resources/static/images/unasam_nombre.webp" alt="UNASAM Banner" width="600">
  
  # � Sistema de Gestión de Activos Tecnológicos
  ### UNASAM - Oficina de Gestión de Tecnologías de Información, Sistemas y Estadística (OGTISE)
  
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
  [![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
  [![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
  [![JWT](https://img.shields.io/badge/JWT-Protected-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
  [![State](https://img.shields.io/badge/Estado-Producción-success?style=for-the-badge)]()

  **Una solución empresarial robusta para el control total del ciclo de vida de los activos tecnológicos de la Universidad Nacional Santiago Antúnez de Mayolo.**
</div>

---

## 🎨 Interfaz Moderna y Adaptativa

El sistema ofrece una experiencia de usuario premium, permitiendo alternar entre temas para máxima comodidad según el entorno de trabajo.

<div align="center">
  <h3>🌓 Visualización de Temas</h3>
  
  <table width="100%">
    <tr>
      <td width="50%" align="center"><b>☀️ Modo Claro (Panel)</b></td>
      <td width="50%" align="center"><b>🌙 Modo Oscuro (Panel)</b></td>
    </tr>
    <tr>
      <td><img src="src/main/resources/static/images/sistema/panel_claro.png" width="100%" alt="Panel Claro" style="border-radius: 10px; border: 1px solid #ddd;"></td>
      <td><img src="src/main/resources/static/images/sistema/panel_oscuro.png" width="100%" alt="Panel Oscuro" style="border-radius: 10px; border: 1px solid #333;"></td>
    </tr>
    <tr>
      <td align="center"><b>☀️ Modo Claro (Acceso)</b></td>
      <td align="center"><b>🌙 Modo Oscuro (Acceso)</b></td>
    </tr>
    <tr>
      <td><img src="src/main/resources/static/images/sistema/login_claro.png" width="100%" alt="Login Claro" style="border-radius: 10px; border: 1px solid #ddd;"></td>
      <td><img src="src/main/resources/static/images/sistema/login_oscuro.png" width="100%" alt="Login Oscuro" style="border-radius: 10px; border: 1px solid #333;"></td>
    </tr>
  </table>
</div>

---

## � Ecosistema de Módulos

El sistema está diseñado modularmente para cubrir cada aspecto de la gestión tecnológica universitaria:

| Módulo | Descripción |
| :--- | :--- |
| �️ **Equipos** | Gestión integral de hardware (PCs, Laptops, Monitores) con especificaciones técnicas detalladas. |
| 📜 **Licencias** | Control de software, claves de activación y alertas automáticas de vencimiento. |
| 🌐 **Servidores** | Administración de infraestructura crítica, mapeo de IPs y roles de servicios. |
| 🛠️ **Mantenimientos** | Programación de soporte preventivo y correctivo con historial técnico por activo. |
| 🧑‍💻 **Personas** | Registro de técnicos, responsables y asignación de activos por cargo. |
| 📍 **Ubicaciones** | Jerarquía organizacional de oficinas, pabellones y laboratorios dentro de la UNASAM. |
| 📊 **Dashboard** | Analítica en tiempo real, estadísticas de activos y estado de la infraestructura. |
| 📑 **Reporte Center** | Generación profesional de inventarios en formato **PDF** y **Excel (Apache POI)**. |
| � **Stock & Activos** | Control detallado de almacén, suministros y repuestos tecnológicos. |
| 🔌 **API & Sistemas** | Gestión de integraciones externas y monitoreo de aplicativos institucionales. |
| 🛡️ **Seguridad/Cuentas** | Control de acceso basado en roles (RBAC) y auditoría inmutable de acciones. |

---

## 🛠️ Stack Tecnológico de Alto Rendimiento

- **Backend:** `Spring Boot 3.2.5` & `Java 21` (Optimizado para hilos virtuales).
- **Frontend:** `Thymeleaf` motor de plantillas, `Bootstrap 5` con personalización avanzada, `DataTables.js`.
- **Seguridad:** `Spring Security` + `JWT` para acceso seguro a recursos y APIs.
- **Base de Datos:** `MySQL 8.0` / Soporte para `PostgreSQL`.
- **Reportes:** `Apache POI` (Excel) & `OpenPDF` / `iText` (PDF de alta calidad).
- **Desarrollo:** `Lombok`, `MapStruct`, `Validaciones Hibernante`.

---

## 🏗️ Arquitectura del Sistema

El proyecto sigue una estructura organizacional limpia y modular, facilitando el mantenimiento y la escalabilidad:

```bash
pe.edu.unasam.activos
├── 📂 modules         # Lógica de negocio segmentada por dominio
├── 📂 security        # Infraestructura de seguridad y JWT
├── 📂 config          # Configuraciones globales (Web, JPA, Security)
├── 📂 common          # Excepciones, DTOs y utilidades compartidas
└── 📂 initialization  # Semillas de datos y configuración inicial
```

---

## 🚀 Instalación y Despliegue

### Requisitos Previos
* **Java JDK 21** o superior.
* **MySQL 8.0**.
* **Maven 3.x**.

### Pasos
1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/usuario/sistema-activos.git
   ```
2. **Configurar la base de datos:**
   Crear una base de datos llamada `inventario_ogtise` en MySQL.
3. **Instalar dependencias:**
   ```bash
   mvn clean install
   ```
4. **Ejecutar la aplicación:**
   ```bash
   mvn spring-boot:run
   ```

---

<div align="center">
  <img src="src/main/resources/static/images/unasam.png" width="100" alt="UNASAM Logo">
  <br>
  <b>Universidad Nacional Santiago Antúnez de Mayolo</b><br>
  <sub>Impulsando la transformación digital en la educación pública</sub>
</div>
