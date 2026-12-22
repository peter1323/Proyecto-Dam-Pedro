package com.mycompany.Modelo;

import java.time.LocalDate;
import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Partido jugado entre dos equipos
 *
 * @author Pedro Garcia Vicente
 */
@Entity
@Getter @Setter @NoArgsConstructor
@Table(name = "partidos", uniqueConstraints = @UniqueConstraint(columnNames = {"idlocal", "idvisitante", "fecha"}))
public class Partidos implements java.io.Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idpartido")
  private Integer idpartido;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "idlocal", nullable = false)
  private Equipo local;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "idvisitante", nullable = false)
  private Equipo visitante;

  @Column(name = "fecha", nullable = false)
  private LocalDate fecha;

  @Column(name = "puntoslocal", nullable = false)
  private int puntosLocal;

  @Column(name = "puntosvisitante", nullable = false)
  private int puntosVisitante;

  public Partidos(Equipo local, Equipo visitante, LocalDate fecha, int puntosLocal, int puntosVisitante) {
    this.local = local;
    this.visitante = visitante;
    this.fecha = fecha;
    this.puntosLocal = puntosLocal;
    this.puntosVisitante = puntosVisitante;
  }
}
