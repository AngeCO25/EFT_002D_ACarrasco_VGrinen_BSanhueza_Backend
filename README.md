# CompraSegura — Backend

Examen Final Transversal — Desarrollo Fullstack II (DSY1104), sección 002D, Duoc UC.
Equipo: Angela Carrasco, Benjamín Sanhueza, Vicente Grinen.

## Tecnologías
- Java 17 + Spring Boot 3.3.5
- MySQL
- JWT para autenticación
- Maven

## Estructura
El proyecto tiene dos módulos:

- **API principal** (puerto 8081): contiene la lógica de negocio y se conecta a la base de datos.
- **Gateway** (puerto 8080, módulo `gateway/`): es la única puerta de entrada para el frontend. Traduce rutas públicas (sinónimos) hacia las rutas reales del API, por ejemplo:
  - `/api/panel/usuarios` → `/api/admin/usuarios`
  - `/api/informes/ventas` → `/api/reportes/ventas`
  - `/api/soporte/devoluciones` → `/api/devoluciones`

## Funcionalidades principales
- Autenticación con JWT y roles (ADMINISTRADOR, VENDEDOR, CLIENTE)
- CRUD de productos
- CRUD de usuarios del sistema (solo administrador)
- Reporte de ventas por rango de fechas
- Gestión de devoluciones (solicitar, listar, aprobar, rechazar, cancelar)
- Documentación de endpoints con Swagger: `/swagger-ui/index.html`

## Cómo ejecutar
1. Tener MySQL corriendo (por ejemplo con XAMPP).
2. Configurar variables de entorno antes de iniciar el API principal:
   - `ADMIN_EMAIL`
   - `ADMIN_PASSWORD`
   - `JWT_SECRET`
3. Ejecutar el API principal (puerto 8081).
4. Ejecutar el gateway (puerto 8080):
