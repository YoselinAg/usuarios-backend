# Usuarios y críticas

Microservicio REST del trabajo final de Frameworks Backend y Microservicios. Gestiona cuentas de usuario, permisos de administrador y críticas de películas. Usa Spring Boot, Spring Security, JPA y MySQL. Antes de guardar una crítica, consulta por HTTP si la película existe en `peliculas-backend`.

## Arranque local

Necesitas un JDK 17 o posterior, MySQL en ejecución y acceso al backend de películas para publicar críticas. Ejecuta los comandos desde la raíz de este proyecto.

1. Crea la base de datos, las tablas y los roles con [database/schema.sql](database/schema.sql). Usa una cuenta de MySQL con permisos para crear el esquema.

   ```bash
   mysql -h 127.0.0.1 -P 3306 -u TU_USUARIO -p < database/schema.sql
   ```

   Si instalaste MySQL en macOS y `mysql` no está en el PATH, prueba con `/usr/local/mysql/bin/mysql`.

2. Configura las credenciales de MySQL en la terminal desde la que arrancarás el servicio. Este ejemplo usa zsh y oculta la contraseña al escribirla.

   ```zsh
   export DB_USER=TU_USUARIO
   read -rs 'DB_PASSWORD?Contraseña de MySQL: '
   echo
   export DB_PASSWORD
   ```

3. En el primer arranque, configura el administrador inicial. Su contraseña debe tener al menos ocho caracteres y ocupar como máximo 72 bytes en UTF-8.

   ```zsh
   export USUARIOS_ADMIN_USERNAME=admin.demo
   export USUARIOS_ADMIN_EMAIL=admin.demo@example.test
   read -rs 'USUARIOS_ADMIN_PASSWORD?Contraseña del administrador: '
   echo
   export USUARIOS_ADMIN_PASSWORD
   ```

   Si ya existe un administrador activo con ese nombre, el servicio conserva su cuenta y su contraseña. Si el nombre o correo pertenece a una cuenta ordinaria, usa otros datos para el alta inicial. Tras crear el administrador, puedes retirar las tres variables de alta inicial.

4. Arranca Eureka en el puerto `8761` y `peliculas-backend` en el puerto `8080`. Después, desde esta terminal, arranca usuarios.

   ```bash
   ./mvnw spring-boot:run
   ```

   La API de usuarios escucha en `http://localhost:8081`. Si cambias la ubicación de MySQL o del catálogo, exporta la variable correspondiente antes de arrancar.

   | Variable | Valor predeterminado |
   | --- | --- |
   | `USUARIOS_DB_URL` | `jdbc:mysql://localhost:3306/usuarios_db` |
   | `PELICULAS_BASE_URL` | `http://localhost:8080` |
   | `EUREKA_URL` | `http://localhost:8761/eureka/` |

   En el panel de Eureka, comprueba que `USUARIOS-BACKEND` figura con estado `UP`.

   Si Hibernate indica que no puede determinar el dialecto JDBC, comprueba que MySQL escucha en el puerto configurado y que puedes conectarte a `usuarios_db` con las credenciales de la aplicación. Hibernate valida las tablas al arrancar.

## Operaciones REST

| Método y ruta | Acceso | Operación |
| --- | --- | --- |
| `POST /api/usuarios/registro` | Público | Registrar una cuenta de usuario. |
| `GET /api/usuarios/sesion` | Autenticado | Consultar la cuenta actual. |
| `GET /api/usuarios` | Administrador | Listar usuarios. |
| `GET /api/usuarios/{id}` | Administrador | Consultar un usuario. |
| `POST /api/usuarios` | Administrador y CSRF | Crear una cuenta con rol de usuario. |
| `PUT /api/usuarios/{id}` | Administrador y CSRF | Editar una cuenta. La contraseña es opcional. |
| `DELETE /api/usuarios/{id}` | Administrador y CSRF | Desactivar una cuenta y conservar sus críticas. |
| `GET /api/usuarios/csrf` | Administrador | Obtener el token para las escrituras administrativas de usuarios. |
| `POST /api/criticas` | Autenticado | Publicar una crítica. Se admite una por usuario y película. |
| `GET /api/criticas/pelicula/{peliculaId}` | Autenticado | Listar las críticas de una película. |
| `GET /api/criticas/nota-media/{peliculaId}` | Autenticado | Obtener la media y el total de críticas. Ambos valen cero si no hay críticas. |
| `GET /api/criticas/mis-criticas` | Autenticado | Listar las críticas de la cuenta actual. |
| `GET /api/criticas` | Administrador | Listar todas las críticas. |
| `DELETE /api/criticas/{id}` | Administrador | Eliminar una crítica. |

## Prueba en Postman

Usa **Body → raw → JSON** para las altas y la edición. Para las rutas protegidas, selecciona **Authorization → Basic Auth** con la cuenta del perfil que estés probando.

1. Registra una cuenta con `POST /api/usuarios/registro` y **No Auth**. Debe devolver `201 Created`. Guarda el ID devuelto para probar la administración.

   ```json
   {
     "username": "usuario.demo",
     "nombre": "Usuario Demo",
     "email": "usuario.demo@example.test",
     "password": "PruebaLocal2027!"
   }
   ```

2. Con la cuenta registrada, llama a `GET /api/usuarios/sesion` y comprueba que devuelve `ROLE_USER`. Consulta `GET http://localhost:8080/api/peliculas` para obtener un ID real. Publica con `POST /api/criticas` y guarda el ID de la crítica devuelta.

   ```json
   {
     "peliculaId": 1,
     "valoracion": "Buen reparto",
     "nota": 8
   }
   ```

3. Comprueba que la crítica aparece al listar por película y en `/api/criticas/mis-criticas`. Consulta la nota media. Si es la única crítica, verás `{"media": 8.0, "numeroCriticas": 1}`. Prueba también el `400` para una nota fuera del rango de 1 a 10, el `404` para una película inexistente y el `409` al repetir una crítica. Si el catálogo no responde al comprobar una película, la publicación devuelve `503`.

4. Cambia a las credenciales de administrador. Llama a `GET /api/usuarios/csrf`, conserva en Postman la cookie de esa respuesta y usa siempre el mismo host. Para `POST /api/usuarios`, `PUT /api/usuarios/{id}` y `DELETE /api/usuarios/{id}`, añade el valor de `token` en la cabecera que indique `headerName`.

5. Lista los usuarios, crea una segunda cuenta con otro nombre de usuario y correo, y edita su ficha enviando `username`, `nombre` y `email`. Lista todas las críticas y borra la de prueba. Desactiva una cuenta de prueba y comprueba que su ficha devuelve `enabled: false`.

## Pruebas automatizadas

Ejecuta `./mvnw verify`. Las pruebas comprueban la creación del administrador, el rechazo de críticas para películas inexistentes y el cálculo de la media. Usan H2 y simulan el catálogo. El recorrido de Postman comprueba la integración local con MySQL y el backend de películas.
