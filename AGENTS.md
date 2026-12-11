# AGENTS.md

Guía para agentes de IA que trabajen en este repositorio.

## Qué es

Examen de la asignatura de Acceso a Datos: una aplicación de consola en Java 21 + Maven para una clínica veterinaria
(entidades `Mascota` 1–N `Visita`). Cada funcionalidad es una "historia" (H1–H9), y cada historia tiene su propio commit.
Consulta `README.md` para ver qué método implementa cada historia.

## Arquitectura

- `models/`: entidades JPA con Lombok. Las comparten Jackson (JSON), JDBC e Hibernate.
- `jdbc/`: DAOs con `PreparedStatement`. Cada método abre y cierra su conexión desde `DataSourceFactory`.
- `repositories/`: repositorios Hibernate basados en `sessionFactory.getCurrentSession()`. **No abren transacciones**:
  quien los llama debe tener una abierta.
- `services/`: lógica de negocio.
  - `FicherosService`: JSON (Jackson 3, paquete `tools.jackson`) y ficheros de texto.
  - `JDBCService`: las transacciones manuales usan `setAutoCommit(false)`, `commit` y `rollback`.
  - `ServicioHibernate`: cada método público sigue este patrón: `beginTransaction`, después la lógica,
    después `commit`, y `rollback` si salta una `RuntimeException`.
- `Main` (paquete por defecto) ejecuta todas las historias seguidas, como demostración.

## Convenciones

- Idioma: **español** para el código de dominio, los mensajes, los comentarios y el Javadoc.
- Toda clase y todo método público nuevo lleva **Javadoc** con `@param`, `@return` y `@throws`.
- Errores: las `SQLException` se envuelven en `RuntimeException`. Las entradas no válidas
  (nulos, ids inexistentes) lanzan `IllegalArgumentException`.
- Una mascota se identifica por `nombre` + `nombreDueno`. Respeta esta regla al insertar, para no crear duplicados.
- Cuando cambien las visitas de una mascota, hay que mantener `ultima_visita` coherente con su visita más reciente.
- Con Hibernate, usa los métodos `Mascota.addVisita` y `removeVisita` para mantener los dos lados de la relación.
- Las relaciones son LAZY: accede a las colecciones antes del `commit`, o usa `JOIN FETCH` en HQL.
- Usa SQL y HQL siempre con parámetros; nunca concatenes valores en la consulta.

## Entorno

- MySQL en `localhost:3311`, base de datos `ad`. El esquema está en `src/main/resources/veterinaria.sql`.
- Las credenciales salen de las variables de entorno `USER` y `PASSWORD`. No pongas credenciales en el código.
- `hibernate.hbm2ddl.auto = validate`: si cambias una entidad, actualiza también `veterinaria.sql` y la tabla.
- Compila con `mvn compile`. No hay tests automáticos: para comprobar los cambios, ejecuta `Main` contra la base de datos.

## Commits

- Un commit por historia, con un mensaje corto que empiece por el código de la historia, por ejemplo `H10 descripción`.
- No subas `target/`, `.idea/workspace.xml` ni ficheros con credenciales.

## Problemas conocidos (no corregidos)

- `jdbc/MascotaDAO.update`: `ps.setInt(1, m.getId())` debería ser `ps.setInt(6, ...)`.
- `repositories/VisitaRepository.findByFecha`: falta `:fecha` en el HQL y `setParameter` está comentado.
- `src/main/java/DatabaseInitializer.java` está vacía y duplica el nombre de `jdbc.DatabaseInitializer`.
- `Main` usa ids fijos (8, 25, 2) que dependen de los datos que tenga la base de datos.
