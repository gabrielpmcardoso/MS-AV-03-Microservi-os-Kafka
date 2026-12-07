package br.com.operadora.financial;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record Atualizacao(@Size(max=255) String numeroFatura,
 @DecimalMin("0.00") @Digits(integer=12,fraction=2) BigDecimal valorFatura,
  LocalDate dataVencimento,
  LocalDate dataPagamento,
  FormaPagamento formaPagamento) {}
