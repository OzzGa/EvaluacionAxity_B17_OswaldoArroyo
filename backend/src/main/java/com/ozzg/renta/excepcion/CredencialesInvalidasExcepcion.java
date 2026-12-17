package com.ozzg.renta.excepcion;

public class CredencialesInvalidasExcepcion extends RuntimeException {

    public CredencialesInvalidasExcepcion() {
        super("Número de empleado o contraseña incorrectos");
    }
}
