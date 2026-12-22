package com.mycompany.Controlador;

import com.mycompany.Modelo.Partidos;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperborrarpartido {

  /**
   * Metodo para borrar un partido. Solo puede hacerlo el equipo que jugo en casa
   * @param partido el partido a borrar
   * @return true si se ha borrado, false si falla o el partido es de otro equipo
   */
  public boolean borrarPartido(Partidos partido) {
    if (!partido.getLocal().equals(sqlhelpercomun.obtenerEquipo())) {
      return false;
    }
    return sqlhelpercomun.guardarCambio(session -> session.delete(partido));
  }
}
