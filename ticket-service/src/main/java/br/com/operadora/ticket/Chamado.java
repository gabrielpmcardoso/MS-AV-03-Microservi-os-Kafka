package br.com.operadora.ticket;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class Chamado {

 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 @Column(nullable=false)
 private String nomeCliente;
 @Column(nullable=false)
 private String email;
 @Column(nullable=false)
 private String telefone;
 @Enumerated(EnumType.STRING) @Column(nullable=false)
 private Categoria categoria;
 @Column(nullable=false,length=4000)
 private String descricao;
 @Enumerated(EnumType.STRING) @Column(nullable=false)
 private Status status;
 @Column(nullable=false)
 private LocalDateTime dataAbertura;
 @JsonIgnore @Column(nullable=false)
 private boolean pendenteEnvio;
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getNomeCliente() { return nomeCliente; }
 public void setNomeCliente(String value) { this.nomeCliente=value; }
 public String getEmail() { return email; }
 public void setEmail(String value) { this.email=value; }
 public String getTelefone() { return telefone; }
 public void setTelefone(String value) { this.telefone=value; }
 public Categoria getCategoria() { return categoria; }
 public void setCategoria(Categoria value) { this.categoria=value; }
 public String getDescricao() { return descricao; }
 public void setDescricao(String value) { this.descricao=value; }
 public Status getStatus() { return status; }
 public void setStatus(Status value) { this.status=value; }
 public LocalDateTime getDataAbertura() { return dataAbertura; }
 public void setDataAbertura(LocalDateTime value) { this.dataAbertura=value; }
 public boolean getPendenteEnvio() { return pendenteEnvio; }
 public void setPendenteEnvio(boolean value) { this.pendenteEnvio=value; }
}
