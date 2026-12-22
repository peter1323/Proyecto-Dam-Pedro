/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Entrenadores;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperborrarentrenador {

  /**
   * Este metodo es para borrar un entrenador
   * @param entrenador el entrenador a borrar
   * @return true si se ha borrado
   */
  public boolean borrarEntrenador(Entrenadores entrenador) {
    return sqlhelpercomun.guardarCambio(session -> session.delete(entrenador));
  }
}
