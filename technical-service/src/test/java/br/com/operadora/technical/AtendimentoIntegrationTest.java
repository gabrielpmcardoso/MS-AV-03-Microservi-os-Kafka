package br.com.operadora.technical;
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
 @Autowired ChamadoTecnicoRepository repo;
 @Autowired AtendimentoService service;
 @Test void consomeAtualizaEIgnoraReentrega() throws Exception {
  String msg="""
{"id":42,"nomeCliente":"Gabriel","descricao":"Problema de teste"}
""";
  kafka.send("chamado-tecnico","42",msg).get();
  await().atMost(Duration.ofSeconds(30)).until(() -> repo.existsById(42L));
  mvc.perform(get("/api/chamados/tecnico/42")).andExpect(status().isOk())
   .andExpect(jsonPath("$.nomeCliente").value("Gabriel")).andExpect(jsonPath("$.tipoConexao").isEmpty());
  mvc.perform(put("/api/chamados/tecnico/42").contentType("application/json").content("""
{"tipoConexao":"FIBRA","velocidadeContratada":500,"velocidadeInformada":50,"possuiSinal":false,"enderecoInstalacao":"Rua A, 10","necessitaVisita":true}
"""))
   .andExpect(status().isOk()).andExpect(jsonPath("$.tipoConexao").value("FIBRA"));
  service.receber(msg);
  assertThat(repo.count()).isEqualTo(1);
  mvc.perform(get("/api/chamados/tecnico/42")).andExpect(jsonPath("$.tipoConexao").value("FIBRA"));
  mvc.perform(get("/api/chamados/tecnico")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
 }
 @Test void validaErros() throws Exception {
  mvc.perform(get("/api/chamados/tecnico/999")).andExpect(status().isNotFound());
  mvc.perform(put("/api/chamados/tecnico/999").contentType("application/json").content("{}")).andExpect(status().isNotFound());
  mvc.perform(put("/api/chamados/tecnico/999").contentType("application/json").content("{\"tipoConexao\":\"INVALIDO\"}")).andExpect(status().isBadRequest());
 }
}
