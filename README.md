# Examen Acceso a Datos – Clínica veterinaria

Aplicación de consola en Java 21 que gestiona las **mascotas** de una clínica veterinaria y sus **visitas**.
Usa tres formas de acceder a los datos:

- **Ficheros**: lee las mascotas de JSON con Jackson y escribe una agenda en texto plano.
- **JDBC**: DAOs y un servicio con transacciones manuales.
- **Hibernate (JPA)**: entidades, repositorios y un servicio con transacciones de Hibernate.

## Tecnologías

| Componente | Versión |
|---|---|
| Java | 21 |
| Maven | – |
| Hibernate ORM | 8.0.0.CR2 |
| MySQL Connector/J | 26.10.0 |
| Jackson Databind | 3.3.0 (`tools.jackson`) |
| Lombok | 1.18.48 |

## Estructura

```
src/main/java/
├── Main.java                    Punto de entrada: ejecuta las historias H1–H9
├── SessionFactoryProvider.java  SessionFactory de Hibernate (singleton)
├── DatabaseInitializer.java     Clase vacía, sin uso
├── models/                      Entidades JPA
│   ├── Mascota.java
│   └── Visita.java
├── jdbc/                        Acceso a datos con JDBC
│   ├── DAO.java                 Interfaz CRUD genérica
│   ├── DataSourceFactory.java   DataSource de MySQL (singleton)
│   ├── DatabaseInitializer.java Ejecuta veterinaria.sql
│   ├── MascotaDAO.java
│   └── VisitaDAO.java
├── repositories/                Acceso a datos con Hibernate
│   ├── Repository.java          Interfaz genérica
│   ├── MascotaRepository.java
│   └── VisitaRepository.java
└── services/                    Lógica de negocio
    ├── FicherosService.java     H1, H2
    ├── JDBCService.java         H3, H4, H5
    └── ServicioHibernate.java   H6, H7, H8, H9
src/main/resources/
├── hibernate.cfg.xml            Configuración de Hibernate
└── veterinaria.sql              Script de creación de tablas
mascotas.json                    Datos de entrada
informe.txt                      Agenda generada (salida de H2)
```

## Modelo de datos

```
mascota (id, nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita)
   1
   │
   N
visita  (id, fecha, motivo, importe, mascota_id → mascota.id)
```

- Una mascota se identifica por **nombre + nombre del dueño**: así se evitan duplicados al importar o guardar.
- `ultima_visita` guarda la fecha de la visita más reciente de la mascota.
- En JPA, `Mascota.visitas` es `@OneToMany(mappedBy = "mascota", LAZY, cascade = ALL)` y `Visita.mascota` es `@ManyToOne(LAZY)`.

## Funcionalidades (historias)

| Historia | Método | Descripción |
|---|---|---|
| H1 | `FicherosService.leerMascotas` | Lee las mascotas, con sus visitas, de `mascotas.json`. |
| H2 | `FicherosService.generarAgenda` | Escribe en `informe.txt` las visitas de un día, ordenadas por mascota. |
| H3 | `JDBCService.importarMascotas` | Inserta las mascotas que no existen todavía y sus visitas. |
| H4 | `JDBCService.registrarVisita` | Inserta una visita y actualiza `ultima_visita` en una sola transacción. |
| H5 | `JDBCService.facturacionPorMascota` | Suma de los importes de las visitas de una mascota. |
| H6 | `ServicioHibernate.guardarMascotaConVisitas` | Crea la mascota o actualiza la existente, añadiendo las visitas nuevas. |
| H7 | `ServicioHibernate.fichaMascota` | Ficha completa de una mascota con sus visitas. |
| H8 | `ServicioHibernate.moverVisita` | Pasa una visita a otra mascota y recalcula `ultima_visita` de las dos. |
| H9 | `ServicioHibernate.visitasConImporteSuperiorA` | Visitas con importe superior a una cantidad, de mayor a menor importe. |

## Puesta en marcha

### 1. Base de datos

Hace falta un servidor MySQL en `localhost:3311` con una base de datos llamada `ad`.
Para crear las tablas, ejecuta `src/main/resources/veterinaria.sql` o llama a `jdbc.DatabaseInitializer.init()`.

### 2. Credenciales

Las credenciales se leen de variables de entorno, tanto para JDBC como para Hibernate:

```powershell
$env:USER = "usuario"
$env:PASSWORD = "contraseña"
```

Si falta alguna, `DataSourceFactory` lanza `RuntimeException("Faltan las variables de entorno")`.

### 3. Compilar y ejecutar

```bash
mvn compile
mvn exec:java -Dexec.mainClass=Main   # o ejecuta Main desde IntelliJ
```

Ejecuta el programa desde la raíz del proyecto: `mascotas.json` e `informe.txt` se buscan con rutas relativas.

> `Main` usa ids fijos de la base de datos de ejemplo (mascota 8 en H4, visita 25 y mascota 2 en H8).
> Si tu base de datos tiene otros ids, cámbialos antes de ejecutar.

## Documentación (Javadoc)

Todas las clases y métodos públicos tienen Javadoc. Para generar el HTML:

```bash
mvn javadoc:javadoc
```

La salida se genera en `target/reports/apidocs/` (o `target/site/apidocs/`, según la versión del plugin).

## Limitaciones conocidas

- `MascotaDAO.update` asigna el id al parámetro 1 en lugar del 6, así que el `UPDATE` no funciona bien.
- `VisitaRepository.findByFecha` no usa el parámetro `fecha` (`setParameter` está comentado).
- `src/main/java/DatabaseInitializer.java` está vacía; la clase que se usa es `jdbc.DatabaseInitializer`.
