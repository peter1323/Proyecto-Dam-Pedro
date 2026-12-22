package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Estadisticas;
import com.mycompany.Modelo.Partidos;
import java.util.List;
import org.hibernate.Session;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperestadisticas {

  /**
   * Metodo para obtener lo que ya se ha apuntado de los jugadores del usuario en un partido
   * @param partido el partido
   * @return devuelve las estadisticas, o una lista vacia si no hay
   */
  public List<Estadisticas> obtenerEstadisticas(Partidos partido) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Estadisticas s JOIN FETCH s.jugador j WHERE s.partido = :partido AND j.equipo = :equipo", Estadisticas.class)
        .setParameter("partido", partido)
        .setParameter("equipo", sqlhelpercomun.obtenerEquipo())
        .list();
    }
  }

  /**
   * Metodo para comprobar si las estadisticas se pueden guardar
   * @param partido el partido
   * @param lista las estadisticas de los jugadores del usuario
   * @return devuelve el motivo por el que no se puede, o null si estan bien
   */
  public String revisarEstadisticas(Partidos partido, List<Estadisticas> lista) {
    Equipo equipo = sqlhelpercomun.obtenerEquipo();
    boolean esLocal = partido.getLocal().equals(equipo);
    if (!esLocal && !partido.getVisitante().equals(equipo)) {
      return "Solo puedes anotar las estadísticas de los partidos de tu equipo";
    }

    int total = 0;
    for (Estadisticas e : lista) {
      if (!e.getJugador().getEquipo().equals(equipo)) {
        return "Solo puedes anotar las estadísticas de tus jugadores";
      }
      if (e.getPuntos() < 0 || e.getRebotes() < 0 || e.getAsistencias() < 0) {
        return "Los números no pueden ser negativos";
      }
      total += e.getPuntos();
    }

    int puntosEquipo = esLocal ? partido.getPuntosLocal() : partido.getPuntosVisitante();
    if (total > puntosEquipo) {
      return "Tus jugadores suman " + total + " puntos, pero el equipo metió " + puntosEquipo;
    }
    return null;
  }

  /**
   * Metodo para guardar las estadisticas de un partido. Sustituyen a las que hubiera antes
   * @param partido el partido
   * @param lista las estadisticas de los jugadores que han jugado
   * @return true si se han guardado, false si fallan o no son validas
   */
  public boolean guardarEstadisticas(Partidos partido, List<Estadisticas> lista) {
    if (revisarEstadisticas(partido, lista) != null) {
      return false;
    }
    Equipo equipo = sqlhelpercomun.obtenerEquipo();
    return sqlhelpercomun.guardarCambio(session -> {
      session.createQuery("DELETE FROM Estadisticas s WHERE s.partido = :partido AND s.jugador IN (SELECT j FROM Jugadores j WHERE j.equipo = :equipo)")
        .setParameter("partido", partido)
        .setParameter("equipo", equipo)
        .executeUpdate();
      for (Estadisticas e : lista) {
        session.save(e);
      }
    });
  }
}
