# Usuarios y críticas

Microservicio REST de Spring Boot para el trabajo final. Usa MySQL en producción y se comunica por HTTP con el microservicio de películas.

## Arranque local

1. Ejecuta [database/schema.sql](database/schema.sql) en MySQL. Crea la base `usuarios_db`, las tablas y los dos roles.
2. Configura `DB_USER` y `DB_PASSWORD`. Si MySQL está en otra dirección, configura `USUARIOS_DB_URL` con la URL JDBC. Arranca `peliculas-backend` en el puerto 8080 o fija `PELICULAS_BASE_URL` a la URL base de su API.
3. Para crear el primer administrador, configura `USUARIOS_ADMIN_USERNAME`, `USUARIOS_ADMIN_EMAIL` y `USUARIOS_ADMIN_PASSWORD` antes de arrancar. La contraseña debe tener al menos ocho caracteres y ocupar como máximo 72 bytes en UTF-8. El arranque conserva un administrador activo ya creado con ese nombre. Una cuenta ordinaria con el mismo nombre o correo impide el alta y debe resolverse antes de arrancar. Tras la creación puedes retirar las tres variables de provisión.
4. Ejecuta `./mvnw spring-boot:run`. La API escucha en `http://localhost:8081`.

## Operaciones REST

| Método y ruta | Acceso y operación |
| --- | --- |
| `POST /api/usuarios/registro` | Público. Registra una cuenta de usuario. |
| `GET /api/usuarios/sesion` | Autenticado. Devuelve los datos de la cuenta actual. |
| `GET /api/usuarios`, `GET /api/usuarios/{id}` | Administrador. Lista o consulta usuarios. |
| `POST /api/usuarios`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}` | Administrador. Crea, modifica o desactiva una cuenta. La baja conserva las críticas. |
| `POST /api/criticas` | Autenticado. Publica una crítica tras comprobar que existe la película. |
| `GET /api/criticas/pelicula/{id}`, `GET /api/criticas/nota-media/{id}` | Autenticado. Lista las críticas o devuelve la media y el total. |
| `GET /api/criticas/mis-criticas` | Autenticado. Lista las críticas de la cuenta actual. |
| `GET /api/criticas`, `DELETE /api/criticas/{id}` | Administrador. Lista todas las críticas o elimina una. |

En Postman, usa **Basic Auth** para las rutas protegidas. Para el alta, la edición y la baja administrativas de usuarios, solicita primero `GET /api/usuarios/csrf` con las credenciales de administrador. Mantén la cookie de esa respuesta y envía el valor de `token` en la cabecera indicada por `headerName`.

Un registro recibe `username`, `nombre`, `email` y `password`. Una crítica recibe, por ejemplo, `{"peliculaId": 1, "valoracion": "Buen reparto", "nota": 8}`. Usa el ID de una película real. Comprueba los estados `201` al publicar, `400` para una nota fuera del rango o un ID no positivo, `404` para una película inexistente, `409` para una crítica repetida y `503` si el catálogo no responde.

Ejecuta `./mvnw verify` para probar la provisión del administrador, el rechazo de una película inexistente y el cálculo de la media. Estas pruebas usan H2 y simulan el catálogo.
