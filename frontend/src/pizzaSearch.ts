import type { Pizza } from './types';

/** Pizzas whose name contains `query` (case-insensitive). A blank query returns every pizza. */
export function filterPizzasByName(pizzas: Pizza[], query: string): Pizza[] {
  const needle = query.trim().toLowerCase();
  if (!needle) return pizzas;
  return pizzas.filter(pizza => pizza.name.toLowerCase().includes(needle));
}
