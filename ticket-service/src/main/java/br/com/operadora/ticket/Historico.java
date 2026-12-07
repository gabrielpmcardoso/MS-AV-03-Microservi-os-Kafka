package br.com.operadora.ticket;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class Historico {

 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 @Column(nullable=false)
 private Long chamadoId;
 @Column(nullable=false)
 private LocalDateTime data;
 @Column(nullable=false)
 private String evento;
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public Long getChamadoId() { return chamadoId; }
 public void setChamadoId(Long value) { this.chamadoId=value; }
 public LocalDateTime getData() { return data; }
 public void setData(LocalDateTime value) { this.data=value; }
 public String getEvento() { return evento; }
 public void setEvento(String value) { this.evento=value; }
}
