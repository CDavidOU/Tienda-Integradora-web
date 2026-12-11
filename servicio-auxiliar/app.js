const express = require("express");
const app = express();

const PORT = process.env.PORT || 3001;

app.use(express.json());

app.get("/", (req, res) => {
  res.json({ servicio: "auxiliar-descuentos", estado: "ok" });
});

const DESCUENTOS = {
  electronica: 15,
  ropa: 20,
  hogar: 10,
  videojuegos: 25,
  libros: 5
};

function normalizar(texto) {
  return String(texto)
      .trim()
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "");
}

app.get("/api/descuento", (req, res) => {
  const precio = parseFloat(req.query.precio);
  const categoria = req.query.categoria || "";

  if (isNaN(precio) || precio < 0) {
    return res.status(400).json({ message: "El precio es requerido y debe ser mayor o igual a 0" });
  }
  if (!categoria.trim()) {
    return res.status(400).json({ message: "La categoria es requerida" });
  }

  const porcentaje = DESCUENTOS[normalizar(categoria)] ?? 0;
  const precioFinal = Math.round(precio * (1 - porcentaje / 100) * 100) / 100;

  res.json({
    precio: precio,
    categoria: categoria.trim(),
    porcentaje: porcentaje,
    precioFinal: precioFinal
  });
});

app.listen(PORT, () => {
  console.log("Servicio auxiliar corriendo en el puerto " + PORT);
});