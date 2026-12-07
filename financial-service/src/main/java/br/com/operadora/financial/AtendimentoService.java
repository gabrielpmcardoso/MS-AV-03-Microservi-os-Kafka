package br.com.operadora.financial;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@Service
public class AtendimentoService {
 private final ChamadoFinanceiroRepository repo; private final ObjectMapper mapper;
 public AtendimentoService(ChamadoFinanceiroRepository r,ObjectMapper m) { repo=r; mapper=m; }
 @KafkaListener(topics="chamado-financeiro")
 @Transactional
 public void receber(String json) throws Exception {
  var msg=mapper.readValue(json,MensagemChamado.class);
  if(msg.id()==null || msg.nomeCliente()==null || msg.descricao()==null) throw new IllegalArgumentException("Mensagem incompleta");
  if(repo.existsById(msg.id())) return; // Reentrega não apaga dados atualizados pelo atendente.
  var c=new ChamadoFinanceiro(); c.setId(msg.id()); c.setNomeCliente(msg.nomeCliente()); c.setDescricao(msg.descricao());
  repo.save(c);
 }
 public ChamadoFinanceiro buscar(Long id) { return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Chamado não encontrado")); }
 public List<ChamadoFinanceiro> listar() { return repo.findAll(); }
 @Transactional
 public ChamadoFinanceiro atualizar(Long id,Atualizacao dto) {
  var c=buscar(id);
  c.setNumeroFatura(dto.numeroFatura());
  c.setValorFatura(dto.valorFatura());
  c.setDataVencimento(dto.dataVencimento());
  c.setDataPagamento(dto.dataPagamento());
  c.setFormaPagamento(dto.formaPagamento());
  return repo.save(c);
 }
}
