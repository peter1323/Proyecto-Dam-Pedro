package com.mycompany.Vista;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImagenesTest {

  @TempDir
  Path carpeta;

  @Test
  void reduceLasImagenesGrandesSinDeformarlas() throws IOException {
    BufferedImage imagen = leer(Imagenes.prepararImagen(guardar(jpg(), "grande.jpg")));

    assertEquals(200, imagen.getWidth());
    assertEquals(100, imagen.getHeight());
  }

  @Test
  void ponerDerechaUnaFotoDeMovil() throws IOException {
    // Orientacion 6: el lado izquierdo de lo guardado (rojo) es la parte de arriba de la foto
    BufferedImage imagen = leer(Imagenes.prepararImagen(guardar(conOrientacion(jpg(), 6), "movil.jpg")));

    assertEquals(100, imagen.getWidth());
    assertEquals(200, imagen.getHeight());
    assertEquals(true, new Color(imagen.getRGB(50, 20)).getRed() > 200);
    assertEquals(true, new Color(imagen.getRGB(50, 180)).getBlue() > 200);
  }

  @Test
  void avisaSiElArchivoNoEsUnaImagen() throws IOException {
    File archivo = guardar("esto no es una foto".getBytes(), "falsa.jpg");

    assertThrows(IOException.class, () -> Imagenes.prepararImagen(archivo));
    assertNull(Imagenes.crearIcono(null, 100));
  }

  private File guardar(byte[] datos, String nombre) throws IOException {
    return Files.write(carpeta.resolve(nombre), datos).toFile();
  }

  private static BufferedImage leer(byte[] datos) throws IOException {
    return ImageIO.read(new ByteArrayInputStream(datos));
  }

  /** Foto de 2000x1000, con la mitad izquierda roja y la derecha azul */
  private static byte[] jpg() throws IOException {
    BufferedImage imagen = new BufferedImage(2000, 1000, BufferedImage.TYPE_INT_RGB);
    for (int x = 0; x < 2000; x++) {
      for (int y = 0; y < 1000; y++) {
        imagen.setRGB(x, y, x < 1000 ? 0xFF0000 : 0x0000FF);
      }
    }
    ByteArrayOutputStream salida = new ByteArrayOutputStream();
    ImageIO.write(imagen, "jpg", salida);
    return salida.toByteArray();
  }

  /** Mete en el jpg los datos EXIF minimos que pone un movil */
  private static byte[] conOrientacion(byte[] jpg, int orientacion) {
    byte[] exif = {(byte) 0xFF, (byte) 0xE1, 0, 34, 'E', 'x', 'i', 'f', 0, 0, 'M', 'M', 0, 42, 0, 0, 0, 8,
      0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, (byte) orientacion, 0, 0, 0, 0, 0, 0};
    // Va justo despues de la primera cabecera (JFIF), que ocupa 20 bytes
    ByteArrayOutputStream salida = new ByteArrayOutputStream();
    salida.write(jpg, 0, 20);
    salida.write(exif, 0, exif.length);
    salida.write(jpg, 20, jpg.length - 20);
    return salida.toByteArray();
  }
}
