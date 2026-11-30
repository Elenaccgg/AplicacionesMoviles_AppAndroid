// Carga en Firestore los datos de ejemplo de docs/datos/ (issue F3-03).
// Uso (desde scripts/cargar-datos):  npm run cargar
const fs = require("fs");
const path = require("path");
const { initializeApp, cert } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");

// Rutas, relativas a la carpeta de este script.
const RUTA_CLAVE = path.join(__dirname, "clave-servicio.json");
const CARPETA_DATOS = path.join(__dirname, "..", "..", "docs", "datos");

// Qué archivo va a qué colección de Firestore.
const COLECCIONES = [
  { nombre: "protectoras", archivo: "protectoras.json" },
  { nombre: "animales", archivo: "animales.json" },
  { nombre: "productos", archivo: "productos.json" },
];

// Sin la clave no podemos entrar: avisamos con un mensaje claro y salimos.
if (!fs.existsSync(RUTA_CLAVE)) {
  console.error("✖ Falta scripts/cargar-datos/clave-servicio.json.");
  console.error("  Descárgala en Firebase: Configuración > General > Cuentas de servicio.");
  process.exit(1);
}

initializeApp({ credential: cert(require(RUTA_CLAVE)) });
const db = getFirestore();

function leerJson(archivo) {
  const ruta = path.join(CARPETA_DATOS, archivo);
  return JSON.parse(fs.readFileSync(ruta, "utf8"));
}

async function cargarColeccion({ nombre, archivo }) {
  const elementos = leerJson(archivo);
  const lote = db.batch();

  for (const elemento of elementos) {
    if (!elemento.id) {
      throw new Error(`Hay un elemento sin "id" en ${archivo}`);
    }
    const documento = db.collection(nombre).doc(elemento.id);
    lote.set(documento, elemento);
  }

  await lote.commit();
  console.log(`✔ ${nombre}: ${elementos.length} documentos`);
}

async function main() {
  for (const coleccion of COLECCIONES) {
    await cargarColeccion(coleccion);
  }
  console.log("Carga terminada.");
}

main().catch((error) => {
  console.error("✖ Error en la carga:", error.message);
  process.exit(1);
});