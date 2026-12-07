package br.com.operadora.config;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.cloud.config.environment.Environment;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigIntegrationTest {
 @Autowired TestRestTemplate http;
 @Test void disponibilizaConfiguracoesDosTresServicos() {
  for(var name:new String[]{"ticket-service","technical-service","financial-service"}) {
   var env=http.getForObject("/"+name+"/default",Environment.class);
   assertThat(env).isNotNull();
   assertThat(env.getPropertySources()).isNotEmpty();
   var props=env.getPropertySources().get(0).getSource();
   for (String key : new String[]{"server.port","spring.kafka.bootstrap-servers","spring.datasource.url"}) { assertThat(props.containsKey(key)).isTrue(); }
  }
 }
}
