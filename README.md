<div align="center">
  <img src="src/main/resources/static/images/banner.png" alt="Sistema de Activos Banner" width="100%">

  # 💎 Enterprise Asset Management System (EAMS)
  
  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
  [![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
  [![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
  [![JWT](https://img.shields.io/badge/JWT-Protected-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
  [![UI/UX](https://img.shields.io/badge/UI/UX-Premium-FF69B4?style=for-the-badge&logo=figma&logoColor=white)]()

  **Una infraestructura digital de alto impacto diseñada para la gestión total de activos tecnológicos.**
  *Escalable, seguro y visualmente impresionante.*

</div>

---

## 🎨 Experiencia de Usuario Pro (Light & Dark Mode)

El sistema cuenta con una interfaz moderna que se adapta a las preferencias del usuario, garantizando legibilidad y profesionalismo en cualquier entorno.

<table width="100%">
  <tr>
    <td width="50%" align="center"><b>🌙 Modo Oscuro (Login)</b></td>
    <td width="50%" align="center"><b>☀️ Modo Claro (Login)</b></td>
  </tr>
  <tr>
    <td><img src="src/main/resources/static/images/sistema/login_oscuro.png" width="100%"></td>
    <td><img src="src/main/resources/static/images/sistema/login_claro.png" width="100%"></td>
  </tr>
  <tr>
    <td align="center"><b>🌙 Modo Oscuro (Panel Principal)</b></td>
    <td align="center"><b>☀️ Modo Claro (Panel Principal)</b></td>
  </tr>
  <tr>
    <td><img src="src/main/resources/static/images/sistema/panel_oscuro.png" width="100%"></td>
    <td><img src="src/main/resources/static/images/sistema/panel_claro.png" width="100%"></td>
  </tr>
</table>

---

## 🚀 Potencia por Módulos

El sistema no es solo un inventario; es un ecosistema completo de gestión.

### 🛡 Core & Seguridad
- **RBAC Engine:** Control de acceso granular basado en roles y permisos dinámicos.
- **JWT Auth:** Autenticación de doble capa para Web y API.
- **Audit Logs:** Registro inmutable de cada acción realizada en el sistema.

### 🖥 Gestión de Infraestructura
- 📦 **Equipos:** Control detallado de hardware, marcas y modelos con especificaciones técnicas a medida.
- 📜 **Licencias:** Sistema de alertas para vencimientos y gestión de asignaciones.
- 🌐 **Servidores:** Administración de recursos críticos, IPs y roles de servidor.
- 🔌 **API Portal:** Gestión y monitoreo de integraciones y servicios externos.

### � Operatividad y Soporte
- 🛠 **Mantenimientos:** Programación de soporte técnico preventivo y correctivo con historial técnico.
- 🧑 **Gestión de Personas:** Control de responsables, técnicos y cargos organizacionales.
- 📍 **Ubicaciones:** Mapeo jerárquico de oficinas, departamentos y orígenes de activos.

### 📊 Inteligencia y Datos
- 📑 **Reporte Center:** Exportación profesional a **PDF** y **Excel (Apache POI)**.
- 📥 **Smart Import:** Carga masiva distribuida para equipos y licencias.

---

## 🛠 Stack Tecnológico de Vanguardia

- **Backend:** Spring Boot 3 + Java 21 (Virtual Threads ready).
- **Persistencia:** Spring Data JPA + Hibernate (MySQL / PostgreSQL).
- **Seguridad:** Spring Security + JWT + BCrypt.
- **Frontend:** Thymeleaf + Bootstrap 5 (Custom CSS) + DataTables.
- **Integración:** Apache POI (Excel) & OpenPDF (PDF).

---

## 📂 Arquitectura Limpia

```bash
pe.edu.unasam.activos
├── � modules        # Dominios de negocio independientes (Modular)
├── � security       # Seguridad y manejo de tokens
├── �️ common         # Utilidades y excepciones globales
└── ⚙️ config         # Configuraciones de bajo nivel
```

---

## 🏁 Inicio Rápido

1. **JDK 21** + **MySQL 8**.
2. Crear DB `inventario_ogtise`.
3. Ejecutar:
   ```bash
   .\mvnw clean install
   .\mvnw spring-boot:run
   ```

---

<div align="center">
  <sub>Desarrollado para la excelencia en <b>OGTISE - UNASAM</b></sub><br>
  <img src="src/main/resources/static/images/unasam.png" width="80" alt="UNASAM Logo">
</div>
