// Borra de Firestore los datos de ejemplo de docs/datos/.
// Uso (desde scripts/cargar-datos):
//   npm run limpiar              → modo de prueba: dice qué borraría, no borra nada
//   npm run limpiar:confirmado   → borra de verdad

const fs = require("fs");
const path = require("path");
const { initializeApp, cert } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");

const RUTA_CLAVE = path.join(__dirname, "clave-servicio.json");
const CARPETA_DATOS = path.join(__dirname, "..", "..", "docs", "datos");

// Las mismas colecciones que en cargar-datos.js.
const COLECCIONES = [
  { nombre: "protectoras", archivo: "protectoras.json" },
  { nombre: "animales", archivo: "animales.json" },
  { nombre: "productos", archivo: "productos.json" },
];

// Solo se borra de verdad si el script recibe "--si".
const CONFIRMADO = process.argv.includes("--si");

// Leer los ids
function leerIds(archivo) {
  const ruta = path.join(CARPETA_DATOS, archivo);
  const elementos = JSON.parse(fs.readFileSync(ruta, "utf8"));
  return elementos.map((elemento) => elemento.id);
}

function mostrarPrueba() {
  console.log("Modo de prueba: no se borra nada.\n");
  for (const { nombre, archivo } of [...COLECCIONES].reverse()) {
    console.log(`· ${nombre}: se borrarían ${leerIds(archivo).length} documentos`);
  }
  console.log("\nPara borrar de verdad: npm run limpiar:confirmado");
}

async function limpiarColeccion(db, { nombre, archivo }) {
  const ids = leerIds(archivo);
  const lote = db.batch();

  for (const id of ids) {
    lote.delete(db.collection(nombre).doc(id));
  }

  await lote.commit();
  console.log(`✔ ${nombre}: ${ids.length} documentos borrados`);
}

async function main() {
  if (!CONFIRMADO) {
    mostrarPrueba();
    return;
  }

  if (!fs.existsSync(RUTA_CLAVE)) {
    console.error("✖ Falta scripts/cargar-datos/clave-servicio.json.");
    console.error("  Descárgala en Firebase: Configuración > General > Cuentas de servicio.");
    process.exit(1);
  }

  initializeApp({ credential: cert(require(RUTA_CLAVE)) });
  const db = getFirestore();

  for (const coleccion of [...COLECCIONES].reverse()) {
    await limpiarColeccion(db, coleccion);
  }
  console.log("Limpieza terminada. Para volver a cargar los datos: npm run cargar");
}

main().catch((error) => {
  console.error("✖ Error en la limpieza:", error.message);
  process.exit(1);
});