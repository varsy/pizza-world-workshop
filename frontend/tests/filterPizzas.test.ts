import { test } from 'node:test';
import assert from 'node:assert/strict';
import { filterPizzas } from '../src/filterPizzas.ts';

const pizzas = [
  { id: 1, name: 'Margherita', description: '', price: 12, size: '30 cm' },
  { id: 2, name: 'Pepperoni', description: '', price: 13, size: '30 cm' },
  { id: 3, name: 'Quattro Formaggi', description: '', price: 15, size: '30 cm' },
];

test('empty query returns all pizzas', () => {
  assert.equal(filterPizzas(pizzas, '').length, 3);
  assert.equal(filterPizzas(pizzas, '   ').length, 3);
});

test('matches part of the name case-insensitively', () => {
  assert.deepEqual(filterPizzas(pizzas, 'MARG').map(p => p.name), ['Margherita']);
  assert.deepEqual(filterPizzas(pizzas, 'formag').map(p => p.name), ['Quattro Formaggi']);
});

test('returns nothing when no name matches', () => {
  assert.deepEqual(filterPizzas(pizzas, 'sushi'), []);
});
