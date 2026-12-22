/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * @author Pedro Garcia Vicente
 */
public class sqlhelperactuequipo {

  /**
   * Este metdo es para actualizar el equipo
   * @param nuevoNombre nombre del quipo
   * @param nuevoEstadio nombre del nuevo nombre del estadio
   */
  public void actualizarEquipo(String nuevoNombre, String nuevoEstadio) {
    Transaction transaction = null;
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session session = sessionFactory.openSession();

    try {
      // Comenzar la transacción
      transaction = session.beginTransaction();

      // Obtener el equipo del usuario que ha iniciado sesion
      Equipo equipo = sqlhelpercomun.obtenerEquipo();

      if (equipo != null) {

        // Actualizar el nombre y el estadio
        equipo.setNombreEquipo(nuevoNombre);
        equipo.setEstadio(nuevoEstadio);

        // Guardar los cambios en la base de datos
        session.update(equipo);
        transaction.commit();
        JOptionPane.showMessageDialog(null, "Equipo actualizado.");
      } else {
        JOptionPane.showMessageDialog(null, "Equipo no encontrado.");
      }
    } catch (Exception e) {
      // Manejar cualquier excepción
      if (transaction != null) {
        transaction.rollback();
        JOptionPane.showMessageDialog(null, "Error al actualizar equipo,ese nombre ya esta en uso en otro equipo.");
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
}
