package com.mycompany.Vista;

import com.mycompany.Controlador.sqlhelpercomun;
import com.mycompany.Controlador.sqlhelperestadisticas;
import com.mycompany.Modelo.Estadisticas;
import com.mycompany.Modelo.Jugadores;
import com.mycompany.Modelo.Partidos;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana para apuntar lo que ha hecho cada jugador en un partido
 *
 * @author pedro Garcia vicente
 */
public class anotarestadisticas {

  private sqlhelperestadisticas sql = new sqlhelperestadisticas();
  private Partidos partido;
  private List<Jugadores> jugadores = sqlhelpercomun.obtenerJugadores();
  private JTable tabla;

  /**
   * @param partido el partido del que se apuntan las estadisticas
   */
  public anotarestadisticas(Partidos partido) {
    this.partido = partido;
    //solo se pueden escribir los numeros, no el nombre ni el dorsal
    DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Dorsal", "Jugador", "Puntos", "Rebotes", "Asistencias"}, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna >= 2;
      }

      @Override
      public Class<?> getColumnClass(int columna) {
        return columna == 1 ? String.class : Integer.class;
      }
    };

    List<Estadisticas> anotadas = sql.obtenerEstadisticas(partido);
    for (Jugadores j : jugadores) {
      Object[] fila = {j.getDorsal(), j.getNombrejugador(), null, null, null};
      for (Estadisticas e : anotadas) {
        if (e.getJugador().equals(j)) {
          fila[2] = e.getPuntos();
          fila[3] = e.getRebotes();
          fila[4] = e.getAsistencias();
        }
      }
      modelo.addRow(fila);
    }
    tabla = new JTable(modelo);
  }

  /**
   * Metodo para mostrar la ventana hasta que se guarde bien o se cancele
   * @param ventana la ventana desde la que se abre
   */
  public void mostrar(Component ventana) {
    Object[] contenido = {"Deja en blanco a los jugadores que no jugaron", new JScrollPane(tabla)};
    while (JOptionPane.showConfirmDialog(ventana, contenido, "Anotar estadísticas", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
      //guarda el numero que se estaba escribiendo al pulsar Aceptar, y avisa si no es un numero
      if (tabla.isEditing() && !tabla.getCellEditor().stopCellEditing()) {
        JOptionPane.showMessageDialog(ventana, "Hay una casilla con algo que no es un número", "Estadísticas", JOptionPane.WARNING_MESSAGE);
        continue;
      }
      List<Estadisticas> lista = leerTabla();
      String motivo = sql.revisarEstadisticas(partido, lista);
      if (motivo != null) {
        JOptionPane.showMessageDialog(ventana, motivo, "Estadísticas", JOptionPane.WARNING_MESSAGE);
      } else if (sql.guardarEstadisticas(partido, lista)) {
        JOptionPane.showMessageDialog(ventana, "Estadísticas guardadas");
        return;
      } else {
        JOptionPane.showMessageDialog(ventana, "No se han podido guardar las estadísticas", "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  /**
   * Metodo para leer lo escrito en la tabla
   * @return devuelve las estadisticas de los jugadores que tienen algun numero
   */
  List<Estadisticas> leerTabla() {
    List<Estadisticas> lista = new ArrayList<>();
    for (int i = 0; i < jugadores.size(); i++) {
      Integer puntos = (Integer) tabla.getValueAt(i, 2);
      Integer rebotes = (Integer) tabla.getValueAt(i, 3);
      Integer asistencias = (Integer) tabla.getValueAt(i, 4);
      if (puntos != null || rebotes != null || asistencias != null) {
        lista.add(new Estadisticas(partido, jugadores.get(i), enBlancoEsCero(puntos), enBlancoEsCero(rebotes), enBlancoEsCero(asistencias)));
      }
    }
    return lista;
  }

  private static int enBlancoEsCero(Integer numero) {
    return numero == null ? 0 : numero;
  }
}
