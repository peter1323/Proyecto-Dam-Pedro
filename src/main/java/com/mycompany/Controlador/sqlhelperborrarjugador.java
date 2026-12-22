/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.Controlador;

import com.mycompany.Modelo.Jugadores;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class sqlhelperborrarjugador {

  /**
   * Este metodo es para borrar un jugador
   * @param jugador el jugador a borrar
   * @return true si se ha borrado
   */
  public boolean borrarJugador(Jugadores jugador) {
    return sqlhelpercomun.guardarCambio(session -> session.delete(jugador));
  }
}
