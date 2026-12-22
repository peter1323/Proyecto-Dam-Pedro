package com.mycompany.Controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.Modelo.Entrenadores;
import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Jugadores;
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
      for (String tabla : List.of("Jugadores", "Entrenadores", "Equipo", "Usuarios")) {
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
