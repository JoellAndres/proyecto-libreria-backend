# BiblioTech — Backend

Backend de **BiblioTech**, un proyecto personal y académico para la administración de una biblioteca.

Permite gestionar el catálogo de libros (autores, categorías y ejemplares físicos), controlar préstamos y devoluciones, y diferenciar permisos mediante Auth0: los usuarios comunes pueden consultar el catálogo y sus propios préstamos, mientras que los administradores gestionan todo el sistema.

## Tecnologías utilizadas

- **Java 21** y **Spring Boot 4** (API REST y seguridad)
- **Spring Data JPA / Hibernate** con **MariaDB / MySQL**
- **Auth0** con tokens JWT para autenticación y roles (`admin:access`)
- **Lombok** y **Maven**

## Arquitectura

El proyecto sigue una **arquitectura en capas** simple para mantener separadas las responsabilidades:

- **`Controller`**: recibe las peticiones del frontend y maneja las respuestas y errores.
- **`Service`**: contiene las reglas de negocio (disponibilidad de ejemplares, préstamos, morosidad y búsquedas).
- **`Repository`**: gestiona el acceso a la base de datos con Spring Data JPA.
- **`Entity` y `DTO`**: separan el modelo de base de datos de los datos que se envían y reciben en la API.
- **`config`**: configura la seguridad, CORS y la lectura de permisos desde Auth0.

## Cómo ejecutarlo localmente

1. Tener **Java 21** y **MariaDB / MySQL** corriendo con la base `sistema_biblioteca` creada.
2. Configurar las credenciales y Auth0 en `src/main/resources/application.properties`.
3. Ejecutar:

```bash
./mvnw spring-boot:run
```

El servidor corre en `http://localhost:8080`.
