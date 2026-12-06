import type { Pizza } from './types';

/** Returns pizzas whose name contains `query` (case-insensitive). An empty query returns all. */
export function filterPizzas(pizzas: Pizza[], query: string): Pizza[] {
  const q = query.trim().toLowerCase();
  if (!q) return pizzas;
  return pizzas.filter(p => p.name.toLowerCase().includes(q));
}
