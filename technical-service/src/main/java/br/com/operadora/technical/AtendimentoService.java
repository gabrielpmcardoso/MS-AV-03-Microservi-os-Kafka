package br.com.operadora.technical;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@Service
public class AtendimentoService {
 private final ChamadoTecnicoRepository repo; private final ObjectMapper mapper;
 public AtendimentoService(ChamadoTecnicoRepository r,ObjectMapper m) { repo=r; mapper=m; }
 @KafkaListener(topics="chamado-tecnico")
 @Transactional
 public void receber(String json) throws Exception {
  var msg=mapper.readValue(json,MensagemChamado.class);
  if(msg.id()==null || msg.nomeCliente()==null || msg.descricao()==null) throw new IllegalArgumentException("Mensagem incompleta");
  if(repo.existsById(msg.id())) return; // Reentrega não apaga dados atualizados pelo atendente.
  var c=new ChamadoTecnico(); c.setId(msg.id()); c.setNomeCliente(msg.nomeCliente()); c.setDescricao(msg.descricao());
  repo.save(c);
 }
 public ChamadoTecnico buscar(Long id) { return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chamado não encontrado")); }
 public List<ChamadoTecnico> listar() { return repo.findAll(); }
 @Transactional
 public ChamadoTecnico atualizar(Long id,Atualizacao dto) {
  var c=buscar(id);
  c.setTipoConexao(dto.tipoConexao());
  c.setVelocidadeContratada(dto.velocidadeContratada());
  c.setVelocidadeInformada(dto.velocidadeInformada());
  c.setPossuiSinal(dto.possuiSinal());
  c.setEnderecoInstalacao(dto.enderecoInstalacao());
  c.setNecessitaVisita(dto.necessitaVisita());
  return repo.save(c);
 }
}
