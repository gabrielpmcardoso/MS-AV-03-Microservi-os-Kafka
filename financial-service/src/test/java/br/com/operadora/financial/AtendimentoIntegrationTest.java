package br.com.operadora.financial;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.core.KafkaTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import static org.awaitility.Awaitility.await;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
@EmbeddedKafka(partitions=1, topics={"chamado-tecnico","chamado-financeiro"}, bootstrapServersProperty="spring.kafka.bootstrap-servers")

class AtendimentoIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired KafkaTemplate<String,String> kafka;
 @Autowired ChamadoFinanceiroRepository repo;
 @Autowired AtendimentoService service;
 @Test void consomeAtualizaEIgnoraReentrega() throws Exception {
  String msg="""
{"id":42,"nomeCliente":"Gabriel","descricao":"Problema de teste"}
""";
  kafka.send("chamado-financeiro","42",msg).get();
  await().atMost(Duration.ofSeconds(30)).until(() -> repo.existsById(42L));
  mvc.perform(get("/api/chamados/financeiro/42")).andExpect(status().isOk())
   .andExpect(jsonPath("$.nomeCliente").value("Gabriel")).andExpect(jsonPath("$.formaPagamento").isEmpty());
  mvc.perform(put("/api/chamados/financeiro/42").contentType("application/json").content("""
{"numeroFatura":"FAT-001","valorFatura":129.90,"dataVencimento":"2026-12-10","dataPagamento":null,"formaPagamento":"PIX"}
"""))
   .andExpect(status().isOk()).andExpect(jsonPath("$.formaPagamento").value("PIX"));
  service.receber(msg);
  assertThat(repo.count()).isEqualTo(1);
  mvc.perform(get("/api/chamados/financeiro/42")).andExpect(jsonPath("$.formaPagamento").value("PIX"));
  mvc.perform(get("/api/chamados/financeiro")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
 }
 @Test void validaErros() throws Exception {
  mvc.perform(get("/api/chamados/financeiro/999")).andExpect(status().isNotFound());
  mvc.perform(put("/api/chamados/financeiro/999").contentType("application/json").content("{}")).andExpect(status().isNotFound());
  mvc.perform(put("/api/chamados/financeiro/999").contentType("application/json").content("{\"formaPagamento\":\"INVALIDO\"}")).andExpect(status().isBadRequest());
 }
}
