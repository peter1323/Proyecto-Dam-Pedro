package com.mycompany.Controlador;

import com.mycompany.Modelo.Entrenadores;
import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Jugadores;
import com.mycompany.Modelo.Usuarios;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Codigo que comparten los demas sqlhelper: consultas del usuario que ha
 * iniciado sesion y guardado de cambios
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelpercomun {

  /**
   * Metodo para obtener el usuario que ha iniciado sesion
   * @return devuelve el usuario, o null si no se encuentra
   */
  public static Usuarios obtenerUsuario() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Usuarios u WHERE u.usuario = :usuario", Usuarios.class)
        .setParameter("usuario", SesionUsuario.getUsuario())
        .uniqueResult();
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Metodo para saber si el usuario que ha iniciado sesion es administrador
   * @return true si lo es
   */
  public static boolean esAdministrador() {
    Usuarios usuario = obtenerUsuario();
    return usuario != null && usuario.isAdministrador();
  }

  /**
   * Metodo para obtener el equipo del usuario que ha iniciado sesion
   * @return devuelve el equipo, o null si todavia no tiene
   */
  public static Equipo obtenerEquipo() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Equipo e WHERE e.usuarios.usuario = :usuario", Equipo.class)
        .setParameter("usuario", SesionUsuario.getUsuario())
        .uniqueResult();
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Metodo para obtener los jugadores del equipo del usuario que ha iniciado sesion
   * @return devuelve los jugadores ordenados por dorsal, o una lista vacia si no hay
   */
  public static List<Jugadores> obtenerJugadores() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Jugadores j WHERE j.equipo.usuarios.usuario = :usuario ORDER BY j.dorsal", Jugadores.class)
        .setParameter("usuario", SesionUsuario.getUsuario())
        .list();
    } catch (Exception e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(null, "No se puede conectar con la base de datos", "Error", JOptionPane.ERROR_MESSAGE);
      return List.of();
    }
  }

  /**
   * Metodo para obtener el entrenador del equipo del usuario que ha iniciado sesion
   * @return devuelve el entrenador, o null si todavia no tiene
   */
  public static Entrenadores obtenerEntrenador() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Entrenadores e WHERE e.equipo.usuarios.usuario = :usuario", Entrenadores.class)
        .setParameter("usuario", SesionUsuario.getUsuario())
        .uniqueResult();
    } catch (Exception e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(null, "No se puede conectar con la base de datos", "Error", JOptionPane.ERROR_MESSAGE);
      return null;
    }
  }

  /**
   * Metodo para guardar un cambio en la base de datos. Si algo falla se deshace entero
   * @param cambio lo que hay que hacer con la sesion (actualizar, borrar...)
   * @return true si se ha guardado el cambio
   */
  public static boolean guardarCambio(Consumer<Session> cambio) {
    Session session = HibernateUtil.getSessionFactory().openSession();
    Transaction transaction = null;

    try {
      // Comenzar la transacción
      transaction = session.beginTransaction();
      cambio.accept(session);
      transaction.commit();
      return true;
    } catch (Exception e) {
      if (transaction != null) {
        // Rollback en caso de error
        transaction.rollback();
      }
      e.printStackTrace();
      return false;
    } finally {
      session.close();
    }
  }
}
