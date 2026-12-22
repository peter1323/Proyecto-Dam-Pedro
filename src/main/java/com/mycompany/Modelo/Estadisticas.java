package com.mycompany.Modelo;

import javax.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Lo que ha hecho un jugador en un partido. Si se borra el partido o el jugador
 * se borra tambien
 *
 * @author Pedro Garcia Vicente
 */
@Entity
@Getter @Setter @NoArgsConstructor
@Table(name = "estadisticas", uniqueConstraints = @UniqueConstraint(columnNames = {"idpartido", "idjugador"}))
public class Estadisticas implements java.io.Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idestadistica")
  private Integer idestadistica;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "idpartido", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private Partidos partido;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "idjugador", nullable = false)
  @OnDelete(action = OnDeleteAction.CASCADE)
  private Jugadores jugador;

  @Column(name = "puntos", nullable = false)
  private int puntos;

  @Column(name = "rebotes", nullable = false)
  private int rebotes;

  @Column(name = "asistencias", nullable = false)
  private int asistencias;

  public Estadisticas(Partidos partido, Jugadores jugador, int puntos, int rebotes, int asistencias) {
    this.partido = partido;
    this.jugador = jugador;
    this.puntos = puntos;
    this.rebotes = rebotes;
    this.asistencias = asistencias;
  }
}
