import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { guardiaSesion } from './guardia-sesion';

describe('guardiaSesion', () => {
  it('redirige al login cuando no hay sesión', () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });

    const resultado = TestBed.runInInjectionContext(() =>
      guardiaSesion({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    );

    expect((resultado as UrlTree).toString()).toBe('/login');
  });
});
