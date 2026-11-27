# Plan del proyecto — Caso de Uso 6: Comprar producto

**Materia:** Optativa I – Fundamentos de la Inteligencia Artificial en la Ingeniería de Software · Mtro. Ramón René Palacio
**Equipo 6:** Julian Espinosa Llanos · Alejandro Erro González · Christian Daniel Valencia Patrón · Paul Candelario Seañez Villalobos · Ricardo Orduño Camacho
**Herramienta:** Visual Studio Code + GitHub Copilot (selector **Agent**, modo **Plan**, permisos en **manual**)
**Estado:** plan aprobado · **sin código todavía**. Se ejecuta por fases en modo **interactivo**.

> Este archivo vive en `docs/plan-comprar-producto.md` dentro del repositorio. Las rutas temporales de la sesión de Copilot se pierden al cerrar VS Code; este archivo no. Cualquier chat nuevo lo puede leer con `#plan-comprar-producto.md` sin cargar el historial de la conversación donde se creó, y eso ahorra tokens.

---

## 1. Lo que aplicamos de los videos 00 y 01

| Idea del video | Cómo la aplicamos en este plan |
|---|---|
| **Autocompletado, chat y agente** son tres formas distintas de trabajar; con el agente ya no somos nosotros quienes tocamos los archivos (video 00). | El plan lo ejecuta el agente, pero cada cambio se revisa y se aprueba a mano. Las decisiones de diseño (módulos, esquema, reglas de negocio) las toma el equipo. |
| Lo que más mueve el costo es **cómo se le pide al modelo**, no cuántas veces (video 00). | El prompt tiene las 4 partes y cada fase tiene su propio prompt corto y preciso (sección 9). |
| Un buen prompt tiene **contexto, tarea, restricciones y criterio de terminado**. "Actúa como experto" no aporta nada (video 01). | El prompt de la sección 2 da los requisitos reales, el stack y los límites, en lugar de pedir "escalabilidad" sin límite. |
| **Ask** pregunta sin tocar archivos, **Plan** propone un plan que se aprueba, y el **Agent** ejecuta lo ya revisado (video 01). | Las dudas se hicieron en Ask; este plan salió del modo Plan y se ejecuta en modo interactivo con permisos manuales. |
| Se paga **todo lo que entra en la ventana de contexto**: instrucciones del repo, historial, adjuntos, salidas de herramientas y respuesta. La salida cuesta unas 5 veces más que la entrada (video 01). | Usamos un chat nuevo por fase, adjuntamos solo los archivos necesarios, pedimos diffs en vez de archivos completos y pegamos solo las líneas del error (sección 10). |
| **Modelo capaz para pensar y modelo barato para trabajar** (video 01). | El plan se hizo con un modelo capaz (p. ej. Claude Sonnet). Las fases se ejecutan con uno económico (p. ej. Claude Haiku) porque el plan ya es claro. Si el modelo barato se desvía, se vuelve a planear en vez de corregirlo a la fuerza. |

---

## 2. Prompt usado en Copilot (Agent → Plan)

Comparamos dos versiones del prompt, como en el video:

**Prompt vago (descartado):**

```text
Actúa como arquitecto senior. Diseña una tienda en Spring Boot con PostgreSQL,
escalable y aplicando SOLID.
```

Falla porque no dice los requisitos (el modelo los inventa), no limita el alcance ("escalable" suele terminar en microservicios para una sola tienda), no dice dónde vive la base de datos, no prohíbe escribir código y no dice cuándo está terminado.

**Prompt completo (4 partes, el que usamos):**

```text
Contexto: Proyecto nuevo en Java 25 con Spring Boot y Maven. Base de datos
PostgreSQL alojada en Supabase. Es el caso de uso 6 "Comprar producto" de una
sola tienda:
 a) Se muestra la lista de productos (nombre, costo).
 b) El cliente selecciona un producto y su cantidad, y aparece a la derecha en
    la lista de productos seleccionados; esto se repite por cada producto.
 c) Para pagar se solicita el número de tarjeta; en la zona inferior aparecen
    los datos de la tarjeta: banco emisor, ciudad y número de tarjeta.
 d) Al seleccionar "Pagar", en esa misma zona se muestra el ticket de pago con
    los datos de la tarjeta y los datos de la compra.

Tarea: Propón el esquema de base de datos (tablas, columnas, tipos, llaves y
restricciones) y el árbol de paquetes del proyecto, más un plan de
implementación por fases.

Restricciones: Exactamente 3 módulos (catalogo, compra, pago) en un monolito
modular; los módulos solo se comunican mediante interfaces públicas. Sin
microservicios. No guardar el número completo de la tarjeta ni el código de
seguridad; mostrarlo enmascarado. El pago es simulado (sin pasarela real).
Montos con precisión decimal. Credenciales de Supabase solo por variables de
entorno. No escribas código todavía.

Terminado cuando: entregues (1) el esquema en tablas, (2) el árbol de paquetes,
(3) las interfaces entre módulos, (4) los endpoints y (5) las fases con su
criterio de terminado, todo en un documento Markdown.
```

---

## 3. Requisitos

### 3.1 Funcionales

| ID | Requisito | Paso |
|---|---|---|
| RF-01 | Mostrar la lista de productos activos con nombre y costo (moneda MXN, 2 decimales). | a |
| RF-02 | Seleccionar un producto y una cantidad entera de 1 a 99. | b |
| RF-03 | Mostrar a la derecha la lista de seleccionados (nombre, cantidad, costo unitario, subtotal) y el total; una línea por producto. | b |
| RF-04 | Si el producto ya está en la lista, sumar la cantidad en lugar de duplicar la línea. | b |
| RF-05 | Solicitar el número de tarjeta solo cuando haya al menos un producto seleccionado. | c |
| RF-06 | Validar el número (13 a 19 dígitos, algoritmo de Luhn), aceptando espacios o guiones. | c |
| RF-07 | Mostrar en la zona inferior el banco emisor, la ciudad y el número enmascarado, consultando el catálogo de BIN. | c |
| RF-08 | Si el BIN no está en el catálogo, mostrar "Banco no identificado" y bloquear el pago. | c |
| RF-09 | Al presionar "Pagar", registrar la compra y mostrar el ticket en la misma zona: folio, fecha y hora, datos de la tarjeta (banco, ciudad, número enmascarado), productos, subtotales y total. | d |
| RF-10 | Un doble clic en "Pagar" no debe generar dos compras ni dos tickets. | d |

### 3.2 No funcionales

| ID | Requisito |
|---|---|
| RNF-01 | Nunca se almacena ni se registra en logs el número completo de tarjeta ni el CVV. Solo se guardan el BIN y los últimos 4 dígitos (criterio PCI DSS 3.4.1). |
| RNF-02 | El registro del pago es atómico: compra, detalle y pago se guardan juntos o no se guarda nada. |
| RNF-03 | Los importes se manejan con `BigDecimal` en Java y `NUMERIC(10,2)` en la base de datos; nunca con `double`. |
| RNF-04 | Las credenciales de Supabase se leen de variables de entorno (`DB_URL`, `DB_USER`, `DB_PASSWORD`) y nunca se suben al repositorio. |
| RNF-05 | El esquema se versiona con migraciones (Flyway). |
| RNF-06 | Alcance de una sola tienda: monolito modular, sin microservicios ni colas. |

---

## 4. Arquitectura

**Monolito modular en Spring Boot con 3 módulos.** Cada módulo tiene sus capas (`api`, `domain`, `application`, `infrastructure`). Solo expone una interfaz pública en `api`; los demás módulos no ven su `domain` ni sus repositorios.

```text
                ┌──────────────┐
                │   catalogo   │  Productos (paso a)
                └──────▲───────┘
                       │ CatalogoApi
                ┌──────┴───────┐
                │    compra    │  Carrito y lista de seleccionados (paso b)
                └──────▲───────┘
                       │ CompraApi
                ┌──────┴───────┐
                │     pago     │  Tarjeta, BIN, pago simulado y ticket (pasos c y d)
                └──────────────┘
```

- **Dependencias en un solo sentido:** `pago → compra → catalogo`. No hay ciclos.
- **Justificación:** para una sola tienda, un monolito modular da la separación de responsabilidades (SOLID) sin el costo operativo de los microservicios. Si algún día hiciera falta separar un módulo, las interfaces ya marcan el corte.

---

## 5. Esquema de base de datos (PostgreSQL en Supabase)

| Tabla | Columna | Tipo | Restricciones |
|---|---|---|---|
| **producto** | id | BIGSERIAL | PK |
| | nombre | VARCHAR(120) | NOT NULL |
| | costo | NUMERIC(10,2) | NOT NULL, CHECK (costo > 0) |
| | activo | BOOLEAN | NOT NULL, DEFAULT true |
| **carrito** | id | UUID | PK |
| | estado | VARCHAR(12) | NOT NULL, CHECK IN ('ABIERTO','PAGADO') |
| | creado_en | TIMESTAMPTZ | NOT NULL, DEFAULT now() |
| **carrito_item** | id | BIGSERIAL | PK |
| | carrito_id | UUID | FK → carrito(id), NOT NULL |
| | producto_id | BIGINT | FK → producto(id), NOT NULL |
| | cantidad | SMALLINT | NOT NULL, CHECK (cantidad BETWEEN 1 AND 99) |
| | costo_unitario | NUMERIC(10,2) | NOT NULL (costo al momento de agregar) |
| | | | UNIQUE (carrito_id, producto_id) → acumula en lugar de duplicar (RF-04) |
| **bin_catalogo** | bin | VARCHAR(8) | PK (6 u 8 dígitos) |
| | banco_emisor | VARCHAR(80) | NOT NULL |
| | ciudad | VARCHAR(80) | NOT NULL |
| **pago** | id | BIGSERIAL | PK |
| | carrito_id | UUID | FK → carrito(id), NOT NULL, UNIQUE → un solo pago por compra (RF-10) |
| | folio | VARCHAR(20) | NOT NULL, UNIQUE |
| | bin | VARCHAR(8) | FK → bin_catalogo(bin), NOT NULL |
| | ultimos4 | CHAR(4) | NOT NULL |
| | banco_emisor | VARCHAR(80) | NOT NULL (copia para el ticket) |
| | ciudad | VARCHAR(80) | NOT NULL (copia para el ticket) |
| | total | NUMERIC(10,2) | NOT NULL |
| | pagado_en | TIMESTAMPTZ | NOT NULL, DEFAULT now() |

**Decisiones del esquema:**
- El **ticket no tiene tabla propia**: se arma con `pago` más los `carrito_item` de esa compra.
- `costo_unitario` se copia al agregar el producto, para que un cambio de precio no altere compras ya hechas.
- `UNIQUE (carrito_id)` en `pago` es la defensa de la base de datos contra el doble clic; la aplicación además usa el `carrito_id` como clave de idempotencia.
- `bin_catalogo` se llena con datos de prueba en una migración (`V2__seed.sql`), por ejemplo el BIN de la tarjeta de prueba `411111`.

---

## 6. Árbol de paquetes

```text
comprar-producto/
├─ docs/
│  └─ plan-comprar-producto.md
├─ AGENTS.md                         ← instrucciones breves del repo (se carga en cada pedido)
├─ pom.xml
└─ src/
   ├─ main/
   │  ├─ java/mx/itson/tienda/
   │  │  ├─ TiendaApplication.java
   │  │  ├─ catalogo/
   │  │  │  ├─ api/                  CatalogoApi, ProductoDTO
   │  │  │  ├─ domain/               Producto
   │  │  │  ├─ application/          CatalogoService (implementa CatalogoApi)
   │  │  │  └─ infrastructure/       ProductoRepository, CatalogoController
   │  │  ├─ compra/
   │  │  │  ├─ api/                  CompraApi, CarritoDTO, ItemDTO
   │  │  │  ├─ domain/               Carrito, CarritoItem, EstadoCarrito
   │  │  │  ├─ application/          CompraService (implementa CompraApi)
   │  │  │  └─ infrastructure/       CarritoRepository, CompraController
   │  │  ├─ pago/
   │  │  │  ├─ api/                  PagoApi, TarjetaInfoDTO, TicketDTO
   │  │  │  ├─ domain/               Pago, BinCatalogo, NumeroTarjeta (Luhn y enmascarado)
   │  │  │  ├─ application/          PagoService, IdentificadorBin, GeneradorFolio
   │  │  │  └─ infrastructure/       PagoRepository, BinRepository, PagoController
   │  │  └─ shared/                  manejo global de errores, configuración
   │  └─ resources/
   │     ├─ application.yml          ← solo variables ${DB_URL}, ${DB_USER}, ${DB_PASSWORD}
   │     └─ db/migration/            V1__esquema.sql, V2__seed.sql
   └─ test/java/mx/itson/tienda/
      ├─ catalogo/   compra/   pago/
```

---

## 7. Contratos entre módulos (interfaces públicas)

| Interfaz | Operación | Entrada → salida | La usa |
|---|---|---|---|
| **CatalogoApi** | listarProductosActivos | — → lista de ProductoDTO (id, nombre, costo) | compra, controlador |
| | obtenerProducto | id → ProductoDTO o "no encontrado" | compra |
| **CompraApi** | crearCarrito | — → carritoId | controlador |
| | agregarProducto | carritoId, productoId, cantidad → CarritoDTO | controlador |
| | obtenerCarrito | carritoId → CarritoDTO (items, subtotales, total) | pago, controlador |
| | marcarPagado | carritoId → — | pago |
| **PagoApi** | identificarTarjeta | número → TarjetaInfoDTO (banco, ciudad, número enmascarado) | controlador |
| | pagar | carritoId, número → TicketDTO | controlador |

Regla: ningún módulo inyecta un repositorio ni una entidad de otro módulo, solo su interfaz `*Api`.

---

## 8. Endpoints REST

| Método | Ruta | Paso | Respuesta |
|---|---|---|---|
| GET | `/api/productos` | a | Lista de productos activos |
| POST | `/api/carritos` | b | Carrito nuevo (id) |
| POST | `/api/carritos/{id}/items` | b | Carrito actualizado (lista de la derecha + total) |
| GET | `/api/carritos/{id}` | b | Carrito con subtotales y total |
| POST | `/api/tarjetas/identificar` | c | Banco emisor, ciudad, número enmascarado |
| POST | `/api/carritos/{id}/pago` | d | Ticket |

El número de tarjeta se envía en el **cuerpo** de la petición, nunca en la URL.

**Errores esperados:** 400 si la cantidad o la tarjeta no son válidas, 404 si el producto o el carrito no existen, 409 si el carrito ya está pagado, y 422 si el BIN no está registrado.

Las pantallas de los pasos a–d se construyen después (video 5 del taller) consumiendo estos endpoints.

---

## 9. Fases de ejecución

Cada fase se hace en un **chat nuevo**, con el agente en **modo interactivo** y permisos en **manual**, adjuntando `#plan-comprar-producto.md` y solo los archivos que la fase toca. El modelo es el económico, salvo que se indique otro.

| Fase | Qué se construye | Terminado cuando |
|---|---|---|
| **0. Base** | Proyecto Spring Boot (Web, Data JPA, Validation, PostgreSQL, Flyway), `application.yml` con variables de entorno, `AGENTS.md`, migración `V1__esquema.sql` y `V2__seed.sql` (productos y BIN de prueba). | `mvn spring-boot:run` arranca y Flyway crea las 5 tablas en Supabase. |
| **1. Catálogo** | Módulo `catalogo` completo y `GET /api/productos`. | La prueba devuelve solo los productos activos, con costo de 2 decimales. |
| **2. Compra** | Módulo `compra`: carrito, agregar producto, acumular cantidad, subtotales y total. | Pasan las pruebas de cantidad válida (1–99), cantidad inválida, producto repetido acumulado y total correcto. |
| **3. Tarjeta** | `NumeroTarjeta` (normalizar, Luhn, enmascarar), catálogo de BIN y `POST /api/tarjetas/identificar`. | Pasan las pruebas de tarjeta válida, inválida, con espacios o guiones, BIN de 8 contra 6 dígitos y BIN no registrado. El número completo no aparece en ningún log. |
| **4. Pago y ticket** | `PagoService` transaccional, folio único, idempotencia y `POST /api/carritos/{id}/pago`. | Pasan las pruebas de pago exitoso con ticket completo, doble pago del mismo carrito (409 y un solo registro) y falla a la mitad (sin registros parciales). |
| **5. Cierre** | Revisión de dependencias entre módulos y del README. | Ningún módulo importa clases internas de otro y todas las pruebas pasan. |

**Prompt de ejemplo para una fase (4 partes):**

```text
Contexto: #plan-comprar-producto.md, fase 3. Archivos: #NumeroTarjeta.java (vacío)
y #V2__seed.sql.
Tarea: Implementa NumeroTarjeta en pago/domain: normalizar (quitar espacios y
guiones), validar longitud 13–19 y Luhn, y enmascarar a •••• •••• •••• 1234.
Restricciones: Sin dependencias nuevas. No toques otros módulos. Responde solo
con el diff.
Terminado cuando: pasen las pruebas de NumeroTarjetaTest con 4111 1111 1111 1111
(válida), 4111-1111-1111-1112 (inválida) y un número de 12 dígitos (inválido).
```

---

## 10. Estrategia para gastar menos tokens

1. **Contexto preciso:** adjuntar solo el plan y los archivos de la fase, nunca todo el proyecto.
2. **Un chat por fase:** el historial de la fase anterior no se vuelve a enviar en cada turno.
3. **Solo el error:** pegar las líneas que fallaron, no toda la salida de la terminal.
4. **Pedir diffs:** "responde solo con el diff" en lugar de regenerar archivos completos.
5. **`AGENTS.md` breve** (menos de 30 líneas): stack, regla de módulos e interfaces, "no guardar el número completo de la tarjeta", "montos con BigDecimal" y "credenciales solo por variables de entorno". Se carga en cada pedido, así que mientras más corto, mejor.
6. **Modelo capaz solo para planear o replanear** (este plan, o si una fase se desvía). El modelo económico ejecuta.
7. **Medir:** anotar el porcentaje de uso de Copilot antes y después de cada fase para comparar.

---

## 11. Riesgos y mitigación

| Riesgo | Mitigación |
|---|---|
| El agente crea archivos o dependencias fuera del plan. | Modo interactivo con permisos manuales; revisar cada diff antes de aceptarlo. |
| Exposición del número de tarjeta. | Solo se guardan el BIN y los últimos 4 dígitos; el número se enmascara en las respuestas; prueba que revisa los logs. |
| Doble cobro por doble clic. | `UNIQUE (carrito_id)` en `pago` y transacción atómica. |
| Credenciales de Supabase en el repositorio. | Variables de entorno y `.env` dentro de `.gitignore`. |
| Errores de redondeo en montos. | `BigDecimal` y `NUMERIC(10,2)`. |
| El modelo económico improvisa con instrucciones vagas. | Prompts de 4 partes por fase; si se desvía, se replanea con el modelo capaz. |
| Se acaba la cuota de Copilot a media fase. | Fases cortas, un chat por fase y diffs; el plan guardado permite retomar en cualquier momento. |

---

## 12. Criterio de terminado del proyecto

- [ ] Los pasos a, b, c y d del caso de uso funcionan por API.
- [ ] Las 5 tablas existen en Supabase y se crean con migraciones Flyway.
- [ ] Hay 3 módulos que solo se comunican por sus interfaces `*Api`.
- [ ] Todas las pruebas de las fases 1 a 4 pasan con `mvn test`.
- [ ] El número completo de la tarjeta no aparece en la base de datos, en los logs ni en las respuestas.
- [ ] Un doble pago del mismo carrito produce un solo registro y un solo ticket.
- [ ] No hay credenciales en el repositorio.
