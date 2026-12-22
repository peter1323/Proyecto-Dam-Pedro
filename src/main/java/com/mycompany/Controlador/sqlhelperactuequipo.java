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
        JOptionPane.showMessageDialog(null, "Antes tienes que inscribir tu equipo.");
      }
    } catch (Exception e) {
      // Manejar cualquier excepción
      if (transaction != null) {
        transaction.rollback();
        JOptionPane.showMessageDialog(null, "No se ha podido actualizar: ese nombre ya lo usa otro equipo.");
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
   * Metodo para cambiar el escudo del equipo del usuario que ha iniciado sesion
   * @param escudo la imagen nueva
   * @return true si se ha guardado
   */
  public boolean cambiarEscudo(byte[] escudo) {
    Equipo equipo = sqlhelpercomun.obtenerEquipo();
    return equipo != null && sqlhelpercomun.guardarCambio(session -> {
      equipo.setEscudo(escudo);
      session.update(equipo);
    });
  }
}
