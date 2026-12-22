/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Equipo;
import com.mycompany.Modelo.Usuarios;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperinscriequipo {

    /**
     * metodo para inscribir equipo
     * @param nombreEquipo nombre del equipo a inscirbir
     * @param ciudad ciudad del equipo
     * @param estadio nombre del estadio
     */
  public void inscribirEquipo(String nombreEquipo, String ciudad, String estadio) {
    // Obtener el usuario que ha iniciado sesion
    Usuarios usuario = sqlhelpercomun.obtenerUsuario();

    if (usuario != null) {
      Transaction transaction = null;
      SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
      Session session = sessionFactory.openSession();

      try {
        // Comenzar transacción
        transaction = session.beginTransaction();

        // Crear un objeto Equipo con los parámetros proporcionados
        Equipo equipo = new Equipo();
        equipo.setUsuarios(usuario);
        equipo.setNombreEquipo(nombreEquipo);
        equipo.setCiudad(ciudad);
        equipo.setEstadio(estadio);

        // Guardar el equipo en la base de datos
        session.save(equipo);

        // Commit de la transacción
        transaction.commit();
        JOptionPane.showMessageDialog(null, "Equipo inscrito.");
      } catch (Exception e) {
        if (transaction != null) {
          // Rollback en caso de error
          transaction.rollback();
          JOptionPane.showMessageDialog(null, "No se ha podido inscribir: ya existe un equipo con ese nombre o ya tienes uno.");
        }
        e.printStackTrace();
      } finally {
        session.close();
      }
    } else {
      JOptionPane.showMessageDialog(null, "Usuario no encontrado");
    }
  }
}
