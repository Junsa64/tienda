// Pantalla del caso de uso 6 "Comprar producto". JavaScript sin frameworks: usa fetch para hablar con la API.
// El carrito vive en el navegador (el módulo compra todavía no tiene API); el pago y el banco los decide el servidor.

const dinero = new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' });
const $ = (id) => document.getElementById(id);

let productos = [];
let seleccion = new Map();          // productoId -> { producto, cantidad }
let carritoId = crypto.randomUUID(); // un carrito nuevo por compra
let pagado = false;

function celda(texto, clase) {
  const td = document.createElement('td');
  td.textContent = texto;
  if (clase) td.className = clase;
  return td;
}

function centavos(costo) { return Math.round(Number(costo) * 100); }

function mensaje(texto, tipo) {
  $('mensaje').textContent = texto;
  $('mensaje').className = tipo || '';
}

// a. Lista de productos (GET /api/productos)
async function cargarProductos() {
  const tbody = $('productos');
  try {
    const r = await fetch('/api/productos');
    if (!r.ok) throw new Error('HTTP ' + r.status);
    productos = await r.json();
  } catch (e) {
    tbody.innerHTML = '';
    const tr = document.createElement('tr');
    tr.append(celda('No se pudieron cargar los productos (' + e.message + ').', 'vacio'));
    tbody.append(tr);
    return;
  }
  tbody.innerHTML = '';
  if (productos.length === 0) {
    const tr = document.createElement('tr');
    const td = celda('No hay productos. Agrégalos desde la consola H2.', 'vacio');
    td.colSpan = 4;
    tr.append(td);
    tbody.append(tr);
    return;
  }
  for (const p of productos) {
    const tr = document.createElement('tr');
    const cantidad = document.createElement('input');
    cantidad.type = 'number'; cantidad.min = '1'; cantidad.max = '99'; cantidad.value = '1';
    cantidad.setAttribute('aria-label', 'Cantidad de ' + p.nombre);
    const tdCant = document.createElement('td'); tdCant.className = 'num'; tdCant.append(cantidad);
    const boton = document.createElement('button');
    boton.type = 'button'; boton.textContent = 'Agregar'; boton.className = 'secundario';
    boton.addEventListener('click', () => agregar(p, Number(cantidad.value)));
    const tdBtn = document.createElement('td'); tdBtn.append(boton);
    tr.append(celda(p.nombre), celda(dinero.format(p.costo), 'num'), tdCant, tdBtn);
    tbody.append(tr);
  }
}

// b. Productos seleccionados con subtotal y total
function agregar(producto, cantidad) {
  if (pagado) return;
  if (!Number.isInteger(cantidad) || cantidad < 1 || cantidad > 99) {
    mensaje('La cantidad debe estar entre 1 y 99.', 'error');
    return;
  }
  const actual = seleccion.get(producto.id);
  const nueva = Math.min(99, (actual ? actual.cantidad : 0) + cantidad);
  seleccion.set(producto.id, { producto, cantidad: nueva });
  mensaje('');
  pintarSeleccion();
}

function quitar(id) {
  if (pagado) return;
  seleccion.delete(id);
  pintarSeleccion();
}

function totalCentavos() {
  let total = 0;
  for (const { producto, cantidad } of seleccion.values()) total += centavos(producto.costo) * cantidad;
  return total;
}

function pintarSeleccion() {
  const tbody = $('seleccion');
  tbody.innerHTML = '';
  if (seleccion.size === 0) {
    const tr = document.createElement('tr');
    const td = celda('Aún no agregas productos.', 'vacio'); td.colSpan = 4;
    tr.append(td); tbody.append(tr);
  }
  for (const { producto, cantidad } of seleccion.values()) {
    const tr = document.createElement('tr');
    const boton = document.createElement('button');
    boton.type = 'button'; boton.textContent = 'Quitar'; boton.className = 'secundario';
    boton.disabled = pagado;
    boton.addEventListener('click', () => quitar(producto.id));
    const tdBtn = document.createElement('td'); tdBtn.append(boton);
    tr.append(celda(producto.nombre), celda(String(cantidad), 'num'),
      celda(dinero.format(centavos(producto.costo) * cantidad / 100), 'num'), tdBtn);
    tbody.append(tr);
  }
  $('total').textContent = dinero.format(totalCentavos() / 100);
  $('btn-pagar').disabled = pagado || seleccion.size === 0;
}

function lista(pares) {
  const dl = document.createElement('dl');
  for (const [k, v] of pares) {
    const dt = document.createElement('dt'); dt.textContent = k;
    const dd = document.createElement('dd'); dd.textContent = v;
    dl.append(dt, dd);
  }
  return dl;
}

async function leerError(r) {
  try { return (await r.json()).error || ('Error ' + r.status); } catch { return 'Error ' + r.status; }
}

// c. Datos de la tarjeta (POST /api/tarjetas/emisor; el número va en el cuerpo, no en la URL)
async function verificarTarjeta() {
  const numero = $('tarjeta').value.trim();
  if (!numero) { mensaje('Escribe el número de tarjeta.', 'error'); return false; }
  const r = await fetch('/api/tarjetas/emisor', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ numeroTarjeta: numero })
  });
  const zona = $('zona-inferior');
  zona.innerHTML = '';
  if (!r.ok) { mensaje(await leerError(r), 'error'); return false; }
  const t = await r.json();
  const caja = document.createElement('div'); caja.className = 'tarjeta-info';
  caja.append(lista([['Banco emisor', t.bancoEmisor], ['Ciudad', t.ciudad], ['Tarjeta', t.tarjeta]]));
  zona.append(caja);
  mensaje('');
  return true;
}

// d. Pagar (POST /api/carritos/{carritoId}/pago) y mostrar el ticket en la misma zona
async function pagar(evento) {
  evento.preventDefault();
  if (seleccion.size === 0) { mensaje('Agrega al menos un producto.', 'error'); return; }
  const r = await fetch('/api/carritos/' + carritoId + '/pago', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ numeroTarjeta: $('tarjeta').value.trim(), total: totalCentavos() / 100 })
  });
  if (r.status === 409) { mensaje('Este carrito ya fue pagado.', 'error'); return; }
  if (!r.ok) { mensaje(await leerError(r), 'error'); return; }
  const ticket = await r.json();
  pagado = true;
  pintarSeleccion();
  $('btn-pagar').disabled = false; // se deja activo para mostrar que un segundo pago se rechaza (409)
  mostrarTicket(ticket);
  mensaje('Pago registrado.', 'ok');
}

function mostrarTicket(t) {
  const zona = $('zona-inferior');
  zona.innerHTML = '';
  const caja = document.createElement('div'); caja.className = 'ticket';
  const h = document.createElement('h3'); h.textContent = 'Ticket ' + t.folio;
  const fecha = new Date(t.fecha).toLocaleString('es-MX');
  const renglones = [...seleccion.values()].map(({ producto, cantidad }) => cantidad + ' × ' + producto.nombre).join(', ');
  caja.append(h, lista([
    ['Fecha', fecha], ['Banco emisor', t.bancoEmisor], ['Ciudad', t.ciudad], ['Tarjeta', t.tarjeta],
    ['Productos', renglones], ['Total', dinero.format(t.total)]
  ]));
  const nueva = document.createElement('button');
  nueva.type = 'button'; nueva.textContent = 'Nueva compra'; nueva.className = 'secundario';
  nueva.style.marginTop = '10px';
  nueva.addEventListener('click', nuevaCompra);
  caja.append(nueva);
  zona.append(caja);
}

function nuevaCompra() {
  carritoId = crypto.randomUUID();
  pagado = false;
  seleccion = new Map();
  $('zona-inferior').innerHTML = '';
  mensaje('');
  pintarSeleccion();
}

$('btn-verificar').addEventListener('click', verificarTarjeta);
$('form-pago').addEventListener('submit', pagar);
cargarProductos();
pintarSeleccion();
