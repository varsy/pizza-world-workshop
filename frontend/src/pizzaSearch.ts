/** Returns pizzas whose name contains `query` (case-insensitive). An empty query returns all pizzas. */
export function filterPizzasByName<T extends { name: string }>(pizzas: T[], query: string): T[] {
  const q = query.trim().toLowerCase();
  if (!q) return pizzas;
  return pizzas.filter(p => p.name.toLowerCase().includes(q));
}
