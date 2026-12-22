package com.mycompany.Modelo;

import lombok.Getter;

/**
 * Fila de la clasificacion. No es una tabla de la base de datos, se calcula con
 * los partidos
 *
 * @author Pedro Garcia Vicente
 */
@Getter
public class Clasificacion {

  private final String equipo;
  private final byte[] escudo;
  private int jugados;
  private int ganados;
  private int aFavor;
  private int enContra;

  public Clasificacion(String equipo, byte[] escudo) {
    this.equipo = equipo;
    this.escudo = escudo;
  }

  /**
   * Metodo para sumar un partido a los datos del equipo
   * @param propios puntos que ha metido el equipo
   * @param rival puntos que ha metido el rival
   */
  public void sumarPartido(int propios, int rival) {
    jugados++;
    if (propios > rival) {
      ganados++;
    }
    aFavor += propios;
    enContra += rival;
  }

  public int getPerdidos() {
    return jugados - ganados;
  }

  public int getDiferencia() {
    return aFavor - enContra;
  }

  /**
   * En baloncesto se dan 2 puntos por ganar y 1 por perder
   * @return devuelve los puntos de la clasificacion
   */
  public int getPuntos() {
    return ganados * 2 + getPerdidos();
  }
}
