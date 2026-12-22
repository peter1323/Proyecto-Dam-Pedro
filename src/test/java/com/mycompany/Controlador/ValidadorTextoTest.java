package com.mycompany.Controlador;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ValidadorTextoTest {

  @Test
  void aceptaNombresNormales() {
    assertNull(ValidadorTexto.revisarTextos(10, "O'Brien", "Íñigo", "0123456789"));
  }

  @Test
  void rechazaVaciosLargosYCodigo() {
    assertNotNull(ValidadorTexto.revisarTextos(10, "Pau", "   "));
    assertNotNull(ValidadorTexto.revisarTextos(10, "01234567890"));
    assertNotNull(ValidadorTexto.revisarTextos(10, "<html>"));
  }
}
