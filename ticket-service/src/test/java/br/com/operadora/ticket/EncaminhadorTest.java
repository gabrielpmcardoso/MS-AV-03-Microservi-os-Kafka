package br.com.operadora.ticket;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
class EncaminhadorTest {
 @Test void mantemPendenteQuandoKafkaFalhaETentaNovamente() {
  var repo=mock(ChamadoRepository.class);
  var service=mock(TicketService.class);
  @SuppressWarnings("unchecked") KafkaTemplate<String,String> kafka=mock(KafkaTemplate.class);
  var chamado=new Chamado(); chamado.setId(7L); chamado.setCategoria(Categoria.TECNICO);
  chamado.setNomeCliente("Teste"); chamado.setDescricao("Sem conexão"); chamado.setPendenteEnvio(true);
  when(repo.findTop50ByPendenteEnvioTrueOrderByIdAsc()).thenReturn(List.of(chamado));
  when(kafka.send(eq("chamado-tecnico"),eq("7"),anyString()))
   .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Broker indisponível")))
   .thenReturn(CompletableFuture.completedFuture(null));
  var sender=new Encaminhador(repo,service,kafka,new ObjectMapper());
  sender.enviarPendentes();
  assertThat(chamado.getPendenteEnvio()).isTrue();
  verifyNoInteractions(service);
  sender.enviarPendentes();
  assertThat(chamado.getPendenteEnvio()).isFalse();
  verify(service).registrar(7L,"Encaminhado para chamado-tecnico");
 }
}
