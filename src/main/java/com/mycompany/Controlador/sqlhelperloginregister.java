/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Usuarios;
import javax.swing.JOptionPane;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperloginregister {
/**
 * Metodo para verificar si ya existe el usuario o el email
 * @param username nombre de usuario
 * @param email email
 * @return  devuelve true o false
 */
  public boolean verificarCredenciales(String username, String email) {
    boolean credencialesValidas = false;
    SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
    Session sesion = sessionFactory.openSession();
    Transaction tx = sesion.beginTransaction();

    try {
      String hql = "SELECT COUNT(*) FROM Usuarios WHERE usuario = :usuario OR email = :email";
      Query<Long> query = sesion.createQuery(hql, Long.class);
      query.setParameter("usuario", username);
      query.setParameter("email", email);
      credencialesValidas = query.uniqueResult() > 0;
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      tx.commit();
      sesion.close();
    }

    return credencialesValidas;
  }

  /**
   * Metodo para registrar usuario
   * @param username nombre de usuario
   * @param password contraseña
   * @param email email
   * @param nombre nombre del presidente
   * @param apellido apellidos del presidente
   * @return true si se ha guardado
   */
  public boolean introducirUsuario(String username, String password, String email, String nombre, String apellido) {
    // Obtén la sesión de Hibernate
    Session session = HibernateUtil.getSessionFactory().openSession();

    // Comienza una transacción
    Transaction transaction = null;

    try {
      // Comienza la transacción
      transaction = session.beginTransaction();

      // Crea un nuevo usuario y establece sus propiedades
      Usuarios user = new Usuarios();
      user.setUsuario(username);

      // Encripta la contraseña antes de almacenarla
      String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
      user.setContrasena(hashedPassword);

      user.setEmail(email);

      user.setNombre(nombre);

      user.setApellidos(apellido);
      // Guarda el usuario en la base de datos
      session.save(user);

      // Confirma la transacción
      transaction.commit();
      return true;
    } catch (Exception e) {
      // Si hay algún error, realiza un rollback de la transacción
      if (transaction != null) {
        transaction.rollback();
       
      }
      e.printStackTrace();
      return false;
    } finally {
      // Cierra la sesión de Hibernate
      session.close();
    }
  }
}
