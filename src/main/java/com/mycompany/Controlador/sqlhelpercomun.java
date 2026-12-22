package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Usuarios;
import org.hibernate.Session;

/**
 * Consultas que comparten los demas sqlhelper sobre el usuario que ha iniciado
 * sesion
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
}
