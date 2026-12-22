package com.mycompany.Controlador;

import com.mycompany.Modelo.Partidos;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperborrarpartido {

  /**
   * Metodo para saber si el usuario que ha iniciado sesion puede borrar un partido
   * @param partido el partido que se quiere borrar
   * @return true si su equipo jugo en casa o si es administrador
   */
  public boolean puedeBorrar(Partidos partido) {
    return partido.getLocal().equals(sqlhelpercomun.obtenerEquipo())
      || sqlhelpercomun.esAdministrador();
  }

  /**
   * Metodo para borrar un partido
   * @param partido el partido a borrar
   * @return true si se ha borrado, false si falla o el usuario no puede borrarlo
   */
  public boolean borrarPartido(Partidos partido) {
    if (!puedeBorrar(partido)) {
      return false;
    }
    return sqlhelpercomun.guardarCambio(session -> session.delete(partido));
  }
}
