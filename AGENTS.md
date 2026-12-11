# AGENTS.md — tienda (CU6 Comprar producto)

## Comandos
- Probar todo (compila, corre pruebas, cobertura JaCoCo): `mvnw verify` (Windows: `mvnw.cmd verify`).
- Arrancar: `mvnw spring-boot:run` → http://localhost:8080 · Swagger: `/swagger-ui/index.html`.
- Javadoc: `mvnw javadoc:javadoc` → `target/reports/apidocs`.

## Arquitectura
- Monolito modular `mx.itson.tienda` con 3 módulos: `catalogo` (productos), `compra` (carrito), `pago` (tarjeta, BIN, ticket).
- Cada módulo tiene capas `api` (controladores y records) → `application` (servicios) → `domain` (entidades) → `infrastructure` (repositorios).
- Los controladores solo reciben y responden; las reglas viven en los servicios. Ningún controlador usa un repositorio.
- Un módulo no importa clases internas de otro; entre módulos se guarda solo el id (sin relaciones JPA).
- Errores de negocio → HTTP con `@RestControllerAdvice` (409 pago duplicado, 422 tarjeta rechazada).

## Reglas
- TDD: primero una prueba que falle, luego el código mínimo, luego `mvnw verify`.
- Nunca cambies, borres ni desactives una prueba para que pase.
- Corre `mvnw verify` antes de terminar y di cuántas pruebas pasaron.
- No agregues dependencias al `pom.xml` sin preguntar.
- Javadoc en español en clases y métodos públicos nuevos; si cambias un método, actualiza su comentario.
- Nunca guardes ni registres en logs el número completo de la tarjeta (solo BIN y últimos 4).
- Dinero siempre con `BigDecimal`.

## Ramas
- `main` es producción y `develop` es integración. Nunca trabajes ni hagas commit directo en ninguna de las dos.
- Antes de cambiar código, crea desde `develop` una rama del tipo que corresponda: `feature/`, `bugfix/`, `chore/` o `refactor/`; `hotfix/` sale de `main`.
- Nombre corto en minúsculas y con guiones, p. ej. `feature/frontend-compra`.
- Corre `mvnw verify`, haz commit en la rama y propón el título del pull request.
