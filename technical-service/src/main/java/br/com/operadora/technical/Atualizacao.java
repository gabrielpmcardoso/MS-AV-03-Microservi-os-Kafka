package br.com.operadora.technical;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record Atualizacao( TipoConexao tipoConexao,
 @Positive Integer velocidadeContratada,
 @PositiveOrZero Integer velocidadeInformada,
  Boolean possuiSinal,
 @Size(max=255) String enderecoInstalacao,
  Boolean necessitaVisita) {}
