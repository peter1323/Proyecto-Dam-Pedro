package com.mycompany.Controlador;

import com.mycompany.Modelo.Usuarios;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperrestablecer {

  /**
   * Metodo para que el administrador ponga una contraseña nueva a otro usuario que la ha olvidado
   * @param usuario el usuario que la ha olvidado
   * @param nueva la contraseña nueva
   * @return true si se ha cambiado, false si falla o no lo hace el administrador
   */
  public boolean restablecerContrasena(Usuarios usuario, String nueva) {
    Usuarios admin = sqlhelpercomun.obtenerUsuario();
    // La suya no, para cambiarla hay que saber la actual
    if (admin == null || !admin.isAdministrador() || admin.equals(usuario)) {
      return false;
    }
    return new ControladorEmail().actualizarContrasena(usuario.getEmail(), nueva);
  }
}
