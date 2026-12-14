"use strict";
// Adaptador del panel empaquetado. Todas las acciones pasan por la sesión local de Android.
async function peticionLocal(path, options = {}) {
  const url = new URL(path, location.href);
  let action = url.searchParams.get("action");
  let data = {};
  if (options.body instanceof FormData) {
    const file = options.body.get("file");
    if (!file || file.size > 2097152) throw Error("Elige un archivo de hasta 2 MiB.");
    const encoded = await new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(reader.result.split(",")[1]);
      reader.onerror = () => reject(Error("No se pudo leer el archivo."));
      reader.readAsDataURL(file);
    });
    const types = {mp3:"audio/mpeg",m4a:"audio/mp4",wav:"audio/wav",ogg:"audio/ogg",webm:"audio/webm",jpg:"image/jpeg",jpeg:"image/jpeg",png:"image/png",webp:"image/webp"};
    data = {body:encoded,mime:file.type || types[file.name.split(".").pop().toLowerCase()]};
    action = "upload";
  } else if (options.body) data = JSON.parse(options.body);
  if (url.searchParams.has("id")) data.id = Number(url.searchParams.get("id"));
  const token = (options.headers || {})["X-CSRF-Token"] || "";
  const result = JSON.parse(DialektaLocal.ejecutar(action, JSON.stringify(data), token));
  return {ok:result.status === 200, status:result.status, json:async () => result.data};
}
