package com.mycompany.Controlador;

import com.mycompany.Modelo.Usuarios;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelpernombraradmin {

  /**
   * Metodo para que un administrador nombre administrador a otro usuario
   * @param usuario el usuario que va a ser administrador
   * @return true si se ha guardado, false si falla o no lo hace un administrador
   */
  public boolean nombrarAdministrador(Usuarios usuario) {
    if (!sqlhelpercomun.esAdministrador()) {
      return false;
    }
    return sqlhelpercomun.guardarCambio(session -> {
      usuario.setAdministrador(true);
      session.update(usuario);
    });
  }
}
