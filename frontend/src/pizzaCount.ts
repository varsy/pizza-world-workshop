export function formatPizzaCount(count: number): string {
  return `${count} ${count === 1 ? 'pizza' : 'pizzas'}`;
}
