package com.mycompany.Vista;

import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

/**
 * Panel con una imagen de fondo que se adapta a su tamaño
 *
 * @author Pedro Garcia Vicente
 */
public class Fondopanel extends JPanel {

  private final Image imagen;

  /**
   * Fondo que usan todos los paneles del dashboard
   */
  public Fondopanel() {
    this("/img/fondopaneles2.jpg");
  }

  /**
   * @param ruta ruta de la imagen dentro de resources
   */
  public Fondopanel(String ruta) {
    imagen = new ImageIcon(Fondopanel.class.getResource(ruta)).getImage();
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
    super.paintComponent(g);
  }
}
