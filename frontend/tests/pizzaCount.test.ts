import { test } from 'node:test';
import assert from 'node:assert/strict';
import { formatPizzaCount } from '../src/pizzaCount.ts';

test('uses the singular for one pizza', () => {
  assert.equal(formatPizzaCount(1), '1 pizza');
});

test('uses the plural for several pizzas', () => {
  assert.equal(formatPizzaCount(12), '12 pizzas');
  assert.equal(formatPizzaCount(2), '2 pizzas');
});

test('uses the plural for zero pizzas', () => {
  assert.equal(formatPizzaCount(0), '0 pizzas');
});
