/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Entrenadores;
import com.mycompany.Modelo.Equipo;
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
public class sqlhelperborrarentrenador {

  /**
   * Este metodo es para borrar un entrenador
   * @param nombreEntrenador nombre entrenador a borrar 
   */
  public void borrarEntrenador(String nombreEntrenador) {
    Transaction transaction = null;
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session session = sessionFactory.openSession();

    try {
      // Comenzar la transacción
      transaction = session.beginTransaction();

      // Obtener el equipo por ID
      Equipo equipo = sqlhelpercomun.obtenerEquipo();

      if (equipo != null) {
        // Obtener el entrenador por nombre y perteneciente al equipo
        Entrenadores entrenador = findEntrenadorByNombreYEquipo(nombreEntrenador, equipo);

        if (entrenador != null) {
          // Borrar el entrenador
          session.delete(entrenador);
          transaction.commit();
          JOptionPane.showMessageDialog(null, "Entrenador borrado correctamente");
        } else {
          JOptionPane.showMessageDialog(null, "Entrenador no encontrado en el equipo especificado.");
        }
      } else {
        JOptionPane.showMessageDialog(null, "Entrenador no encontrado");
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
   * Metodo para buscar entrenador por su nombre y equipo
   * @param nombrenetrenador nombre entrenador
   * @param equipo nombre del equipo
   * @return devuelve el entreandor
   */
  private Entrenadores findEntrenadorByNombreYEquipo(String nombrenetrenador, Equipo equipo) {
    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
      CriteriaBuilder builder = session.getCriteriaBuilder();
      CriteriaQuery<Entrenadores> criteria = builder.createQuery(Entrenadores.class);
      Root<Entrenadores> root = criteria.from(Entrenadores.class);

      criteria.select(root)
        .where(builder.equal(root.get("nombreCompletoentrenador"), nombrenetrenador),
          builder.equal(root.get("equipo"), equipo));

      return session.createQuery(criteria).uniqueResult();
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }
}
