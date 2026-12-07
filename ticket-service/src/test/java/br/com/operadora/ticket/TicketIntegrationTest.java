package br.com.operadora.ticket;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.apache.kafka.common.serialization.StringDeserializer;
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

class TicketIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @Autowired EmbeddedKafkaBroker broker;
 @Test void abreEncaminhaParaCadaTopicoERegistraHistorico() throws Exception {
  for(String categoria:new String[]{"TECNICO","FINANCEIRO"}) {
   String topico=categoria.equals("TECNICO")?"chamado-tecnico":"chamado-financeiro";
   var props=KafkaTestUtils.consumerProps("verificacao-"+categoria,"false",broker);
   try(var consumer=new DefaultKafkaConsumerFactory<>(props,new StringDeserializer(),new StringDeserializer()).createConsumer()) {
    broker.consumeFromAnEmbeddedTopic(consumer,topico);
    String body="""
     {"nomeCliente":"Gabriel","email":"gabriel@example.com","telefone":"11999999999","categoria":"%s","descricao":"Problema de teste"}
     """.formatted(categoria);
    var result=mvc.perform(post("/api/chamados").contentType("application/json").content(body))
     .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("ABERTO"))
     .andExpect(jsonPath("$.pendenteEnvio").doesNotExist()).andReturn();
    long id=mapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    var record=KafkaTestUtils.getSingleRecord(consumer,topico,Duration.ofSeconds(30));
    var payload=mapper.readTree(record.value());
    assertThat(payload.size()).isEqualTo(3);
    assertThat(payload.get("id").asLong()).isEqualTo(id);
    assertThat(payload.get("nomeCliente").asText()).isEqualTo("Gabriel");
    assertThat(payload.get("descricao").asText()).isEqualTo("Problema de teste");
    await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
     mvc.perform(get("/api/chamados/"+id+"/historico")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2)));
    mvc.perform(get("/api/chamados/"+id)).andExpect(status().isOk());
   }
  }
  mvc.perform(get("/api/chamados")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
 }
 @Test void rejeitaInvalidoEIdInexistente() throws Exception {
  mvc.perform(post("/api/chamados").contentType("application/json").content("{}" )).andExpect(status().isBadRequest());
  mvc.perform(get("/api/chamados/999")).andExpect(status().isNotFound());
  mvc.perform(get("/api/chamados/999/historico")).andExpect(status().isNotFound());
 }
}
