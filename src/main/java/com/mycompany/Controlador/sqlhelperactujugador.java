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
public class sqlhelperactujugador {

  /**
   * Metodo para saber si el dorsal ya lo tiene otro jugador del equipo
   * @param jugador el jugador que se esta cambiando
   * @param dorsal el dorsal nuevo
   * @return true si es de otro jugador, false si esta libre o es el suyo
   */
  public boolean dorsalOcupado(Jugadores jugador, int dorsal) {
    return dorsal != jugador.getDorsal() && new sqlhelperinscrijugador().verificarDorsalRepetido(dorsal);
  }

  /**
   * Este metodo es para actualizar un jugador
   * @param jugador el jugador a actualizar
   * @param nombre el nombre nuevo
   * @param dorsal el dorsal nuevo
   * @return true si se ha guardado, false si falla o el dorsal ya lo tiene otro
   */
  public boolean actualizarJugador(Jugadores jugador, String nombre, int dorsal) {
    if (dorsalOcupado(jugador, dorsal)) {
      return false;
    }
    return sqlhelpercomun.guardarCambio(session -> {
      jugador.setNombrejugador(nombre);
      jugador.setDorsal(dorsal);
      session.update(jugador);
    });
  }

  /**
   * Metodo para cambiar la foto de un jugador
   * @param jugador el jugador
   * @param foto la imagen nueva
   * @return true si se ha guardado
   */
  public boolean cambiarFoto(Jugadores jugador, byte[] foto) {
    return sqlhelpercomun.guardarCambio(session -> {
      jugador.setFoto(foto);
      session.update(jugador);
    });
  }
}
