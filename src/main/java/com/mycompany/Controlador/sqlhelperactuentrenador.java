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
public class sqlhelperactuentrenador {

  /**
   * Este metodo es para actualizar un entrenador
   * @param entrenador el entrenador a actualizar
   * @param nombre el nombre nuevo
   * @param clocal color de la camiseta local
   * @param cvisitante color de la camiseta visitante
   * @return true si se ha guardado el cambio
   */
  public boolean actualizarEntrenador(Entrenadores entrenador, String nombre, String clocal, String cvisitante) {
    return sqlhelpercomun.guardarCambio(session -> {
      entrenador.setNombreCompletoentrenador(nombre);
      entrenador.setClocalColor(clocal);
      entrenador.setCvisitanteColor(cvisitante);
      session.update(entrenador);
    });
  }
}
