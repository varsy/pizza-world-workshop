import { test } from 'node:test';
import assert from 'node:assert/strict';
import { filterPizzasByName } from '../src/pizzaSearch.ts';

const pizzas = [{ name: 'Margherita' }, { name: 'Pepperoni' }, { name: 'Diavola' }];

test('returns all pizzas for an empty query', () => {
  assert.deepEqual(filterPizzasByName(pizzas, '  '), pizzas);
});

test('matches part of the name case-insensitively', () => {
  assert.deepEqual(filterPizzasByName(pizzas, 'pEPP'), [{ name: 'Pepperoni' }]);
});

test('returns nothing when no name matches', () => {
  assert.deepEqual(filterPizzasByName(pizzas, 'hawaii'), []);
});
