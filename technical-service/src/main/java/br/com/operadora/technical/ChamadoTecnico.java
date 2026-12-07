package br.com.operadora.technical;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class ChamadoTecnico {

 @Id
 private Long id;
 @Column(nullable=false)
 private String nomeCliente;
 @Column(nullable=false,length=4000)
 private String descricao;
 @Enumerated(EnumType.STRING)
 private TipoConexao tipoConexao;
 
 private Integer velocidadeContratada;
 
 private Integer velocidadeInformada;
 
 private Boolean possuiSinal;
 
 private String enderecoInstalacao;
 
 private Boolean necessitaVisita;
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getNomeCliente() { return nomeCliente; }
 public void setNomeCliente(String value) { this.nomeCliente=value; }
 public String getDescricao() { return descricao; }
 public void setDescricao(String value) { this.descricao=value; }
 public TipoConexao getTipoConexao() { return tipoConexao; }
 public void setTipoConexao(TipoConexao value) { this.tipoConexao=value; }
 public Integer getVelocidadeContratada() { return velocidadeContratada; }
 public void setVelocidadeContratada(Integer value) { this.velocidadeContratada=value; }
 public Integer getVelocidadeInformada() { return velocidadeInformada; }
 public void setVelocidadeInformada(Integer value) { this.velocidadeInformada=value; }
 public Boolean getPossuiSinal() { return possuiSinal; }
 public void setPossuiSinal(Boolean value) { this.possuiSinal=value; }
 public String getEnderecoInstalacao() { return enderecoInstalacao; }
 public void setEnderecoInstalacao(String value) { this.enderecoInstalacao=value; }
 public Boolean getNecessitaVisita() { return necessitaVisita; }
 public void setNecessitaVisita(Boolean value) { this.necessitaVisita=value; }
}
