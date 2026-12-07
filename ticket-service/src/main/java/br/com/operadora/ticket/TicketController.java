package br.com.operadora.ticket;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api/chamados")
public class TicketController {
 private final TicketService service;
 public TicketController(TicketService s) { service=s; }
 @PostMapping public ResponseEntity<Chamado> abrir(@Valid @RequestBody NovoChamado dto) {
  var c=service.abrir(dto); return ResponseEntity.created(URI.create("/api/chamados/"+c.getId())).body(c);
 }
 @GetMapping public List<Chamado> listar() { return service.listar(); }
 @GetMapping("/{id}") public Chamado buscar(@PathVariable Long id) { return service.buscar(id); }
 @GetMapping("/{id}/historico") public List<Historico> historico(@PathVariable Long id) { return service.historico(id); }
}
