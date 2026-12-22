/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Jugadores;
import java.util.List;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperactujugador {

    /**
     * Este metdo es para actualizar el equipo
     * @param nombreJugador el nombre del jugador
     * @param nuevoNombre el nuevo nombre a cambiar
     */
  public void actualizarJugador(String nombreJugador, String nuevoNombre) {
    Transaction transaction = null;
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session session = sessionFactory.openSession();

    try {
      // Comenzar la transacción
      transaction = session.beginTransaction();

      // Obtener el equipo por ID
      Equipo equipo = sqlhelpercomun.obtenerEquipo();

      if (equipo != null) {
        // Obtener el jugador por nombre y perteneciente al equipo
        List<Jugadores> encontrados = findJugadoresByNombreYEquipo(nombreJugador, equipo);
        Jugadores jugador = encontrados.isEmpty() ? null : encontrados.get(0);
        // Si hay varios con el mismo nombre, el usuario elige por dorsal
        if (encontrados.size() > 1) {
          Object dorsal = JOptionPane.showInputDialog(null, "Hay varios jugadores con ese nombre. Elige el dorsal:", "Actualizar jugador",
            JOptionPane.QUESTION_MESSAGE, null, encontrados.stream().map(Jugadores::getDorsal).toArray(), jugador.getDorsal());
          if (dorsal == null) {
            return;
          }
          jugador = encontrados.stream().filter(j -> dorsal.equals(j.getDorsal())).findFirst().get();
        }

        if (jugador != null) {
          // Actualizar el nombre del jugador
          jugador.setNombrejugador(nuevoNombre);

          // Guardar los cambios en la base de datos
          session.update(jugador);
          transaction.commit();
          JOptionPane.showMessageDialog(null, "Jugador actualizado");
        } else {
          JOptionPane.showMessageDialog(null, "Jugador no encontrado en el equipo especificado.");
        }
      } else {
        JOptionPane.showMessageDialog(null, "Equipo no encontrado.");
      }
    } catch (Exception e) {
      // Manejar cualquier excepción
      if (transaction != null) {
        transaction.rollback();
      }
      e.printStackTrace();
    } finally {
      // Cerrar la transacción y la sesión de Hibernate
      if (session != null) {
        if (transaction != null && transaction.isActive()) {
          transaction.rollback();
        }
        session.close();
      }
    }
  }
  
    /**
     * Metodo para buscar jugador de un equipo
     * @param nombreJugador nombre jugador
     * @param equipo el equipo en el que buscar
     * @return devuelve los jugadores con ese nombre
     */
  private List<Jugadores> findJugadoresByNombreYEquipo(String nombreJugador, Equipo equipo) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      CriteriaBuilder builder = session.getCriteriaBuilder();
      CriteriaQuery<Jugadores> criteria = builder.createQuery(Jugadores.class);
      Root<Jugadores> root = criteria.from(Jugadores.class);

      criteria.select(root)
        .where(builder.equal(root.get("nombrejugador"), nombreJugador),
          builder.equal(root.get("equipo"), equipo));

      return session.createQuery(criteria).list();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return List.of();
  }
}
