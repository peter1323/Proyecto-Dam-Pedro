package com.mycompany.Controlador;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class ValidadorTexto {

  /**
   * Metodo para comprobar los textos que escribe el usuario antes de guardarlos
   * @param maximo cuantas letras caben como mucho en la base de datos
   * @param textos los textos escritos
   * @return devuelve el motivo por el que alguno no vale, o null si estan bien
   */
  public static String revisarTextos(int maximo, String... textos) {
    for (String texto : textos) {
      if (texto.isBlank()) {
        return "Por favor, completa todos los campos";
      }
      if (texto.length() > maximo) {
        return "Has escrito un texto demasiado largo, el máximo son " + maximo + " letras";
      }
      // Las ventanas de Java interpretan como codigo los textos que empiezan por <html>
      if (texto.contains("<")) {
        return "No se puede usar el símbolo <";
      }
    }
    return null;
  }
}
