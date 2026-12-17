import { fechaLocal } from './fechas';

describe('fechaLocal', () => {
  it('conserva el día local aunque sea de noche', () => {
    expect(fechaLocal(new Date(2026, 0, 5, 23, 30))).toBe('2026-01-05');
  });
});
