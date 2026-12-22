/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Entrenadores;
import com.mycompany.Modelo.Equipo;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperinscrientrenador {

  /**
   * Metodo para inscribir entrenadores
   * @param nombreentre nombre entrenador
   * @param clocal camiseta local
   * @param cvisitante camiseta visitante
   */
  public void inscribirentrenador(String nombreentre, String clocal, String cvisitante) {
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
        Entrenadores entre = new Entrenadores();
        entre.setEquipo(equipo);
        entre.setNombreCompletoentrenador(nombreentre);
        entre.setClocalColor(clocal);
        entre.setCvisitanteColor(cvisitante);

        // Guardar el jugador en la base de datos
        session.save(entre);

        // Commit de la transacción
        transaction.commit();
        JOptionPane.showMessageDialog(null, "Entreandor inscrito.");
      } catch (Exception e) {
        if (transaction != null) {
          // Rollback en caso de error
          transaction.rollback();
          JOptionPane.showMessageDialog(null, "Entrenador no inscrito,porque ya tienes uno en tu equipo o no tienes equipo inscrito.");
        }
        e.printStackTrace();
      } finally {
        session.close();
      }
    } else {
      JOptionPane.showMessageDialog(null, "Equipo no encontrado.");
    }
  }
}
