# 💻 Sistema de Gestión de Activos Tecnológicos - UNASAM

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)](https://spring.io/projects/spring-boot)
[![Java 21](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Un robusto sistema web desarrollado para la **Universidad Nacional Santiago Antúnez de Mayolo (UNASAM)**, diseñado para centralizar y optimizar la gestión de inventario tecnológico, incluyendo hardware, software, servidores y mantenimientos.

---

## 🚀 Características Principales

### 📊 Dashboard Inteligente
- Visualización en tiempo real de estadísticas clave.
- Indicadores de estado de equipos y licencias próximas a vencer.

### 🖥️ Gestión de Hardware (Equipos)
- Inventario detallado de computadoras, laptops y periféricos.
- Seguimiento por ubicación física y responsable asignado.

### 📜 Licencias y Aplicativos
- Control de software instalado y gestión de licencias.
- Alertas de expiración para garantizar el cumplimiento legal.

### 🛠️ Mantenimiento Preventivo y Correctivo
- Registro histórico de servicios técnicos realizados.
- Programación de tareas de soporte para prolongar la vida útil de los activos.

### 🗄️ Infraestructura de Servidores
- Administración de activos críticos en centros de datos.
- Detalles técnicos de hardware y servicios alojados.

### 📋 Reportes y Gestión de Datos
- Exportación masiva de datos a formatos **PDF** y **Excel (Apache POI)**.
- Reportes personalizados por ubicación, tipo de activo o proveedor.
- **Importación masiva:** Carga de datos de equipos y activos mediante archivos CSV/Excel para agilizar la puesta en marcha.

### 🔌 Gestión de APIs e Integraciones
- Registro y monitoreo de APIs del sistema.
- Control de integraciones entre diferentes aplicativos y servidores.
- Documentación técnica integrada para desarrolladores.

### 🔐 Seguridad y Auditoría
- Autenticación robusta con **Spring Security** y **JWT**.
- Sistema de auditoría integrado para rastrear cambios sensibles.
- Control de accesos basado en roles (RBAC).

---

## 🛠️ Stack Tecnológico

**Backend:**
- **Framework:** Spring Boot 3.2.5
- **Lenguaje:** Java 21
- **Seguridad:** Spring Security & JSON Web Tokens (JWT)
- **Persistencia:** Spring Data JPA (Hibernate)
- **Base de Datos:** MySQL / PostgreSQL / H2 (testing)

**Frontend:**
- **Motor de Plantillas:** Thymeleaf
- **Estilos:** CSS3, Bootstrap 5
- **Interacción:** JavaScript (Vanilla / jQuery)

**Herramientas y Librerías:**
- **Reportes:** Apache POI (Excel) & OpenPDF (PDF)
- **Utilidades:** Lombok, Jackson
- **Build Tool:** Maven

---

## ⚙️ Configuración e Instalación

### Requisitos Previos
- **JDK 21** o superior.
- **Maven 3.8+**
- **MySQL 8.0**

### Pasos para Ejecutar

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/tu-usuario/sistema-activos.git
   cd sistema-activos
   ```

2. **Configurar la base de datos:**
   - Crea una base de datos llamada `inventario_ogtise` en MySQL.
   - Edita el archivo `src/main/resources/application-dev.properties` con tus credenciales locales.

3. **Compilar el proyecto:**
   ```bash
   mvn clean install
   ```

4. **Ejecutar la aplicación:**
   ```bash
   mvn spring-boot:run
   ```
   La aplicación estará disponible en: `http://localhost:8080`

---

## 📂 Estructura del Proyecto

El proyecto sigue una arquitectura modular basada en paquetes por dominio:

```text
pe.edu.unasam.activos
├── common          # Excepciones, DTOs y utilidades comunes
├── config          # Configuraciones de Spring (Security, JPA)
├── modules         # Módulos de negocio
│   ├── activos     # Gestión general de bienes
│   ├── equipos     # Hardware y dispositivos
│   ├── licencias   # Software y permisos
│   ├── mantenimientos # Historial técnico
│   └── ...         # Otros módulos específicos
└── security        # Lógica de autenticación y JWT
```

---

## 📧 Contacto e Información

**Desarrollado para:** OGTISE - UNASAM
**Autor:** [Tu Nombre/Empresa]
**LinkedIn:** [Tu Perfil]

---
*Este proyecto fue desarrollado como parte de la modernización tecnológica de la UNASAM.*
