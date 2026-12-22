package com.mycompany.Controlador;

import java.awt.Component;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.JTable;

/**
 *
 * @author Pedro Garcia Vicente
 */
public class ControladorImprimir {

  /**
   * Metodo para imprimir una tabla. En la ventana de Windows se elige la
   * impresora, o "Microsoft Print to PDF" para guardarla en un PDF
   * @param ventana la ventana desde la que se imprime
   * @param tabla la tabla a imprimir
   * @param titulo el titulo que sale arriba de la hoja
   */
  public static void imprimirTabla(Component ventana, JTable tabla, String titulo) {
    PrinterJob trabajo = PrinterJob.getPrinterJob();
    trabajo.setJobName("NGALAXYSTAR - " + titulo);
    trabajo.setPrintable(crearHoja(tabla, titulo));
    try {
      if (trabajo.printDialog()) {
        trabajo.print();
      }
    } catch (PrinterException e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(ventana, "No se ha podido imprimir", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  /**
   * Metodo para crear la hoja. Usa una copia de la tabla con fondo blanco para no gastar tinta
   * @param tabla la tabla a imprimir
   * @param titulo el titulo de la hoja
   * @return devuelve la hoja lista para imprimir
   */
  static Printable crearHoja(JTable tabla, String titulo) {
    JTable copia = new JTable(tabla.getModel());
    copia.setRowSorter(tabla.getRowSorter());
    for (int i = 0; i < copia.getColumnCount(); i++) {
      copia.getColumnModel().getColumn(i).setPreferredWidth(tabla.getColumnModel().getColumn(i).getWidth());
    }
    // La copia no sale en pantalla, por eso hay que darle el tamaño a mano
    copia.setSize(copia.getPreferredSize());
    copia.getTableHeader().setSize(copia.getTableHeader().getPreferredSize());
    copia.doLayout();

    String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    return copia.getPrintable(JTable.PrintMode.FIT_WIDTH, new MessageFormat(titulo), new MessageFormat("NGALAXYSTAR - " + fecha + " - Página {0}"));
  }
}
