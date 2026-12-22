package com.mycompany.Controlador;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorEmailTest {

  private final ValidadorEmail validador = new ValidadorEmail();

  @Test
  void aceptaEmailsCorrectos() {
    assertTrue(validador.validarEmail("ana@correo.com"));
    assertTrue(validador.validarEmail("ana.garcia@educa.correo.es"));
  }

  @Test
  void rechazaEmailsIncorrectos() {
    assertFalse(validador.validarEmail("ana"));
    assertFalse(validador.validarEmail("ana@correo"));
    assertFalse(validador.validarEmail("@correo.com"));
  }
}
