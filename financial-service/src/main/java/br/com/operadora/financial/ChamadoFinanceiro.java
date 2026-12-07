package br.com.operadora.financial;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class ChamadoFinanceiro {

 @Id
 private Long id;
 @Column(nullable=false)
 private String nomeCliente;
 @Column(nullable=false,length=4000)
 private String descricao;
 
 private String numeroFatura;
 @Column(precision=14,scale=2)
 private BigDecimal valorFatura;
 
 private LocalDate dataVencimento;
 
 private LocalDate dataPagamento;
 @Enumerated(EnumType.STRING)
 private FormaPagamento formaPagamento;
 public Long getId() { return id; }
 public void setId(Long value) { this.id=value; }
 public String getNomeCliente() { return nomeCliente; }
 public void setNomeCliente(String value) { this.nomeCliente=value; }
 public String getDescricao() { return descricao; }
 public void setDescricao(String value) { this.descricao=value; }
 public String getNumeroFatura() { return numeroFatura; }
 public void setNumeroFatura(String value) { this.numeroFatura=value; }
 public BigDecimal getValorFatura() { return valorFatura; }
 public void setValorFatura(BigDecimal value) { this.valorFatura=value; }
 public LocalDate getDataVencimento() { return dataVencimento; }
 public void setDataVencimento(LocalDate value) { this.dataVencimento=value; }
 public LocalDate getDataPagamento() { return dataPagamento; }
 public void setDataPagamento(LocalDate value) { this.dataPagamento=value; }
 public FormaPagamento getFormaPagamento() { return formaPagamento; }
 public void setFormaPagamento(FormaPagamento value) { this.formaPagamento=value; }
}
