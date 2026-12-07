package br.com.operadora.ticket;
import jakarta.validation.constraints.*;
public record NovoChamado(@NotBlank @Size(max=255) String nomeCliente,
 @NotBlank @Email @Size(max=255) String email, @NotBlank @Size(max=255) String telefone,
 @NotNull Categoria categoria, @NotBlank @Size(max=4000) String descricao) {}
