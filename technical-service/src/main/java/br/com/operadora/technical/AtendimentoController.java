package br.com.operadora.technical;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/chamados/tecnico")
public class AtendimentoController {
 private final AtendimentoService service;
 public AtendimentoController(AtendimentoService s) { service=s; }
 @GetMapping public List<ChamadoTecnico> listar() { return service.listar(); }
 @GetMapping("/{id}") public ChamadoTecnico buscar(@PathVariable Long id) { return service.buscar(id); }
 @PutMapping("/{id}") public ChamadoTecnico atualizar(@PathVariable Long id,@Valid @RequestBody Atualizacao dto) { return service.atualizar(id,dto); }
}
