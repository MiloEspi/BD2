# TP2 – Spring Data JPA · Sección 2: Repositorios, Query Methods y @Query

---

## 2.1 Migración de repositorios

### Pregunta 12 — Comparación de PurchaseRepository: TP1 (Hibernate Session) vs Spring Data JPA

#### PurchaseRepository típico en TP1 (con Hibernate Session)

En la Práctica 1, un repositorio manejado con Hibernate Session clásico lucía así:

```java
// TP1 – Hibernate Session (implementación manual)
@Repository
public class PurchaseRepositoryImpl implements PurchaseRepository {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    public void save(Purchase purchase) {
        getSession().save(purchase);          // insertar
    }

    public void update(Purchase purchase) {
        getSession().update(purchase);        // actualizar
    }

    public void delete(Purchase purchase) {
        getSession().delete(purchase);        // eliminar
    }

    public Optional<Purchase> findById(Long id) {
        Purchase p = getSession().get(Purchase.class, id);
        return Optional.ofNullable(p);
    }

    public List<Purchase> findAll() {
        return getSession()
            .createQuery("FROM Purchase", Purchase.class)
            .list();
    }

    public Optional<Purchase> findByCode(String code) {
        return getSession()
            .createQuery("FROM Purchase p WHERE p.code = :code", Purchase.class)
            .setParameter("code", code)
            .uniqueResultOptional();
    }

    // ... más métodos según el modelo
}
```

Esto representaba aproximadamente **50–80 líneas de código** según la cantidad de métodos implementados.

#### PurchaseRepository en Spring Data JPA (actual en el proyecto)

```java
// Spring Data JPA (actual en el proyecto)
public interface PurchaseRepository extends CrudRepository<Purchase, Long> {
    // Los métodos de consulta específicos se implementarán en el TP2
}
```

Esto son apenas **3 líneas de código funcional** (sin contar comentarios).

#### ¿Cuántas líneas se eliminaron?

Se eliminan entre **45 y 75 líneas** de código de infraestructura, dependiendo de cuántos métodos tenía la implementación original.
La reducción es de aproximadamente el **90%** del código del repositorio.

#### ¿Qué operaciones ya no es necesario implementar manualmente?

Al extender `CrudRepository<Purchase, Long>`, Spring Data JPA provee automáticamente:

| Método heredado          | Operación equivalente en Hibernate |
|--------------------------|------------------------------------|
| `save(entity)`           | `session.save()` / `session.update()` |
| `saveAll(entities)`      | Iteración + `session.save()` |
| `findById(id)`           | `session.get()` |
| `existsById(id)`         | `session.get() != null` |
| `findAll()`              | `createQuery("FROM Purchase")` |
| `findAllById(ids)`       | Query con cláusula `IN` |
| `count()`                | `createQuery("SELECT COUNT(*)")` |
| `deleteById(id)`         | `session.get()` + `session.delete()` |
| `delete(entity)`         | `session.delete()` |
| `deleteAll()`            | Eliminar todas las entidades |

**En resumen:** ya no hay que implementar manualmente ninguna de las operaciones CRUD estándar. Solo es necesario agregar métodos para consultas específicas del negocio.

---

### Pregunta 13 — Gestión de la Session: de TP1 a Spring Data JPA

#### En la Práctica 1

En el TP1, los repositorios gestionaban internamente la `Session` de Hibernate:
- Cada repositorio inyectaba una `SessionFactory`.
- Cada método llamaba a `sessionFactory.getCurrentSession()` para obtener la sesión activa.
- La apertura y cierre de la sesión dependía de la configuración de Hibernate y de la transacción activa.

```java
// TP1: el repositorio conoce la SessionFactory
@Autowired
private SessionFactory sessionFactory;

public void save(Purchase p) {
    sessionFactory.getCurrentSession().save(p); // acoplado a Hibernate
}
```

#### ¿Qué recibe ahora un servicio que usa un repositorio Spring Data?

Un servicio recibe una **interfaz de repositorio Spring Data JPA** (por ejemplo, `PurchaseRepository`). No trabaja con ninguna `Session`, `EntityManager` ni `SessionFactory` directamente.

#### ¿Cómo se declara esa dependencia?

Se declara con **inyección de dependencias por `@Autowired`** (o a través del constructor), igual que en el TP1 con los repositorios:

```java
// Spring Data JPA: el servicio solo conoce la interfaz del repositorio
@Service
@Transactional
public class ToursServiceImpl implements ToursService {

    @Autowired
    private PurchaseRepository purchaseRepository;  // solo la interfaz

    public Optional<Purchase> getPurchaseByCode(String code) {
        // No hay session, no hay EntityManager, no hay queries manuales
        return purchaseRepository.findByCode(code); // Query Method
    }
}
```

Esto ya está implementado en el `ToursServiceImpl.java` del proyecto:
```java
@Autowired
private PurchaseRepository purchaseRepository;
// (líneas 26-27 de ToursServiceImpl.java)
```

#### ¿Dónde queda la lógica de apertura y cierre de sesiones?

La lógica de gestión del ciclo de vida de la sesión/conexión **desaparece del código de la aplicación** y pasa a ser manejada automáticamente por:

1. **Spring Transaction Management**: La anotación `@Transactional` en el servicio delimita la transacción. Spring abre la sesión al inicio del método y la cierra/commitea al finalizar.
2. **Spring Data JPA internamente**: Utiliza un `EntityManager` (que Hibernate implementa) de forma transparente dentro de cada repositorio.
3. **JPA / Hibernate como proveedor**: Gestiona el pool de conexiones, el contexto de persistencia y el flush automático.

```
Flujo en Spring Data JPA:
  Servicio (@Transactional)
      └──> Spring abre EntityManager/Session
           └──> Repositorio JPA ejecuta operación
           └──> Spring commitea o hace rollback
           └──> Spring cierra EntityManager/Session
```

El desarrollador **ya no escribe ninguna línea** de apertura/cierre de sesión.

---

## 2.2 Query Methods

### Pregunta 14 — ¿Cómo funciona la generación de consultas por nombre de método?

Spring Data JPA analiza el nombre del método definido en la interfaz del repositorio y genera automáticamente la consulta JPQL correspondiente en tiempo de arranque de la aplicación.

#### Estructura de un Query Method

```
[acción]By[Condición1][Operador][Condición2]...([parámetros])
```

#### Palabras clave principales (prefijos de acción)

| Prefijo          | Descripción                              | Ejemplo                                  |
|------------------|------------------------------------------|------------------------------------------|
| `findBy`         | Busca entidades que cumplan la condición | `findByUsername(String username)`        |
| `getBy`          | Sinónimo de `findBy`                     | `getByEmail(String email)`               |
| `readBy`         | Sinónimo de `findBy`                     | `readByCode(String code)`                |
| `existsBy`       | Retorna `boolean` si existe alguno       | `existsByCode(String code)`              |
| `countBy`        | Retorna `long` con la cantidad           | `countByRatingGreaterThanEqual(int r)`   |
| `deleteBy`       | Elimina los que cumplan la condición     | `deleteByUsername(String username)`      |

#### Palabras clave de condición (sobre atributos de la entidad)

| Keyword              | Descripción                        | Ejemplo JPQL equivalente              |
|----------------------|------------------------------------|---------------------------------------|
| `And`                | Condición AND                      | `WHERE a = ?1 AND b = ?2`             |
| `Or`                 | Condición OR                       | `WHERE a = ?1 OR b = ?2`              |
| `Is` / `Equals`      | Igualdad (también sin keyword)     | `WHERE a = ?1`                        |
| `Not`                | Negación                           | `WHERE a <> ?1`                       |
| `LessThan`           | Menor que                          | `WHERE a < ?1`                        |
| `LessThanEqual`      | Menor o igual                      | `WHERE a <= ?1`                       |
| `GreaterThan`        | Mayor que                          | `WHERE a > ?1`                        |
| `GreaterThanEqual`   | Mayor o igual                      | `WHERE a >= ?1`                       |
| `Between`            | Entre dos valores                  | `WHERE a BETWEEN ?1 AND ?2`           |
| `Like`               | LIKE (requiere `%` manual)         | `WHERE a LIKE ?1`                     |
| `StartingWith`       | Prefijo                            | `WHERE a LIKE ?1%`                    |
| `EndingWith`         | Sufijo                             | `WHERE a LIKE %?1`                    |
| `Containing`         | Contiene                           | `WHERE a LIKE %?1%`                   |
| `In`                 | Pertenece a colección              | `WHERE a IN (?1)`                     |
| `IsNull` / `Null`    | Es nulo                            | `WHERE a IS NULL`                     |
| `IsNotNull`          | No es nulo                         | `WHERE a IS NOT NULL`                 |
| `True` / `False`     | Booleano                           | `WHERE a = true`                      |
| `OrderBy`            | Ordenamiento                       | `ORDER BY a ASC/DESC`                 |
| `Top` / `First`      | Limitar resultados                 | `...LIMIT N`                          |

**Ejemplo sobre el modelo Tours:**
```java
// Busca Purchases de un usuario dado su username
List<Purchase> findByUserUsername(String username);
// JPQL generado: SELECT p FROM Purchase p WHERE p.user.username = :username

// Busca Routes con precio menor a X, ordenadas por nombre
List<Route> findByPriceLessThanOrderByNameAsc(float price);
// JPQL generado: SELECT r FROM Route r WHERE r.price < :price ORDER BY r.name ASC
```

---

### Pregunta 15 — ¿Cómo se pasan los parámetros a un Query Method?

Los parámetros se pasan como **argumentos del método Java**, en el mismo orden en que aparecen las condiciones en el nombre del método.

#### Asociación parámetro ↔ condición

Spring Data JPA asocia cada parámetro del método con cada condición del nombre **por posición**: el primer parámetro va a la primera condición, el segundo al segunda, y así sucesivamente.

```java
// nombre del método:    findBy[Username]And[Email]
//                              1er param    2do param
List<User> findByUsernameAndEmail(String username, String email);
//                                 ↑ 1ro          ↑ 2do
```

El framework traduce esto internamente a:
```jpql
SELECT u FROM User u WHERE u.username = :param1 AND u.email = :param2
```

#### ¿Qué ocurre si el orden de los parámetros no coincide?

Si el orden de los parámetros **no coincide** con el orden de las condiciones en el nombre del método, la consulta se ejecutará **con los valores intercambiados**, produciendo resultados incorrectos o errores en tiempo de ejecución.

**Ejemplo de error:**
```java
// Nombre: findByUsernameAndEmail → 1ro=username, 2do=email
List<User> findByUsernameAndEmail(String email, String username);
//                                 ↑ ERROR: parámetros invertidos
// Spring buscará WHERE username = <valor_de_email> AND email = <valor_de_username>
```

> **Regla de oro:** el orden de los parámetros en la firma del método **siempre debe coincidir** con el orden en que aparecen en el nombre del método.

---

### Pregunta 16 — Requerimientos: ¿son posibles con Query Methods?

#### a) Buscar todas las Purchase de un usuario dado su username

✅ **Posible con Query Method**

```java
// En PurchaseRepository
List<Purchase> findByUserUsername(String username);
```

Navega la relación `Purchase → user → username` automáticamente.

---

#### b) Verificar si existe alguna Purchase para una Route dada

✅ **Posible con Query Method**

```java
// En PurchaseRepository
boolean existsByRoute(Route route);
// O bien por ID de la ruta:
boolean existsByRouteId(Long routeId);
```

---

#### c) Contar cuántas Review tienen un rating mayor o igual a un valor dado

✅ **Posible con Query Method**

```java
// En ReviewRepository
long countByRatingGreaterThanEqual(int rating);
```

---

#### d) Obtener todas las Route cuyo precio sea menor a un valor dado, ordenadas por nombre

✅ **Posible con Query Method**

```java
// En RouteRepository
List<Route> findByPriceLessThanOrderByNameAsc(float price);
```

---

#### e) Buscar un User por su email

✅ **Posible con Query Method**

```java
// En UserRepository
Optional<User> findByEmail(String email);
```

---

#### f) Obtener los top 3 Route con mayor cantidad de Purchase

❌ **No es posible directamente con Query Method**

**Motivo:** este requerimiento implica una **agrupación** (`GROUP BY route`) y una **función de agregación** (`COUNT(*)`), y luego ordenar por ese conteo. Los Query Methods no soportan funciones de agregación sobre relaciones inversas ni agrupaciones. No existe ninguna combinación de palabras clave de Query Methods que exprese "agrupar por route, contar las purchases asociadas, y traer las 3 con más".

**Solución:** usar `@Query` con JPQL:
```java
// En RouteRepository
@Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY COUNT(p) DESC")
List<Route> findTop3ByPurchaseCount(Pageable pageable);
// Llamar con: PageRequest.of(0, 3)
```

---

### Pregunta 17 — Keywords disponibles en Spring Data JPA

#### Condiciones de comparación

| Keyword                  | SQL equivalente          |
|--------------------------|--------------------------|
| `Is`, `Equals`           | `=`                      |
| `Not`                    | `<>` / `!=`              |
| `LessThan`               | `<`                      |
| `LessThanEqual`          | `<=`                     |
| `GreaterThan`            | `>`                      |
| `GreaterThanEqual`       | `>=`                     |
| `Between`                | `BETWEEN ? AND ?`        |
| `Before`                 | `< ?` (para fechas)      |
| `After`                  | `> ?` (para fechas)      |

#### Comparaciones de texto (String)

| Keyword         | SQL equivalente         |
|-----------------|-------------------------|
| `Like`          | `LIKE ?` (con `%` manual) |
| `NotLike`       | `NOT LIKE ?`            |
| `StartingWith`  | `LIKE ?%`               |
| `EndingWith`    | `LIKE %?`               |
| `Containing`    | `LIKE %?%`              |
| `IgnoreCase`    | `UPPER(a) = UPPER(?)`   |

#### Nulidad y colecciones

| Keyword         | SQL equivalente         |
|-----------------|-------------------------|
| `IsNull`        | `IS NULL`               |
| `IsNotNull`     | `IS NOT NULL`           |
| `In`            | `IN (?)`                |
| `NotIn`         | `NOT IN (?)`            |

#### Booleanos

| Keyword   | SQL equivalente   |
|-----------|-------------------|
| `True`    | `= true`          |
| `False`   | `= false`         |

#### Operadores lógicos

| Keyword | SQL equivalente |
|---------|-----------------|
| `And`   | `AND`           |
| `Or`    | `OR`            |

#### Ordenamiento y límites

| Keyword              | Descripción                             |
|----------------------|-----------------------------------------|
| `OrderBy[Attr]Asc`   | `ORDER BY attr ASC`                     |
| `OrderBy[Attr]Desc`  | `ORDER BY attr DESC`                    |
| `Top N` / `First N`  | `LIMIT N` (ej: `findTop3By...`)         |
| `Distinct`           | `SELECT DISTINCT`                       |

---

### Pregunta 18 — Limitaciones de los Query Methods

Los Query Methods son una herramienta poderosa para consultas simples, pero tienen las siguientes **limitaciones importantes**:

#### Limitación 1: No soportan agrupaciones ni funciones de agregación complejas

**Ejemplo del modelo:** *Obtener las 3 rutas con más compras.*

Un Query Method no puede expresar `GROUP BY route` + `COUNT(purchase)`. El nombre del método no tiene forma de representar una agrupación.

**Enfoque alternativo:** `@Query` con JPQL:
```java
@Query("SELECT p.route FROM Purchase p GROUP BY p.route ORDER BY COUNT(p) DESC")
List<Route> findTop3RoutesByPurchases(Pageable pageable);
```

---

#### Limitación 2: No soportan subconsultas

**Ejemplo del modelo:** *Obtener las Routes que nunca fueron compradas (que no aparecen en ninguna Purchase).*

Esto requiere una subconsulta: `WHERE r NOT IN (SELECT p.route FROM Purchase p)`. Ninguna combinación de keywords puede expresar "no existe en subconsulta".

**Enfoque alternativo:** `@Query` con JPQL:
```java
@Query("SELECT r FROM Route r WHERE r NOT IN (SELECT p.route FROM Purchase p)")
List<Route> findRoutesNotSell();
```

---

#### Limitación 3: JOINs complejos con múltiples niveles de relación y filtros combinados

**Ejemplo del modelo:** *Obtener los TourGuideUser que tienen al menos una Review con rating = 1 en alguna de sus rutas asignadas.*

Esto implica navegar: `TourGuideUser → tourGuideList en Route → purchases en Route → review en Purchase → rating`. Un Query Method que navega más de 2–3 niveles de relaciones anidadas con condiciones intermedias se vuelve inmanejable y propenso a errores.

**Enfoque alternativo:** `@Query` con JPQL:
```java
@Query("""
    SELECT DISTINCT tg FROM TourGuideUser tg
    JOIN tg.routeList r
    JOIN r.purchases p
    JOIN p.review rev
    WHERE rev.rating = 1
    """)
List<TourGuideUser> findTourGuidesWithRating1();
```

---

#### Limitación 4 (bonus): No soportan consultas con parámetros opcionales o dinámicos

**Ejemplo:** buscar rutas filtrando opcionalmente por precio, nombre o cantidad de paradas. Esto requeriría múltiples Query Methods o bien usar **Specifications** (patrón Criteria API de Spring Data) o **@Query** con lógica condicional.

#### Resumen de enfoques alternativos

| Situación                        | Alternativa recomendada                |
|----------------------------------|----------------------------------------|
| JOINs complejos / agrupaciones   | `@Query` con JPQL                      |
| Consultas nativas / funciones BD | `@Query(nativeQuery = true)`           |
| Filtros dinámicos / opcionales   | `JpaSpecificationExecutor` (Criteria)  |
| Paginación y top-N               | `@Query` + `Pageable`                  |

---

## 2.3 Consultas con @Query

### Pregunta 19 — HQL vs JPQL: ¿son intercambiables?

#### HQL (Hibernate Query Language)

- Es el lenguaje de consulta **propio de Hibernate**.
- Sintaxis muy similar a SQL, pero opera sobre **clases y atributos Java** (no sobre tablas y columnas).
- Soporta todas las características de Hibernate, incluyendo extensiones propias (funciones específicas de Hibernate, consultas polimórficas avanzadas, etc.).
- Es la que se usó en la Práctica 1 con `session.createQuery(...)`.

#### JPQL (Java Persistence Query Language)

- Es el lenguaje de consulta definido por la **especificación estándar JPA** (Java Persistence API).
- Sintaxis prácticamente idéntica a HQL, también opera sobre clases y atributos Java.
- Es un **subconjunto** de HQL: todo JPQL válido es HQL válido, pero no todo HQL es JPQL válido.
- Es independiente del proveedor (Hibernate, EclipseLink, etc.).

#### ¿Son intercambiables?

**En la práctica, sí en la gran mayoría de los casos**, porque Hibernate implementa JPQL completamente y además agrega extensiones. La diferencia aparece cuando se usan características exclusivas de Hibernate (como `TREAT`, algunas funciones especiales o sintaxis de herencia extendida) que no pertenecen al estándar JPQL.

| Característica        | HQL            | JPQL           |
|-----------------------|----------------|----------------|
| Estándar              | No (Hibernate) | Sí (JPA)       |
| Portabilidad          | Solo Hibernate | Multi-proveedor |
| Sintaxis básica       | Idéntica       | Idéntica       |
| Extensiones propias   | Sí             | No             |

#### ¿Cuál acepta @Query por defecto?

`@Query` acepta **JPQL** por defecto. Hibernate lo ejecuta porque implementa la especificación JPA, pero la anotación espera consultas en el dialecto JPQL estándar.

```java
@Query("SELECT p FROM Purchase p WHERE p.user.username = :username")
// ↑ JPQL estándar – funciona con cualquier proveedor JPA
List<Purchase> findPurchasesByUsername(@Param("username") String username);
```

---

### Pregunta 20 — @Query con JPQL vs @Query con nativeQuery = true

#### @Query con JPQL (por defecto)

- La consulta se escribe en **JPQL**: opera sobre **entidades y atributos Java**.
- El proveedor (Hibernate) la traduce al SQL específico de la base de datos.
- Es **portable**: funciona sin cambios con MySQL, PostgreSQL, H2, etc.
- Soporta relaciones de la entidad mediante navegación por puntos (`p.user.username`).

```java
// Ejemplo del modelo: compras de un usuario
@Query("SELECT p FROM Purchase p WHERE p.user.username = :username")
List<Purchase> findAllByUsername(@Param("username") String username);
```

#### @Query con nativeQuery = true

- La consulta se escribe en **SQL nativo** de la base de datos concreta (MySQL, PostgreSQL…).
- No hay traducción: se ejecuta tal cual sobre la base de datos.
- **No es portable**: si se cambia de motor de base de datos puede necesitar reescribirse.
- Útil para funciones específicas del motor, optimizaciones avanzadas, o cuando el SQL nativo es significativamente más performante.

```java
// Ejemplo del modelo: usar función nativa de MySQL para fecha
@Query(
    value = "SELECT COUNT(*) FROM purchase WHERE DATE(purchase_date) BETWEEN :start AND :end",
    nativeQuery = true
)
Long countPurchasesBetweenDates(@Param("start") Date start, @Param("end") Date end);
```

#### ¿Cuándo conviene cada una?

| Criterio                                      | JPQL (`@Query`)          | SQL nativo (`nativeQuery=true`) |
|-----------------------------------------------|--------------------------|---------------------------------|
| Consultas estándar con relaciones JPA         | ✅ Ideal                 | ❌ Innecesario                  |
| Funciones específicas del motor de BD         | ❌ No disponibles        | ✅ Necesario                    |
| Portabilidad entre motores de BD              | ✅ Sí                    | ❌ No                           |
| Optimizaciones de bajo nivel / hints SQL      | ❌ No soportado          | ✅ Posible                      |
| GROUP BY con funciones de agregación complejas | ✅ Mayormente soportado  | ✅ Máximo control               |

**Regla general:** preferir JPQL y recurrir a `nativeQuery = true` solo cuando el JPQL no pueda expresar la consulta deseada o cuando el rendimiento lo justifique.

---

### Pregunta 21 — Parámetros en @Query: posicionales vs nombrados

Existen dos formas de pasar parámetros a una consulta `@Query`:

#### Forma 1: Parámetros posicionales (`?1`, `?2`, ...)

Los parámetros se referencian por su posición (1-indexed) en la consulta.

```java
@Query("SELECT p FROM Purchase p WHERE p.user.username = ?1 AND p.route.id = ?2")
List<Purchase> findByUsernameAndRoute(String username, Long routeId);
//                                     ↑ ?1               ↑ ?2
```

- El número `?1` corresponde al **primer** parámetro del método, `?2` al segundo, etc.
- Si se reorganizan los parámetros o la consulta, hay que actualizar ambos lados.
- Propenso a errores al refactorizar.

#### Forma 2: Parámetros nombrados (`@Param`)

Los parámetros se referencian por nombre con la anotación `@Param`.

```java
@Query("SELECT p FROM Purchase p WHERE p.user.username = :username AND p.route.id = :routeId")
List<Purchase> findByUsernameAndRoute(
    @Param("username") String username,
    @Param("routeId") Long routeId
);
```

- La consulta usa `:nombre` y el parámetro del método lleva `@Param("nombre")`.
- El orden de los parámetros en el método **no importa**: se asocian por nombre.
- Mucho más legible y seguro al refactorizar.

#### Comparación

| Característica          | Posicionales (`?1`)     | Nombrados (`@Param`)     |
|-------------------------|-------------------------|--------------------------|
| Sintaxis en la consulta | `?1`, `?2`, ...         | `:nombre`                |
| Anotación en método     | Ninguna                 | `@Param("nombre")`       |
| Depende del orden       | ✅ Sí                   | ❌ No                    |
| Legibilidad             | Baja                    | Alta                     |
| Riesgo al refactorizar  | Alto                    | Bajo                     |

#### ¿Cuál es la forma recomendada y por qué?

La forma recomendada es **parámetros nombrados con `@Param`**, por las siguientes razones:

1. **Legibilidad**: la consulta es autoexplicativa porque los nombres describen qué representa cada parámetro.
2. **Seguridad ante cambios**: si se reorganizan los parámetros del método, la consulta sigue funcionando correctamente.
3. **Mantenibilidad**: en consultas largas con muchos parámetros, `:username` es mucho más claro que `?3`.
4. **Convención de la comunidad**: es la forma estándar en proyectos Spring.

```java
// ✅ Recomendado: @Param nombrado
@Query("SELECT p FROM Purchase p WHERE p.code = :code")
Optional<Purchase> findByCode(@Param("code") String code);

// ⚠️ Funciona pero menos recomendado: posicional
@Query("SELECT p FROM Purchase p WHERE p.code = ?1")
Optional<Purchase> findByCode(String code);
```

---

## Sección 3 — Paginación y Ordenamiento

### Pregunta 22 — La interfaz Pageable

`Pageable` es una interfaz de Spring Data que encapsula toda la información necesaria para paginar una consulta: número de página, tamaño de página y criterio de ordenamiento. En lugar de escribir `LIMIT` y `OFFSET` manualmente en el SQL, se le pasa un `Pageable` al repositorio y Spring genera esas cláusulas automáticamente.

La información que encapsula es:

- **Número de página**: índice base 0 (la primera página es la 0).
- **Tamaño de página**: cantidad máxima de resultados por página.
- **Ordenamiento**: uno o varios campos con dirección `ASC` o `DESC`, encapsulados en un objeto `Sort`.

Para construir una instancia se usa `PageRequest.of(...)`, que es la implementación concreta de `Pageable`:

```java
// Página 0, 10 resultados, sin ordenamiento
Pageable pageable = PageRequest.of(0, 10);

// Página 0, 10 resultados, ordenados por fecha descendente
Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "purchaseDate"));

// Con múltiples criterios de ordenamiento
Pageable pageable = PageRequest.of(0, 10,
    Sort.by(Sort.Direction.DESC, "purchaseDate")
        .and(Sort.by(Sort.Direction.ASC, "price"))
);
```

Para usar paginación en un repositorio, el método debe recibir un `Pageable` como parámetro:

```java
// En PurchaseRepository
Page<Purchase> findByUserUsername(String username, Pageable pageable);
```

---

### Pregunta 23 — Page\<T\> vs Slice\<T\>

Ambos son tipos de retorno para consultas paginadas, pero difieren en qué información devuelven y cuántas queries ejecutan.

`Page<T>` ejecuta **dos queries** contra la base de datos: una para traer los registros de la página actual y otra `COUNT(*)` para saber el total de registros que cumplen el filtro. Esto permite conocer el total de páginas y el total de elementos, lo cual es necesario para renderizar una barra de paginación clásica del estilo "Página 3 de 17".

`Slice<T>` ejecuta **una sola query**: trae los registros de la página actual más uno extra para saber si hay una página siguiente. No conoce el total de registros ni el total de páginas, solo sabe si existe o no una página siguiente (`hasNext()`). Es más eficiente cuando el total no importa.

| Característica | `Page<T>` | `Slice<T>` |
|---|---|---|
| Queries ejecutadas | 2 (datos + COUNT) | 1 |
| Total de elementos | ✅ Sí (`getTotalElements()`) | ❌ No |
| Total de páginas | ✅ Sí (`getTotalPages()`) | ❌ No |
| Hay página siguiente | ✅ Sí (`hasNext()`) | ✅ Sí (`hasNext()`) |
| Eficiencia | Menor (COUNT puede ser costoso) | Mayor |
| Caso de uso | Paginación con número de páginas | Scroll infinito / "cargar más" |

La query adicional que ejecuta `Page<T>` incluye todos los filtros del `WHERE` original para contar solo los registros que cumplen la condición:

```sql
-- Para Page<T>, además de la query principal, ejecuta:
SELECT COUNT(*) FROM purchase WHERE user_id = ?
```

---

### Pregunta 24 — Invocación desde la capa de servicio

El objetivo es obtener la segunda página de compras de un usuario, con 10 resultados ordenados por fecha descendente. Dado que las páginas son base 0 en Spring Data, la segunda página corresponde al índice 1.

Primero se define el método en el repositorio:

```java
// En PurchaseRepository
Page<Purchase> findByUserUsername(String username, Pageable pageable);
```

Luego se invoca desde el Service:

```java
// En PurchaseService
public Page<Purchase> getPurchasesByUser(String username) {
    Pageable pageable = PageRequest.of(
        1,                                                // segunda página (índice base 0)
        10,                                               // 10 resultados por página
        Sort.by(Sort.Direction.DESC, "purchaseDate")      // orden descendente por fecha
    );
    return purchaseRepository.findByUserUsername(username, pageable);
}
```

Spring traduce esto internamente a:

```sql
SELECT * FROM purchase
WHERE user_id = (SELECT id FROM user WHERE username = ?)
ORDER BY purchase_date DESC
LIMIT 10 OFFSET 10
```

El `OFFSET 10` lo calcula Spring automáticamente: página 1 × tamaño 10 = 10 registros a saltar.

---

### Pregunta 25 — Ordenamiento en Query Method sin Pageable

Para agregar ordenamiento estático a un Query Method sin usar `Pageable`, se usa la palabra clave `OrderBy` en el nombre del método, seguida del campo y la dirección (`Asc` o `Desc`).

La diferencia con usar `Pageable` es que este ordenamiento es **fijo**: siempre ordena por el mismo campo en la misma dirección, definido en tiempo de compilación. Con `Pageable` y `Sort`, el ordenamiento puede ser dinámico, definido en tiempo de ejecución por quien llama al método.

Ejemplos concretos con el modelo:

```java
// En RouteRepository — rutas con precio menor al dado, ordenadas por nombre ascendente
List<Route> findByPriceLessThanOrderByNameAsc(float price);

// En PurchaseRepository — compras de un usuario, ordenadas por fecha descendente
List<Purchase> findByUserUsernameOrderByPurchaseDateDesc(String username);

// Con múltiples criterios: primero por precio asc, luego por nombre asc
List<Route> findByActiveTrueOrderByPriceAscNameAsc();
```

La regla de construcción es:

```
findBy[Condición]OrderBy[Campo][Dirección]
                                   ↑
                             Asc o Desc
```

Si se necesitan varios campos de ordenamiento, se encadenan directamente en el nombre del método: `OrderByPriceAscNameAsc` genera `ORDER BY price ASC, name ASC`.
