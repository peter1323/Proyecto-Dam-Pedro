package com.mycompany.Controlador;

/**
 * Guarda en memoria el nombre del usuario que ha iniciado sesion, para que lo
 * usen los demas controladores y vistas
 *
 * @author Pedro Garcia Vicente
 */
public class SesionUsuario {

  private static String usuario = "";

  /**
   * @return nombre del usuario logeado, o vacio si no hay ninguno
   */
  public static String getUsuario() {
    return usuario;
  }

  /**
   * @param nuevoUsuario nombre del usuario que inicia sesion, o vacio al cerrarla
   */
  public static void setUsuario(String nuevoUsuario) {
    usuario = nuevoUsuario;
  }
}
