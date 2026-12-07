package br.com.operadora.ticket;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.TimeUnit;
@Component
public class Encaminhador {
 private static final Logger log=LoggerFactory.getLogger(Encaminhador.class);
 private final ChamadoRepository repo; private final TicketService service;
 private final KafkaTemplate<String,String> kafka; private final ObjectMapper mapper;
 public Encaminhador(ChamadoRepository r, TicketService s, KafkaTemplate<String,String> k, ObjectMapper m) { repo=r; service=s; kafka=k; mapper=m; }
 // Outbox simplificada: flag persistida na mesma transação da abertura.
 // Entrega ao menos uma vez; os consumidores ignoram IDs já recebidos.
 @Scheduled(fixedDelayString="${app.encaminhamento-delay:2000}")
 @Transactional
 public void enviarPendentes() {
  for (var c:repo.findTop50ByPendenteEnvioTrueOrderByIdAsc()) {
   String topico=c.getCategoria()==Categoria.TECNICO?"chamado-tecnico":"chamado-financeiro";
   try {
    String json=mapper.writeValueAsString(new MensagemChamado(c.getId(),c.getNomeCliente(),c.getDescricao()));
    kafka.send(topico,c.getId().toString(),json).get(15,TimeUnit.SECONDS);
   } catch (InterruptedException e) { Thread.currentThread().interrupt(); return;
   } catch (Exception e) { log.warn("Chamado {} permanece pendente de envio: {}",c.getId(),e.getMessage()); continue; }
   c.setPendenteEnvio(false);
   service.registrar(c.getId(),"Encaminhado para "+topico);
  }
 }
}
