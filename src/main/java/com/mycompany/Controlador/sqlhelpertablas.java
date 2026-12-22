/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Jugadores;
import com.mycompany.Modelo.Partidos;
import com.mycompany.Modelo.Usuarios;
import java.util.List;
import javax.swing.JOptionPane;
import org.hibernate.Session;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelpertablas {
/**
 * Metodo para meter en una tabla los equipos y entrenadores mediante relacion
 * @return devuelve una lista de los equipos
 */
  public static List<Equipo> selectEquipos() {
    // Trae tambien los entrenadores para poder cerrar la sesion
    String hql = "SELECT DISTINCT e FROM Equipo e LEFT JOIN FETCH e.entrenadoreses ORDER BY e.idEquipo";
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery(hql, Equipo.class).list();
    }
  }
  
  /**
 * Metodo para meter en una tabla los jugadores de los equipos
 * @return devuelve una lista de los Jugadores
 */
  public static List<Jugadores> selectjugadores() {
    // Trae tambien el equipo para poder cerrar la sesion
    String hql = "FROM Jugadores j JOIN FETCH j.equipo ORDER BY j.idjugador";
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery(hql, Jugadores.class).list();
    }
  }

  /**
   * Metodo para meter en una tabla los partidos de todos los equipos
   * @return devuelve los partidos, primero los mas recientes
   */
  public static List<Partidos> selectPartidos() {
    String hql = "FROM Partidos p JOIN FETCH p.local JOIN FETCH p.visitante ORDER BY p.fecha DESC, p.idpartido DESC";
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery(hql, Partidos.class).list();
    } catch (Exception e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(null, "No se han podido cargar los partidos", "Error", JOptionPane.ERROR_MESSAGE);
      return List.of();
    }
  }

  /**
   * Metodo para obtener todos los usuarios registrados
   * @return devuelve los usuarios ordenados por su nombre de usuario
   */
  public static List<Usuarios> selectUsuarios() {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery("FROM Usuarios u ORDER BY u.usuario", Usuarios.class).list();
    }
  }

  /**
   * Metodo para obtener lo que lleva cada jugador sumando todos sus partidos
   * @return devuelve por cada jugador: nombre, equipo, partidos, puntos, rebotes y asistencias
   */
  public static List<Object[]> selectEstadisticas() {
    String hql = "SELECT j.nombrejugador, e.nombreEquipo, COUNT(s), SUM(s.puntos), SUM(s.rebotes), SUM(s.asistencias) "
      + "FROM Estadisticas s JOIN s.jugador j JOIN j.equipo e "
      + "GROUP BY j.idjugador, j.nombrejugador, e.nombreEquipo ORDER BY SUM(s.puntos) DESC, j.nombrejugador";
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      return session.createQuery(hql, Object[].class).list();
    }
  }
}
