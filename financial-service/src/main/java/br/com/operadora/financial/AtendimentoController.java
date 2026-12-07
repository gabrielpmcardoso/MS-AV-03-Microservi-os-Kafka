package br.com.operadora.financial;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/chamados/financeiro")
public class AtendimentoController {
 private final AtendimentoService service;
 public AtendimentoController(AtendimentoService s) { service=s; }
 @GetMapping public List<ChamadoFinanceiro> listar() { return service.listar(); }
 @GetMapping("/{id}") public ChamadoFinanceiro buscar(@PathVariable Long id) { return service.buscar(id); }
 @PutMapping("/{id}") public ChamadoFinanceiro atualizar(@PathVariable Long id,@Valid @RequestBody Atualizacao dto) { return service.atualizar(id,dto); }
}
