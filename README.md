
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
- Inicio y cierre de sesión.
- Acceso protegido mediante autenticación.
- Registro de citas.
- Consulta de citas.
- Edición de citas existentes.
- Eliminación de citas.
- Almacenamiento de usuarios y citas en PostgreSQL.
- Protección de contraseñas con BCrypt.

## Requisitos
- Java 21
- PostgreSQL
- Git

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