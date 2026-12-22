/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Jugadores;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperinscrijugador {

  /**
   * Metodo para inscribir jugadores
   *
   * @param nombreJugador nombre del jugador a inscribir
   * @param dorsal dorsal del jugador
   */
  public void inscribirJugador(String nombreJugador, int dorsal) {
    // Obtener el equipo utilizando el idEquipo proporcionado
    Equipo equipo = sqlhelpercomun.obtenerEquipo();

    if (equipo != null) {
      Transaction transaction = null;
      SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
      Session session = sessionFactory.openSession();

      try {
        // Comenzar transacción
        transaction = session.beginTransaction();

        // Crear un objeto Jugador con los parámetros proporcionados
        Jugadores jugador = new Jugadores();
        jugador.setEquipo(equipo);
        jugador.setNombrejugador(nombreJugador);
        jugador.setDorsal(dorsal);

        // Guardar el jugador en la base de datos
        session.save(jugador);

        // Commit de la transacción
        transaction.commit();

        JOptionPane.showMessageDialog(null, "Jugador inscrito.");
      } catch (Exception e) {
        if (transaction != null) {
          // Rollback en caso de error
          transaction.rollback();
          JOptionPane.showMessageDialog(null, "No se ha podido inscribir el jugador.");
        }
        e.printStackTrace();
      } finally {
        session.close();
      }
    } else {

      JOptionPane.showMessageDialog(null, "Antes tienes que inscribir tu equipo.");
    }
  }

  /**
   * Metodo para obtener cuantos jugadores tiene un equipo
   *
   * @return devuelve el numero de jugadores
   */
  public long obtenerConteoJugadoresPorEquipo() {
    Equipo equipo = sqlhelpercomun.obtenerEquipo();
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session sesion = sessionFactory.openSession();

    try {
      String hql = "SELECT COUNT(*) FROM Jugadores WHERE equipo = :equipo";
      Query<Long> query = sesion.createQuery(hql, Long.class);
      query.setParameter("equipo", equipo);
      return query.uniqueResult();
    } catch (Exception e) {
      e.printStackTrace();

      return -1;
    } finally {
      sesion.close();
    }
  }

  /**
   * Metodo para verificar si ya en tu equipo hay un jugador con ese dorsal
   *
   * @param dorsal
   * @return devulve true o false si existe o no
   */
  public boolean verificarDorsalRepetido(int dorsal) {
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session sesion = sessionFactory.openSession();
    Equipo equipo = sqlhelpercomun.obtenerEquipo();
    try {
      String hql = "SELECT COUNT(*) FROM Jugadores WHERE dorsal = :dorsal AND equipo = :equipo";
      Query<Long> query = sesion.createQuery(hql, Long.class);
      query.setParameter("dorsal", dorsal);
      query.setParameter("equipo", equipo);

      Long count = query.uniqueResult();
      return count != null && count >= 1;
    } catch (Exception e) {
      e.printStackTrace();
      // Manejar la excepción si es necesario
      return false;
    } finally {
      sesion.close();
    }
  }
}
