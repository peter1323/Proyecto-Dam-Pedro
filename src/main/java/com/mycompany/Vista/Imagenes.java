package com.mycompany.Vista;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.w3c.dom.NodeList;

/**
 * Metodos para elegir y mostrar los escudos y las fotos
 *
 * @author Pedro Garcia Vicente
 */
public class Imagenes {

  /**
   * Tamaño maximo con el que se guardan, para que la base de datos no crezca mucho
   */
  private static final int LADO = 200;

  /**
   * Metodo para que el usuario elija una imagen de su ordenador
   * @param ventana la ventana desde la que se elige
   * @return devuelve la imagen lista para guardar, o null si cancela o no se puede leer
   */
  public static byte[] elegirImagen(Component ventana) {
    JFileChooser selector = new JFileChooser();
    selector.setFileFilter(new FileNameExtensionFilter("Imágenes (jpg, png, gif, bmp)", "jpg", "jpeg", "png", "gif", "bmp"));
    if (selector.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) {
      return null;
    }
    try {
      return prepararImagen(selector.getSelectedFile());
    } catch (IOException e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(ventana, "No se puede leer esa imagen. Prueba con una foto jpg o png", "Error", JOptionPane.ERROR_MESSAGE);
      return null;
    }
  }

  /**
   * Metodo para mostrar una imagen guardada
   * @param datos la imagen, puede ser null
   * @param lado el tamaño maximo en pantalla
   * @return devuelve el icono, o null si no hay imagen
   */
  public static ImageIcon crearIcono(byte[] datos, int lado) {
    if (datos == null) {
      return null;
    }
    try {
      return new ImageIcon(reducir(ImageIO.read(new ByteArrayInputStream(datos)), lado));
    } catch (IOException e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * Metodo para leer una imagen, ponerla derecha y reducirla
   * @param archivo el archivo elegido
   * @return devuelve la imagen en png
   * @throws IOException si el archivo no es una imagen que se pueda leer
   */
  static byte[] prepararImagen(File archivo) throws IOException {
    try (ImageInputStream entrada = ImageIO.createImageInputStream(archivo)) {
      Iterator<ImageReader> lectores = entrada == null ? null : ImageIO.getImageReaders(entrada);
      if (lectores == null || !lectores.hasNext()) {
        throw new IOException("El archivo no es una imagen: " + archivo);
      }
      ImageReader lector = lectores.next();
      try {
        lector.setInput(entrada);
        // Las fotos de movil son enormes: se leen saltando pixeles para no llenar la memoria
        int salto = Math.max(1, Math.min(lector.getWidth(0), lector.getHeight(0)) / (LADO * 2));
        ImageReadParam opciones = lector.getDefaultReadParam();
        opciones.setSourceSubsampling(salto, salto, 0, 0);
        IIOImage leida = lector.readAll(0, opciones);

        BufferedImage imagen = girar((BufferedImage) leida.getRenderedImage(), leerOrientacion(leida.getMetadata()));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(reducir(imagen, LADO), "png", salida);
        return salida.toByteArray();
      } catch (RuntimeException e) {
        // Algunos archivos estropeados fallan asi en vez de con IOException
        throw new IOException(e);
      } finally {
        lector.dispose();
      }
    }
  }

  private static BufferedImage reducir(BufferedImage imagen, int lado) {
    double escala = Math.min(1, (double) lado / Math.max(imagen.getWidth(), imagen.getHeight()));
    int ancho = Math.max(1, (int) Math.round(imagen.getWidth() * escala));
    int alto = Math.max(1, (int) Math.round(imagen.getHeight() * escala));
    BufferedImage reducida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = reducida.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.drawImage(imagen, 0, 0, ancho, alto, null);
    g.dispose();
    return reducida;
  }

  /**
   * Los moviles guardan la foto tumbada y apuntan aparte como hay que girarla
   * @param orientacion 3, 6 u 8 segun el giro, cualquier otro numero es que ya esta derecha
   */
  private static BufferedImage girar(BufferedImage imagen, int orientacion) {
    int vueltas = orientacion == 6 ? 1 : orientacion == 3 ? 2 : orientacion == 8 ? 3 : 0;
    if (vueltas == 0) {
      return imagen;
    }
    int ancho = imagen.getWidth();
    int alto = imagen.getHeight();
    boolean tumbada = vueltas != 2;
    BufferedImage girada = new BufferedImage(tumbada ? alto : ancho, tumbada ? ancho : alto, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = girada.createGraphics();
    AffineTransform giro = AffineTransform.getTranslateInstance(girada.getWidth() / 2.0, girada.getHeight() / 2.0);
    giro.quadrantRotate(vueltas);
    giro.translate(-ancho / 2.0, -alto / 2.0);
    g.drawImage(imagen, giro, null);
    g.dispose();
    return girada;
  }

  /**
   * Metodo para buscar la orientacion en los datos EXIF de un jpg
   * @return devuelve la orientacion, o 1 si no la trae
   */
  private static int leerOrientacion(IIOMetadata datos) {
    if (datos == null || !"javax_imageio_jpeg_image_1.0".equals(datos.getNativeMetadataFormatName())) {
      return 1;
    }
    NodeList marcas = ((IIOMetadataNode) datos.getAsTree("javax_imageio_jpeg_image_1.0")).getElementsByTagName("unknown");
    for (int i = 0; i < marcas.getLength(); i++) {
      IIOMetadataNode marca = (IIOMetadataNode) marcas.item(i);
      byte[] exif = (byte[]) marca.getUserObject();
      if ("225".equals(marca.getAttribute("MarkerTag")) && exif.length > 14
        && new String(exif, 0, 4, StandardCharsets.US_ASCII).equals("Exif")) {
        ByteBuffer b = ByteBuffer.wrap(exif, 6, exif.length - 6).slice();
        b.order(b.get(0) == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        int inicio = b.getInt(4);
        int campos = b.getShort(inicio);
        for (int c = 0; c < campos; c++) {
          int campo = inicio + 2 + c * 12;
          // 0x0112 es el campo de la orientacion
          if (b.getShort(campo) == 0x0112) {
            return b.getShort(campo + 8);
          }
        }
      }
    }
    return 1;
  }
}
