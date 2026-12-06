import { test } from 'node:test';
import assert from 'node:assert/strict';
import { filterPizzasByName } from '../src/pizzaSearch.ts';
import { mockPizzas } from '../src/mockPizzas.ts';

const names = (query: string) => filterPizzasByName(mockPizzas, query).map(p => p.name);

test('returns all pizzas for an empty or blank query', () => {
  assert.equal(filterPizzasByName(mockPizzas, '').length, mockPizzas.length);
  assert.equal(filterPizzasByName(mockPizzas, '   ').length, mockPizzas.length);
});

test('matches part of the name', () => {
  assert.deepEqual(names('marg'), ['Margherita']);
  assert.deepEqual(names('a'), mockPizzas.filter(p => p.name.toLowerCase().includes('a')).map(p => p.name));
});

test('matches case-insensitively and ignores surrounding spaces', () => {
  assert.deepEqual(names('  PEPPER '), ['Pepperoni']);
  assert.deepEqual(names('quattro formaggi'), ['Quattro Formaggi']);
});

test('returns nothing when no name matches', () => {
  assert.deepEqual(names('pineapple'), []);
});

test('searches by name only, not description', () => {
  assert.deepEqual(names('basil'), []);
});
