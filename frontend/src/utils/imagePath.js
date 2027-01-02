export function imagePath(path) {
  return `${import.meta.env.BASE_URL}${path.replace(/^\/+/, "")}`;
}
