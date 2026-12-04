# Guía de Verificación de Roles en Yaak — TaskFlow API

Esta guía describe paso a paso cómo configurar **Yaak** y ejecutar las pruebas manuales para verificar el funcionamiento de los roles (`USER`, `DEV`, `ADMIN`), el formato del token JWT (`sub: "username:ROL"`) y la matriz de permisos en **TaskFlow API**.

---

## 1. Requisitos previos

1. Tener **MySQL 8.x** en ejecución (`localhost:3306`, base de datos `taskflowdb`).
2. Iniciar la aplicación Spring Boot:
   ```powershell
   $env:JAVA_HOME = "C:\Users\ENGJLEAL07\.jdks\openjdk-27"
   .\mvnw.cmd spring-boot:run
   ```
3. Verificar que el servidor responda en `http://localhost:8081`:
   - Health check: `GET http://localhost:8081/api/v1/health` → `200 OK`
   - Swagger UI (opcional): `http://localhost:8081/swagger-ui/index.html`

> Al arrancar la aplicación, se crea automáticamente el usuario administrador por defecto:
> - **Usuario:** `admin`
> - **Contraseña:** `admin123`
> - **Rol:** `ADMIN`

---

## 2. Configuración del Workspace y Variables de Entorno en Yaak

1. Abre **Yaak** y crea un Workspace llamado **`TaskFlow API`**.
2. Crea un Environment (por ejemplo, **`Local`**) con las siguientes variables:

| Variable | Valor inicial | Uso |
|---|---|---|
| `base_url` | `http://localhost:8081` | URL base del servidor |
| `token_user` | *(vacío)* | Token JWT de un usuario con rol `USER` |
| `token_dev` | *(vacío)* | Token JWT de un usuario con rol `DEV` |
| `token_admin` | *(vacío)* | Token JWT de un usuario con rol `ADMIN` |
| `task_id` | `1` | ID de la tarea creada durante la prueba |
| `category_id` | `1` | ID de la categoría creada por `ADMIN` |

3. En cada request protegido dentro de Yaak, ve a la pestaña **Auth**:
   - Selecciona **Bearer Token** (o agrega el header `Authorization: Bearer {{token_...}}`).
   - Cambia la variable de token (`{{token_user}}`, `{{token_dev}}` o `{{token_admin}}`) según el escenario que estés validando.

> **Tip en Yaak:** Puedes usar **Response Chaining** (`${[ response.body.path(request='...', path='$.token') ]}`) en los campos de entorno o copiar manualmente el campo `token` de la respuesta de `/register` o `/login` a la variable correspondiente.

---

## 3. Matriz de Permisos Esperada

| Endpoint | Método | Público | `USER` | `DEV` | `ADMIN` |
|---|---|---|---|---|---|
| `/api/v1/auth/register` | `POST` | ✅ `201` | ✅ `201` | ✅ `201` | ✅ `201` |
| `/api/v1/auth/login` | `POST` | ✅ `200` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/health` | `GET` | ✅ `200` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/tasks` | `GET` | ❌ `401` | ❌ `403` | ✅ `200` | ✅ `200` |
| `/api/v1/tasks/{id}` | `GET` | ❌ `401` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/tasks` | `POST` | ❌ `401` | ✅ `201` | ✅ `201` | ✅ `201` |
| `/api/v1/tasks/{id}` | `PUT` | ❌ `401` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/tasks/{id}/complete` | `PATCH` | ❌ `401` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/tasks/{id}` | `DELETE` | ❌ `401` | ❌ `403` | ❌ `403` | ✅ `204` |
| `/api/v1/categories` | `GET` | ❌ `401` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/categories/{id}` | `GET` | ❌ `401` | ✅ `200` | ✅ `200` | ✅ `200` |
| `/api/v1/categories` | `POST` | ❌ `401` | ❌ `403` | ❌ `403` | ✅ `201` |
| `/api/v1/categories/{id}` | `PUT` | ❌ `401` | ❌ `403` | ❌ `403` | ✅ `200` |
| `/api/v1/categories/{id}` | `DELETE` | ❌ `401` | ❌ `403` | ❌ `403` | ✅ `204` |
| `/api/v1/stats` | `GET` | ❌ `401` | ❌ `403` | ✅ `200` | ✅ `200` |

---

## 4. Paso 1: Obtener Tokens por Cada Rol

### 4.1 Registrar usuario `USER` (rol por defecto)

- **Método y URL:** `POST {{base_url}}/api/v1/auth/register`
- **Auth:** No Auth
- **Body (JSON):**
  ```json
  {
    "name": "Ana Usuario",
    "email": "ana.user@example.com",
    "username": "anauser",
    "password": "Password123"
  }
  ```
- **Resultado esperado:** `201 Created` con `"role": "USER"`.
- **Acción en Yaak:** Guarda el valor de `token` en la variable `token_user`.

### 4.2 Registrar usuario `DEV`

- **Método y URL:** `POST {{base_url}}/api/v1/auth/register`
- **Auth:** No Auth
- **Body (JSON):**
  ```json
  {
    "name": "Luis Desarrollador",
    "email": "luis.dev@example.com",
    "username": "luisdev",
    "password": "Password123",
    "role": "DEV"
  }
  ```
- **Resultado esperado:** `201 Created` con `"role": "DEV"`.
- **Acción en Yaak:** Guarda el valor de `token` en la variable `token_dev`.

### 4.3 Iniciar sesión como `ADMIN`

- **Método y URL:** `POST {{base_url}}/api/v1/auth/login`
- **Auth:** No Auth
- **Body (JSON):**
  ```json
  {
    "username": "admin",
    "password": "admin123"
  }
  ```
- **Resultado esperado:** `200 OK` con `"username": "admin"` y `"role": "ADMIN"`.
- **Acción en Yaak:** Guarda el valor de `token` en la variable `token_admin`.

### 4.4 Verificar el contenido del Token JWT (campo `sub`)

Decodifica el payload (segunda sección Base64URL del JWT) para confirmar que el campo `sub` incluye el formato `username:ROL`:

- `token_user` → `"sub": "anauser:USER"`, `"role": "USER"`
- `token_dev` → `"sub": "luisdev:DEV"`, `"role": "DEV"`
- `token_admin` → `"sub": "admin:ADMIN"`, `"role": "ADMIN"`

### 4.5 Probar validación de rol inválido (negativo)

- **Método y URL:** `POST {{base_url}}/api/v1/auth/register`
- **Body (JSON):**
  ```json
  {
    "name": "Invitado",
    "email": "guest@example.com",
    "username": "guestuser",
    "password": "Password123",
    "role": "GUEST"
  }
  ```
- **Resultado esperado:** `400 Bad Request`
  ```json
  {
    "status": 400,
    "error": "Error de Validación",
    "validationErrors": {
      "role": "El rol debe ser ADMIN, USER o DEV"
    }
  }
  ```

---

## 5. Paso 2: Verificar Acceso Sin Token (`401 Unauthorized`)

Ejecuta sin cabecera `Authorization` (Auth: `No Auth`):

- `GET {{base_url}}/api/v1/tasks`
- `GET {{base_url}}/api/v1/categories`
- `GET {{base_url}}/api/v1/stats`

**Resultado esperado en todos:** `401 Unauthorized`
```json
{
  "status": 401,
  "error": "No Autorizado",
  "message": "Se requiere un token JWT válido para acceder a este recurso."
}
```

---

## 6. Paso 3: Verificar Permisos del Rol `USER`

Configura **Bearer Token** con `{{token_user}}` en las siguientes peticiones:

### 6.1 Operaciones permitidas para `USER`

1. **Crear tarea:** `POST {{base_url}}/api/v1/tasks`
   ```json
   {
     "title": "Tarea creada por USER",
     "description": "Prueba de permisos USER"
   }
   ```
   → Esperado: **`201 Created`**. Copia el `id` devuelto a `{{task_id}}`.

2. **Consultar tarea por ID:** `GET {{base_url}}/api/v1/tasks/{{task_id}}`
   → Esperado: **`200 OK`**.

3. **Actualizar tarea:** `PUT {{base_url}}/api/v1/tasks/{{task_id}}`
   ```json
   {
     "title": "Tarea actualizada por USER",
     "description": "Actualización permitida"
   }
   ```
   → Esperado: **`200 OK`**.

4. **Completar tarea:** `PATCH {{base_url}}/api/v1/tasks/{{task_id}}/complete`
   → Esperado: **`200 OK`** (`"completed": true`).

5. **Listar categorías:** `GET {{base_url}}/api/v1/categories`
   → Esperado: **`200 OK`** (incluye `Trabajo`, `Personal`, `Estudio`).

### 6.2 Operaciones bloqueadas para `USER` (`403 Forbidden`)

1. **Listar todas las tareas:** `GET {{base_url}}/api/v1/tasks`
   → Esperado: **`403 Forbidden`**.
2. **Consultar estadísticas:** `GET {{base_url}}/api/v1/stats`
   → Esperado: **`403 Forbidden`**.
3. **Eliminar tarea:** `DELETE {{base_url}}/api/v1/tasks/{{task_id}}`
   → Esperado: **`403 Forbidden`**.
4. **Crear categoría:** `POST {{base_url}}/api/v1/categories`
   ```json
   {
     "name": "Categoría USER",
     "description": "Debe ser rechazada"
   }
   ```
   → Esperado: **`403 Forbidden`**.

**Cuerpo esperado en todos los `403`:**
```json
{
  "status": 403,
  "error": "Acceso Denegado",
  "message": "No tienes permisos suficientes para acceder a este recurso."
}
```

---

## 7. Paso 4: Verificar Permisos del Rol `DEV`

Configura **Bearer Token** con `{{token_dev}}` en las siguientes peticiones:

### 7.1 Operaciones permitidas para `DEV`

1. **Listar todas las tareas:** `GET {{base_url}}/api/v1/tasks`
   → Esperado: **`200 OK`** (debe listar la tarea creada anteriormente).
2. **Filtrar tareas:** `GET {{base_url}}/api/v1/tasks?completed=true`
   → Esperado: **`200 OK`**.
3. **Consultar estadísticas:** `GET {{base_url}}/api/v1/stats`
   → Esperado: **`200 OK`**.
4. **Crear tarea:** `POST {{base_url}}/api/v1/tasks`
   ```json
   {
     "title": "Tarea creada por DEV",
     "description": "Prueba de permisos DEV"
   }
   ```
   → Esperado: **`201 Created`**.
5. **Consultar categorías:** `GET {{base_url}}/api/v1/categories`
   → Esperado: **`200 OK`**.

### 7.2 Operaciones bloqueadas para `DEV` (`403 Forbidden`)

1. **Eliminar tarea:** `DELETE {{base_url}}/api/v1/tasks/{{task_id}}`
   → Esperado: **`403 Forbidden`**.
2. **Crear categoría:** `POST {{base_url}}/api/v1/categories`
   ```json
   {
     "name": "DevOps",
     "description": "Solo ADMIN puede crear categorías"
   }
   ```
   → Esperado: **`403 Forbidden`**.
3. **Actualizar categoría:** `PUT {{base_url}}/api/v1/categories/1`
   → Esperado: **`403 Forbidden`**.
4. **Eliminar categoría:** `DELETE {{base_url}}/api/v1/categories/1`
   → Esperado: **`403 Forbidden`**.

---

## 8. Paso 5: Verificar Permisos del Rol `ADMIN`

Configura **Bearer Token** con `{{token_admin}}` en las siguientes peticiones:

1. **Listar tareas y estadísticas:**
   - `GET {{base_url}}/api/v1/tasks` → **`200 OK`**
   - `GET {{base_url}}/api/v1/stats` → **`200 OK`**
2. **Crear categoría:** `POST {{base_url}}/api/v1/categories`
   ```json
   {
     "name": "Arquitectura",
     "description": "Categoría gestionada por ADMIN"
   }
   ```
   → Esperado: **`201 Created`**. Guarda el `id` en `{{category_id}}`.
3. **Actualizar categoría:** `PUT {{base_url}}/api/v1/categories/{{category_id}}`
   ```json
   {
     "name": "Arquitectura Cloud",
     "description": "Categoría actualizada por ADMIN"
   }
   ```
   → Esperado: **`200 OK`**.
4. **Eliminar categoría:** `DELETE {{base_url}}/api/v1/categories/{{category_id}}`
   → Esperado: **`204 No Content`**.
5. **Eliminar tarea:** `DELETE {{base_url}}/api/v1/tasks/{{task_id}}`
   → Esperado: **`204 No Content`**.

---

## 9. Checklist Rápido de Validación

- [ ] `POST /api/v1/auth/register` sin `role` asigna `USER` y genera `sub` = `username:USER`.
- [ ] `POST /api/v1/auth/register` con `role: "DEV"` genera `sub` = `username:DEV`.
- [ ] `POST /api/v1/auth/register` con `role: "GUEST"` retorna `400 Error de Validación`.
- [ ] Sin token, cualquier endpoint protegido retorna `401 No Autorizado`.
- [ ] Con `token_user`: `GET /api/v1/tasks`, `GET /api/v1/stats`, `DELETE /api/v1/tasks/{id}` y escritura en `/api/v1/categories` retornan `403 Acceso Denegado`.
- [ ] Con `token_dev`: `GET /api/v1/tasks` y `GET /api/v1/stats` retornan `200 OK`; `DELETE /api/v1/tasks/{id}` y escritura en `/api/v1/categories` retornan `403 Acceso Denegado`.
- [ ] Con `token_admin`: todas las operaciones (incluyendo `DELETE` de tareas y CRUD completo de categorías) retornan `200`/`201`/`204`.
