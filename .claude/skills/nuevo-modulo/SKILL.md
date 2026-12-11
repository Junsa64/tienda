---
name: nuevo-modulo
description: Use when the user asks to create a new module in the tienda modular monolith (a new package next to catalogo, compra and pago). Creates the package skeleton, its public interface and a first failing test.
---

# Nuevo módulo de tienda

Sigue estos pasos en orden. Respeta AGENTS.md (TDD, no tocar pruebas, verify).

1. Pide el nombre del módulo si no lo dieron: minúsculas, una palabra (p. ej. `envios`).
2. Crea el paquete `mx.itson.tienda.<modulo>` con `package-info.java` y un Javadoc
   de una línea que diga de qué paso del caso de uso se encarga.
3. Crea las capas vacías que se necesiten: `api`, `application`, `domain`, `infrastructure`.
4. Crea en `application` la interfaz pública `<Modulo>Api` con Javadoc en español.
   Es lo único que usarán los otros módulos; nunca importan sus clases internas.
5. Si el módulo guarda datos de otro, guarda solo el id (sin relaciones JPA).
6. Escribe en `src/test/java/mx/itson/tienda/<modulo>/` una primera prueba que falle
   por la regla de negocio (no por compilación) y córrela.
7. Implementa el código mínimo en una clase `@Service` que implemente la interfaz.
8. Termina corriendo `mvnw verify` y reporta cuántas pruebas pasaron.

No agregues dependencias al `pom.xml` sin preguntar.
