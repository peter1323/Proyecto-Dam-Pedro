package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Partidos;
import java.time.LocalDate;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperinscripartido {

  /**
   * Metodo para comprobar si un partido se puede inscribir
   * @param local el equipo que juega en casa
   * @param visitante el equipo rival
   * @param fecha el dia del partido
   * @param puntosLocal puntos del equipo de casa
   * @param puntosVisitante puntos del rival
   * @return devuelve el motivo por el que no se puede, o null si esta bien
   */
  public String revisarPartido(Equipo local, Equipo visitante, LocalDate fecha, int puntosLocal, int puntosVisitante) {
    if (local == null) {
      return "Antes de inscribir partidos tienes que inscribir tu equipo";
    }
    if (visitante == null) {
      return "Elige un rival";
    }
    if (local.equals(visitante)) {
      return "Un equipo no puede jugar contra sí mismo";
    }
    if (fecha.isAfter(LocalDate.now())) {
      return "La fecha del partido no puede ser futura";
    }
    if (puntosLocal < 0 || puntosVisitante < 0) {
      return "Los puntos no pueden ser negativos";
    }
    if (puntosLocal == puntosVisitante) {
      return "En baloncesto no hay empates, escribe el resultado después de la prórroga";
    }
    return null;
  }

  /**
   * Metodo para inscribir un partido que ha jugado en casa el equipo del usuario
   * @param visitante el equipo rival
   * @param fecha el dia del partido
   * @param puntosLocal puntos del equipo de casa
   * @param puntosVisitante puntos del rival
   * @return true si se ha guardado, false si falla o el partido no es valido
   */
  public boolean inscribirPartido(Equipo visitante, LocalDate fecha, int puntosLocal, int puntosVisitante) {
    Equipo local = sqlhelpercomun.obtenerEquipo();
    if (revisarPartido(local, visitante, fecha, puntosLocal, puntosVisitante) != null) {
      return false;
    }
    Partidos partido = new Partidos(local, visitante, fecha, puntosLocal, puntosVisitante);
    return sqlhelpercomun.guardarCambio(session -> session.save(partido));
  }
}
