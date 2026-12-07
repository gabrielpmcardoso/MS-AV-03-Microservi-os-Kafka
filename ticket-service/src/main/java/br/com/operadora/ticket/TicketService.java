package br.com.operadora.ticket;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class TicketService {
 private final ChamadoRepository chamados;
 private final HistoricoRepository historicos;
 public TicketService(ChamadoRepository c, HistoricoRepository h) { chamados=c; historicos=h; }
 @Transactional
 public Chamado abrir(NovoChamado dto) {
  var c=new Chamado(); c.setNomeCliente(dto.nomeCliente()); c.setEmail(dto.email());
  c.setTelefone(dto.telefone()); c.setCategoria(dto.categoria()); c.setDescricao(dto.descricao());
  c.setStatus(Status.ABERTO); c.setDataAbertura(LocalDateTime.now()); c.setPendenteEnvio(true);
  chamados.save(c); registrar(c.getId(), "Chamado aberto; aguardando encaminhamento"); return c;
 }
 public Chamado buscar(Long id) { return chamados.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chamado não encontrado")); }
 public List<Chamado> listar() { return chamados.findAll(); }
 public List<Historico> historico(Long id) { buscar(id); return historicos.findByChamadoIdOrderByIdAsc(id); }
 public void registrar(Long id, String evento) {
  var h=new Historico(); h.setChamadoId(id); h.setData(LocalDateTime.now()); h.setEvento(evento); historicos.save(h);
 }
}
