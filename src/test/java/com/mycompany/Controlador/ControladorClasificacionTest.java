package com.mycompany.Controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mycompany.Modelo.Clasificacion;
import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Partidos;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ControladorClasificacionTest {

  private final Equipo lakers = crearEquipo(1, "Lakers");
  private final Equipo bulls = crearEquipo(2, "Bulls");
  private final Equipo celtics = crearEquipo(3, "Celtics");
  private final Equipo suns = crearEquipo(4, "Suns");

  @Test
  void ordenaPorPuntosYDespuesPorDiferencia() {
    // Los tres acaban con 1 ganado y 1 perdido: Bulls +20, Celtics 0 y Lakers -20
    List<Clasificacion> tabla = ControladorClasificacion.calcular(List.of(lakers, bulls, celtics, suns), List.of(
      partido(lakers, bulls, 80, 70),
      partido(celtics, lakers, 90, 60),
      partido(bulls, celtics, 100, 70)));

    assertEquals(List.of("Bulls", "Celtics", "Lakers", "Suns"), tabla.stream().map(Clasificacion::getEquipo).toList());

    Clasificacion lider = tabla.get(0);
    assertEquals(2, lider.getJugados());
    assertEquals(1, lider.getGanados());
    assertEquals(1, lider.getPerdidos());
    assertEquals(170, lider.getAFavor());
    assertEquals(150, lider.getEnContra());
    assertEquals(20, lider.getDiferencia());
    assertEquals(3, lider.getPuntos());
  }

  @Test
  void elEquipoQueNoHaJugadoSaleConCeros() {
    Clasificacion fila = ControladorClasificacion.calcular(List.of(suns), List.of()).get(0);

    assertEquals("Suns", fila.getEquipo());
    assertEquals(0, fila.getJugados());
    assertEquals(0, fila.getPuntos());
  }

  private static Equipo crearEquipo(int id, String nombre) {
    Equipo equipo = new Equipo();
    equipo.setIdEquipo(id);
    equipo.setNombreEquipo(nombre);
    return equipo;
  }

  private static Partidos partido(Equipo local, Equipo visitante, int puntosLocal, int puntosVisitante) {
    return new Partidos(local, visitante, LocalDate.of(2024, 1, 1), puntosLocal, puntosVisitante);
  }
}
