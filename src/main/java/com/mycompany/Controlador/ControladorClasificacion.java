package com.mycompany.Controlador;

import com.mycompany.Modelo.Clasificacion;
import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Partidos;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class ControladorClasificacion {

  /**
   * Metodo para calcular la clasificacion a partir de los partidos jugados
   * @param equipos todos los equipos, tambien salen los que no han jugado
   * @param partidos todos los partidos
   * @return devuelve las filas ordenadas, primero el lider
   */
  public static List<Clasificacion> calcular(List<Equipo> equipos, List<Partidos> partidos) {
    Map<Integer, Clasificacion> filas = new HashMap<>();
    for (Equipo e : equipos) {
      obtenerFila(filas, e);
    }
    for (Partidos p : partidos) {
      obtenerFila(filas, p.getLocal()).sumarPartido(p.getPuntosLocal(), p.getPuntosVisitante());
      obtenerFila(filas, p.getVisitante()).sumarPartido(p.getPuntosVisitante(), p.getPuntosLocal());
    }

    List<Clasificacion> clasificacion = new ArrayList<>(filas.values());
    // shortcut: los empates se deciden por diferencia de puntos, cambiarlo si se quiere mirar antes el resultado entre ellos
    clasificacion.sort(Comparator.comparingInt(Clasificacion::getPuntos)
      .thenComparingInt(Clasificacion::getDiferencia)
      .thenComparingInt(Clasificacion::getAFavor)
      .reversed()
      .thenComparing(Clasificacion::getEquipo));
    return clasificacion;
  }

  /**
   * Metodo para obtener la fila de un equipo, si no existe la crea
   * @param filas las filas que ya hay
   * @param equipo el equipo que se busca
   * @return devuelve la fila del equipo
   */
  private static Clasificacion obtenerFila(Map<Integer, Clasificacion> filas, Equipo equipo) {
    return filas.computeIfAbsent(equipo.getIdEquipo(), id -> new Clasificacion(equipo.getNombreEquipo(), equipo.getEscudo()));
  }
}
