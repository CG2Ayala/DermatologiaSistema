
# Sistema de Gestión de Citas Dermatológicas

Aplicación web desarrollada con Spring Boot para administrar las citas de una clínica dermatológica.

## Tecnologías
- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- PostgreSQL
- Spring Data JPA
- Spring Security
- BCrypt
- Maven

## Funcionalidades
- Inicio y cierre de sesión con Spring Security (contraseñas con BCrypt).
- **Administración de pacientes** (CRUD) con validación en back-end:
  - Cédula ecuatoriana (10 dígitos, provincia, dígito verificador módulo 10).
  - Cédula única, teléfono y correo válidos.
- **Gestión de citas** (CRUD) con relaciones entre tablas:
  - Paciente seleccionado desde un dropdown.
  - Dropdown dependiente Especialidad → Doctor (carga por `fetch` a `/api/especialidades/{id}/doctores`).
- Datos de ejemplo de especialidades y doctores al primer arranque.

## Modelo de datos
- `pacientes` (id, nombre, cedula UNIQUE, telefono, correo)
- `especialidades` (id, nombre)
- `doctores` (id, nombre, especialidad_id → especialidades)
- `citas` (id, paciente_id → pacientes, doctor_id → doctores, servicio, fecha, hora, estado)
- `usuarios` (id, username, password, rol)

## Demo
- Video: https://www.loom.com/share/d8537530fc5c4b209a416d0ce024dda6
- Aplicación desplegada: https://github.com/CG2Ayala/DermatologiaSistema

## Autor
Gabriel Gonzalez

## Instalación
1. Clonar el repositorio.
2. Crear en PostgreSQL una base de datos llamada `citas_dermatologicas`.
3. Copiar `src/main/resources/application-example.properties` como `application.properties`.
4. Configurar las credenciales locales de PostgreSQL.
5. Ejecutar la aplicación desde la raíz del proyecto:

   Windows:
   `.\mvnw.cmd spring-boot:run`

6. Abrir `http://localhost:8080`.

## Usuario inicial
El proyecto crea un usuario administrador inicial al arrancar por primera vez.

Usuario: `admin`

Contraseña inicial: `Clinica2026!`

Cambiar esta contraseña antes de cualquier uso real. La cuenta inicial se crea solamente si el usuario no existe.

- **Calificación del servicio:** cada cita atendida genera un enlace único y público para que el paciente la califique de 1 a 5 estrellas con un comentario. El admin ve el puntaje promedio por doctor y por servicio en los reportes.