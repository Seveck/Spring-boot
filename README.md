# TaskFlow API

API REST para administrar tareas y categorías y consultar estadísticas. Usa Java 17, Spring Boot, MySQL y autenticación con JWT. El despliegue del taller ejecuta la API en Render y guarda los datos en Aiven.

- [Swagger del servicio desplegado](https://spring-boot-qxjv.onrender.com/swagger-ui.html)
- [Especificación OpenAPI](https://spring-boot-qxjv.onrender.com/v3/api-docs)

## Cuentas del taller

Estas cuentas están registradas en la base de Aiven del despliegue. Las contraseñas se entregan por separado.

| Usuario | Rol | Permisos |
| --- | --- | --- |
| `user` | `USER` | Iniciar sesión y obtener un token JWT. |
| `dev` | `DEV` | Iniciar sesión y usar tareas, categorías y estadísticas. |
| `admin` | `ADMIN` | Acceso a las mismas rutas que `DEV` y permiso para registrar usuarios en el perfil `prod`. |

## Ejecutar en local

Necesitas el JDK 17, Bash, Git, OpenSSL y una base MySQL accesible. El repositorio incluye Maven Wrapper. Docker permite levantar MySQL si lo necesitas.

```bash
git clone https://github.com/Seveck/Spring-boot.git
cd Spring-boot
```

### Crear una base local con Docker

Si ya tienes MySQL, prepara una base vacía y usa su URL, usuario y contraseña en el paso de arranque. Para crear una desde cero, elige una contraseña para el usuario MySQL `taskflow` en la terminal. [Imagen oficial de MySQL](https://hub.docker.com/_/mysql)

```bash
read -rsp 'Contraseña para el usuario MySQL taskflow: ' MYSQL_PASSWORD
printf '\n'
export MYSQL_PASSWORD
```

En la misma terminal, crea el contenedor y un volumen persistente.

```bash
docker run --detach --name taskflow-mysql \
  --publish 127.0.0.1:3307:3306 \
  --volume taskflow-mysql-data:/var/lib/mysql \
  --env MYSQL_RANDOM_ROOT_PASSWORD=yes \
  --env MYSQL_DATABASE=taskflowdb \
  --env MYSQL_USER=taskflow \
  --env MYSQL_PASSWORD \
  mysql:8.4
```

Comprueba que MySQL muestra `mysqld is alive`.

```bash
docker exec taskflow-mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysqladmin --host=127.0.0.1 --user="$MYSQL_USER" ping'
```

En sesiones posteriores puedes arrancar el contenedor existente con `docker start taskflow-mysql` y volver a cargar `MYSQL_PASSWORD` en tu terminal.

### Arrancar la API

Desde la raíz del proyecto, ejecuta el siguiente comando. Si usas tu propia instalación de MySQL, adapta `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.

```bash
SPRING_PROFILES_ACTIVE=local \
SERVER_ADDRESS=127.0.0.1 \
SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3307/taskflowdb?sslMode=DISABLED&allowPublicKeyRetrieval=true' \
SPRING_DATASOURCE_USERNAME=taskflow \
SPRING_DATASOURCE_PASSWORD="$MYSQL_PASSWORD" \
TASKFLOW_JWT_SECRET="$(openssl rand -base64 32)" \
bash mvnw spring-boot:run
```

Abre [Swagger local](http://127.0.0.1:8080/swagger-ui.html). En `POST /api/auth/register`, elige un `username` y una `password` propios y asigna el `role` `DEV` para poder probar las tareas. El `201 Created` confirma el registro. Usa esa cuenta en `POST /api/auth/login`. Cada base de datos tiene sus propias cuentas.

## Desplegar en Render con Aiven

1. Crea un servicio **Aiven for MySQL**. En **Overview → Connection information**, toma **Host**, **Port**, **Database name**, **User** y **Password**. [Conectar Java a Aiven](https://aiven.io/docs/products/mysql/howto/connect-with-java)
2. Sube el proyecto a GitHub. En Render, elige **New → Blueprint**, conecta el repositorio y selecciona la rama `main`. El [Blueprint](render.yaml) crea un Web Service gratuito con el [Dockerfile](Dockerfile). [Configurar un Blueprint en Render](https://render.com/docs/infrastructure-as-code)
3. Completa las tres variables `SPRING_DB_*` que pide el Blueprint. Este activa `prod` y genera la clave JWT. Si creas el servicio manualmente, elige **Web Service → Docker** y agrega las cinco variables de la tabla en **Environment**. [Variables y secretos de Render](https://render.com/docs/configure-environment-variables)

| Variable | Valor |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `SPRING_DB_URL` | Forma la URL con `jdbc:mysql://`, el **Host**, `:`, el **Port** numérico, `/`, el **Database name** y `?sslMode=REQUIRED`. |
| `SPRING_DB_USER` | **User** de Aiven. |
| `SPRING_DB_PASSWORD` | **Password** de Aiven. |
| `TASKFLOW_JWT_SECRET` | En un servicio manual, genera el valor con `openssl rand -base64 32` y guárdalo en Render. |

Render asigna `PORT` y el [perfil de producción](src/main/resources/application-prod.yaml) lo lee al arrancar. Hibernate prepara las tablas en la base elegida. Cuando el servicio indique **Live**, agrega `/swagger-ui.html` a su URL pública. [Puertos de los servicios de Render](https://render.com/docs/web-services#port-binding)

### Registrar el primer administrador de un despliegue nuevo

Con las tablas de Aiven ya creadas, ejecuta una instancia local en el puerto `8081` usando la misma base de Render. Introduce las tres variables de Aiven cuando la terminal las pida.

```bash
(
  read -rp 'SPRING_DB_URL de Render: ' SPRING_DATASOURCE_URL
  read -rp 'SPRING_DB_USER de Render: ' SPRING_DATASOURCE_USERNAME
  read -rsp 'SPRING_DB_PASSWORD de Render: ' SPRING_DATASOURCE_PASSWORD
  printf '\n'
  export SPRING_DATASOURCE_URL SPRING_DATASOURCE_USERNAME SPRING_DATASOURCE_PASSWORD

  SPRING_PROFILES_ACTIVE=local SERVER_ADDRESS=127.0.0.1 SERVER_PORT=8081 \
    SPRING_JPA_HIBERNATE_DDL_AUTO=none SPRING_SQL_INIT_MODE=never \
    TASKFLOW_JWT_SECRET="$(openssl rand -base64 32)" \
    bash mvnw spring-boot:run
)
```

En [Swagger del puerto 8081](http://127.0.0.1:8081/swagger-ui.html), registra una cuenta propia con `role` igual a `ADMIN`. Luego inicia sesión con ella en Swagger de Render. En producción, el endpoint de registro requiere el JWT de un administrador.

## Probar la API con JWT

En Swagger, abre `POST /api/auth/login`, pulsa **Try it out** y envía los campos `username` y `password`. La respuesta `200` contiene `token`. Para probar las tareas, usa una cuenta `DEV` o `ADMIN`.

En una terminal, pega la URL base del servicio, como `https://spring-boot-qxjv.onrender.com`, y el token cuando se te pidan.

```bash
read -rp 'URL base de la API: ' BASE
read -rsp 'Token JWT: ' TOKEN
printf '\n'
TASKS="${BASE%/}/api/v1/tasks"
```

Lista las tareas y crea una de prueba. Copia el `id` del JSON que devuelve el segundo comando.

```bash
curl -i "$TASKS" -H "Authorization: Bearer $TOKEN"

curl -i -X POST "$TASKS" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Prueba TaskFlow","description":"Creada desde la API"}'
```

En la misma terminal, indica el ID de la tarea de prueba para consultarla, actualizarla, marcarla como completada y eliminarla.

```bash
read -rp 'ID de la tarea creada: ' ID
```

```bash
curl -i "$TASKS/$ID" -H "Authorization: Bearer $TOKEN"

curl -i -X PUT "$TASKS/$ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Prueba actualizada","description":"Editada desde la API"}'

curl -i "$TASKS/$ID" -H "Authorization: Bearer $TOKEN"
curl -i -X PATCH "$TASKS/$ID/complete" -H "Authorization: Bearer $TOKEN"
curl -i -X DELETE "$TASKS/$ID" -H "Authorization: Bearer $TOKEN"
curl -i "$TASKS/$ID" -H "Authorization: Bearer $TOKEN"
```

El `POST` devuelve `201`, las consultas y actualizaciones devuelven `200` y el `DELETE` devuelve `204`. El último `GET` devuelve `404`, lo que confirma la eliminación. Con un token `USER`, el listado de tareas devuelve `403` por el rol.

En Swagger también puedes consultar los contratos de `/api/v1/category` y `/api/v1/stats`. Estas rutas aceptan tokens de `DEV` y `ADMIN`.
