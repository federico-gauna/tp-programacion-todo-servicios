# Todo Servicios (Java Console)

Proyecto grupal de consola desarrollado en Java (JDK 17) para la materia Programación – Tecnicatura Universitaria en Programación Full Stack.

La aplicación simula una plataforma de servicios (“Todo Servicios”) con roles, ABM, búsquedas, ordenamientos, recursividad y reportes, utilizando solo arreglos y matrices (sin colecciones persistentes).

---

## Funcionalidades principales

### Roles
- ADMIN
- PRESTADOR
- CLIENTE

### ABM (Altas, Bajas y Modificaciones)
- Usuarios
- Categorías
- Ciudades
- Prestadores
- Servicios
- Reseñas

### Reglas y comportamiento
- Bajas físicas con cascada (por ejemplo: al dar de baja un prestador se dan de baja sus servicios y reseñas asociadas).
- Una reseña activa por cliente/servicio (si existe, se modifica).
- Comentarios de reseñas con límite de 300 caracteres.

### Reportes
- Top-N prestadores por puntuación promedio.
- Servicios filtrados por categoría + ciudad.
- Reseñas de un servicio + promedio.

### Algoritmos / Estructuras aplicadas
- Búsqueda secuencial (varios casos).
- Búsqueda binaria (usuarios por email) + binaria recursiva.
- Ordenamientos:
  - Selección (usuarios por email)
  - Inserción (prestadores por nombre)
  - Burbuja (servicios por título)

---

## Datos semilla

El sistema inicia con datos precargados (semillas) basados en Córdoba, Argentina, incluyendo:
- Categorías y ciudades
- Un usuario ADMIN
- Prestadores y clientes
- Servicios y reseñas generadas automáticamente

---

## Credenciales de prueba

ADMIN
- Email: admin@todo.ar
- Password: admin

También se generan cuentas semilla de prestadores y clientes (p1@todo.ar, c1@todo.ar, etc.) con contraseñas del estilo p1, c1, ...

---

## Cómo ejecutar

### Requisitos
- JDK 17 instalado
- Ejecutar desde consola/terminal

### Clonar
```bash
git clone https://github.com/federico-gauna/tp-programacion-todo-servicios.git
cd tp-programacion-todo-servicios