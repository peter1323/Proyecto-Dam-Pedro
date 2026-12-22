package com.mycompany.Controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.Modelo.Entrenadores;
import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Estadisticas;
import com.mycompany.Modelo.Jugadores;
import com.mycompany.Modelo.Partidos;
import com.mycompany.Modelo.Usuarios;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Prueba los sqlhelper contra una base de datos en memoria
 */
class BaseDeDatosTest {

  private final sqlhelperloginregister registro = new sqlhelperloginregister();
  private final sqlhelperlogin login = new sqlhelperlogin();
  private final ControladorEmail controladorEmail = new ControladorEmail();

  @BeforeEach
  void prepararDatos() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      session.beginTransaction();
      for (String tabla : List.of("Estadisticas", "Partidos", "Jugadores", "Entrenadores", "Equipo", "Usuarios")) {
        session.createQuery("DELETE FROM " + tabla).executeUpdate();
      }
      session.getTransaction().commit();
    }
    assertTrue(registro.introducirUsuario("ana", "clave1", "ana@correo.com", "Ana", "Garcia"));
    SesionUsuario.setUsuario("ana");
  }

  @Test
  void detectaUsuarioOEmailRepetido() {
    assertTrue(registro.verificarCredenciales("ana", "otro@correo.com"));
    assertTrue(registro.verificarCredenciales("otro", "ana@correo.com"));
    // Sin distinguir mayusculas
    assertTrue(registro.verificarCredenciales("ANA", "otro@correo.com"));
    assertFalse(registro.verificarCredenciales("otro", "otro@correo.com"));
  }

  @Test
  void noDiceQueGuardaUnUsuarioRepetido() {
    assertFalse(registro.introducirUsuario("ana", "clave2", "otro@correo.com", "Ana", "Lopez"));
  }

  @Test
  void guardaLaContrasenaCifrada() {
    String guardada = login.obtenerContrasenaDeUsuario("ana");

    assertFalse(guardada.contains("clave1"));
    assertTrue(login.verificarContrasena("clave1", guardada));
    assertFalse(login.verificarContrasena("mala", guardada));
  }

  @Test
  void cambiaLaContrasenaPorEmail() {
    assertTrue(controladorEmail.actualizarContrasena("ana@correo.com", "nueva"));
    assertTrue(login.verificarContrasena("nueva", login.obtenerContrasenaDeUsuario("ana")));
    assertFalse(controladorEmail.actualizarContrasena("nadie@correo.com", "nueva"));
  }

  @Test
  void generaContrasenasDelTamanoPedido() {
    for (int i = 0; i < 100; i++) {
      int longitud = controladorEmail.generarContrasena(8, 20).length();
      assertTrue(longitud >= 8 && longitud <= 20);
    }
  }

  @Test
  void cadaUsuarioVeSoloSuEquipo() {
    assertNull(sqlhelpercomun.obtenerEquipo());
    guardarEquipoConJugador("Lakers", "Pau", 16);

    assertEquals("Lakers", sqlhelpercomun.obtenerEquipo().getNombreEquipo());

    SesionUsuario.setUsuario("otro");
    assertNull(sqlhelpercomun.obtenerEquipo());
  }

  @Test
  void cuentaJugadoresYDetectaDorsalRepetido() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    sqlhelperinscrijugador jugadores = new sqlhelperinscrijugador();

    assertEquals(1, jugadores.obtenerConteoJugadoresPorEquipo());
    assertTrue(jugadores.verificarDorsalRepetido(16));
    assertFalse(jugadores.verificarDorsalRepetido(17));
  }

  @Test
  void lasTablasSePuedenLeerConLaSesionCerrada() {
    guardarEquipoConJugador("Lakers", "Pau", 16);

    assertTrue(sqlhelpertablas.selectEquipos().get(0).getEntrenadoreses().isEmpty());
    assertEquals("Lakers", sqlhelpertablas.selectjugadores().get(0).getEquipo().getNombreEquipo());
  }

  @Test
  void actualizaYBorraUnJugador() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    Jugadores jugador = sqlhelpercomun.obtenerJugadores().get(0);

    assertTrue(new sqlhelperactujugador().actualizarJugador(jugador, "Marc", 33));
    jugador = sqlhelpercomun.obtenerJugadores().get(0);
    assertEquals("Marc", jugador.getNombrejugador());
    assertEquals(33, jugador.getDorsal());

    assertTrue(new sqlhelperborrarjugador().borrarJugador(jugador));
    assertTrue(sqlhelpercomun.obtenerJugadores().isEmpty());
    assertEquals("Lakers", sqlhelpercomun.obtenerEquipo().getNombreEquipo());
  }

  @Test
  void actualizaYBorraElEntrenador() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    assertNull(sqlhelpercomun.obtenerEntrenador());
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      session.beginTransaction();
      session.save(new Entrenadores(sqlhelpercomun.obtenerEquipo(), "Phil", "oro", "morado"));
      session.getTransaction().commit();
    }

    assertTrue(new sqlhelperactuentrenador().actualizarEntrenador(sqlhelpercomun.obtenerEntrenador(), "Pat", "blanco", "negro"));
    assertEquals("Pat", sqlhelpercomun.obtenerEntrenador().getNombreCompletoentrenador());
    assertEquals("negro", sqlhelpercomun.obtenerEntrenador().getCvisitanteColor());

    assertTrue(new sqlhelperborrarentrenador().borrarEntrenador(sqlhelpercomun.obtenerEntrenador()));
    assertNull(sqlhelpercomun.obtenerEntrenador());
  }

  @Test
  void soloCambiaLaContrasenaSiLaActualEsCorrecta() {
    assertFalse(login.cambiarContrasena("mala", "nueva"));
    assertTrue(login.verificarContrasena("clave1", login.obtenerContrasenaDeUsuario("ana")));

    assertTrue(login.cambiarContrasena("clave1", "nueva"));
    assertTrue(login.verificarContrasena("nueva", login.obtenerContrasenaDeUsuario("ana")));
  }

  @Test
  void noDejaPonerElDorsalDeOtroJugador() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    Jugadores marc = new Jugadores();
    marc.setEquipo(sqlhelpercomun.obtenerEquipo());
    marc.setNombrejugador("Marc");
    marc.setDorsal(33);
    assertTrue(sqlhelpercomun.guardarCambio(session -> session.save(marc)));
    sqlhelperactujugador actualizar = new sqlhelperactujugador();

    assertFalse(actualizar.actualizarJugador(marc, "Marc", 16));
    assertEquals(33, sqlhelpercomun.obtenerJugadores().get(1).getDorsal());
    // Con su propio dorsal si puede cambiar el nombre
    assertTrue(actualizar.actualizarJugador(marc, "Marcos", 33));
  }

  @Test
  void soloGuardaPartidosValidosYLosBorraElDeCasaOElAdministrador() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    Equipo lakers = sqlhelpercomun.obtenerEquipo();
    assertTrue(registro.introducirUsuario("bea", "clave1", "bea@correo.com", "Bea", "Lopez"));
    SesionUsuario.setUsuario("bea");
    guardarEquipoConJugador("Bulls", "Toni", 7);
    Equipo bulls = sqlhelpercomun.obtenerEquipo();
    SesionUsuario.setUsuario("ana");
    sqlhelperinscripartido inscribir = new sqlhelperinscripartido();
    LocalDate fecha = LocalDate.of(2024, 2, 29);

    assertFalse(inscribir.inscribirPartido(null, fecha, 80, 70));
    assertFalse(inscribir.inscribirPartido(lakers, fecha, 80, 70));
    assertFalse(inscribir.inscribirPartido(bulls, fecha, 80, 80));
    assertFalse(inscribir.inscribirPartido(bulls, fecha, -1, 80));
    assertFalse(inscribir.inscribirPartido(bulls, LocalDate.now().plusDays(1), 80, 70));
    assertTrue(inscribir.inscribirPartido(bulls, fecha, 80, 70));
    // El mismo partido no se puede inscribir dos veces
    assertFalse(inscribir.inscribirPartido(bulls, fecha, 90, 70));

    List<Partidos> partidos = sqlhelpertablas.selectPartidos();
    assertEquals(1, partidos.size());
    assertEquals(fecha, partidos.get(0).getFecha());
    assertEquals("Bulls", partidos.get(0).getVisitante().getNombreEquipo());

    SesionUsuario.setUsuario("bea");
    assertFalse(new sqlhelperborrarpartido().borrarPartido(partidos.get(0)));
    SesionUsuario.setUsuario("ana");
    assertTrue(new sqlhelperborrarpartido().borrarPartido(partidos.get(0)));
    assertTrue(sqlhelpertablas.selectPartidos().isEmpty());

    // El administrador puede borrar el partido de otro equipo
    assertTrue(inscribir.inscribirPartido(bulls, fecha, 80, 70));
    sqlhelpercomun.guardarCambio(session -> session.createQuery("UPDATE Usuarios SET administrador = true WHERE usuario = 'bea'").executeUpdate());
    SesionUsuario.setUsuario("bea");
    assertTrue(new sqlhelperborrarpartido().borrarPartido(sqlhelpertablas.selectPartidos().get(0)));
  }

  @Test
  void elPrimerUsuarioEsElAdministrador() {
    assertTrue(sqlhelpercomun.obtenerUsuario().isAdministrador());

    assertTrue(registro.introducirUsuario("bea", "clave1", "bea@correo.com", "Bea", "Lopez"));
    SesionUsuario.setUsuario("bea");
    assertFalse(sqlhelpercomun.obtenerUsuario().isAdministrador());
  }

  @Test
  void soloElAdministradorRestableceContrasenasDeOtros() {
    assertTrue(registro.introducirUsuario("bea", "clave1", "bea@correo.com", "Bea", "Lopez"));
    sqlhelperrestablecer restablecer = new sqlhelperrestablecer();
    Usuarios ana = sqlhelpercomun.obtenerUsuario();
    SesionUsuario.setUsuario("bea");
    Usuarios bea = sqlhelpercomun.obtenerUsuario();

    assertFalse(restablecer.restablecerContrasena(ana, "robada"));
    assertTrue(login.verificarContrasena("clave1", login.obtenerContrasenaDeUsuario("ana")));

    SesionUsuario.setUsuario("ana");
    assertFalse(restablecer.restablecerContrasena(ana, "nueva"));
    assertTrue(restablecer.restablecerContrasena(bea, "nueva"));
    assertTrue(login.verificarContrasena("nueva", login.obtenerContrasenaDeUsuario("bea")));
  }

  @Test
  void soloUnAdministradorPuedeNombrarAOtro() {
    assertTrue(registro.introducirUsuario("bea", "clave1", "bea@correo.com", "Bea", "Lopez"));
    sqlhelpernombraradmin nombrar = new sqlhelpernombraradmin();
    SesionUsuario.setUsuario("bea");
    Usuarios bea = sqlhelpercomun.obtenerUsuario();

    assertFalse(nombrar.nombrarAdministrador(bea));
    assertFalse(sqlhelpercomun.esAdministrador());

    SesionUsuario.setUsuario("ana");
    assertTrue(nombrar.nombrarAdministrador(bea));
    SesionUsuario.setUsuario("bea");
    assertTrue(sqlhelpercomun.esAdministrador());
    // El segundo administrador puede ayudar al primero si olvida la suya
    SesionUsuario.setUsuario("ana");
    Usuarios ana = sqlhelpercomun.obtenerUsuario();
    SesionUsuario.setUsuario("bea");
    assertTrue(new sqlhelperrestablecer().restablecerContrasena(ana, "nueva"));
  }

  @Test
  void anotaEstadisticasSoloDeSuEquipoYSinPasarseDelResultado() {
    guardarEquipoConJugador("Lakers", "Pau", 16);
    assertTrue(registro.introducirUsuario("bea", "clave1", "bea@correo.com", "Bea", "Lopez"));
    SesionUsuario.setUsuario("bea");
    guardarEquipoConJugador("Bulls", "Toni", 7);
    Equipo bulls = sqlhelpercomun.obtenerEquipo();
    Jugadores toni = sqlhelpercomun.obtenerJugadores().get(0);
    SesionUsuario.setUsuario("ana");
    Jugadores pau = sqlhelpercomun.obtenerJugadores().get(0);
    assertTrue(new sqlhelperinscripartido().inscribirPartido(bulls, LocalDate.of(2024, 1, 1), 80, 70));
    Partidos partido = sqlhelpertablas.selectPartidos().get(0);
    sqlhelperestadisticas estadisticas = new sqlhelperestadisticas();

    assertFalse(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, pau, 81, 0, 0))));
    assertFalse(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, pau, -1, 0, 0))));
    assertFalse(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, toni, 10, 0, 0))));
    assertTrue(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, pau, 20, 5, 3))));
    // Guardar otra vez corrige lo anterior, no lo suma
    assertTrue(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, pau, 25, 5, 3))));

    // El visitante apunta los suyos sin borrar los del otro equipo
    SesionUsuario.setUsuario("bea");
    assertFalse(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, toni, 71, 0, 0))));
    assertTrue(estadisticas.guardarEstadisticas(partido, List.of(new Estadisticas(partido, toni, 10, 1, 1))));

    List<Object[]> totales = sqlhelpertablas.selectEstadisticas();
    assertEquals(2, totales.size());
    assertEquals("Pau", totales.get(0)[0]);
    assertEquals(25L, totales.get(0)[3]);

    // Al borrar un jugador o el partido se borran sus estadisticas
    assertTrue(new sqlhelperborrarjugador().borrarJugador(toni));
    assertEquals(1, sqlhelpertablas.selectEstadisticas().size());
    SesionUsuario.setUsuario("ana");
    assertTrue(new sqlhelperborrarpartido().borrarPartido(partido));
    assertTrue(sqlhelpertablas.selectEstadisticas().isEmpty());
  }

  private void guardarEquipoConJugador(String nombreEquipo, String nombreJugador, int dorsal) {
    Equipo equipo = new Equipo();
    equipo.setUsuarios(sqlhelpercomun.obtenerUsuario());
    equipo.setNombreEquipo(nombreEquipo);
    equipo.setCiudad("Los Angeles");
    equipo.setEstadio("Staples");

    Jugadores jugador = new Jugadores();
    jugador.setEquipo(equipo);
    jugador.setNombrejugador(nombreJugador);
    jugador.setDorsal(dorsal);

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      session.beginTransaction();
      session.save(equipo);
      session.save(jugador);
      session.getTransaction().commit();
    }
  }
}
