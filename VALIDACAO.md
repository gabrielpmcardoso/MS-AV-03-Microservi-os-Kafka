# Verificação realizada

Data: 07/12/2026. Java 21 e Maven 3.9.9.

Resultado: BUILD SUCCESS — 8 testes, 0 falhas, 0 erros, 0 ignorados.

| Classe | Testes | Falhas | Erros |
|---|---:|---:|---:|
| br.com.operadora.config.ConfigIntegrationTest | 1 | 0 | 0 |
| br.com.operadora.financial.AtendimentoIntegrationTest | 2 | 0 | 0 |
| br.com.operadora.technical.AtendimentoIntegrationTest | 2 | 0 | 0 |
| br.com.operadora.ticket.EncaminhadorTest | 1 | 0 | 0 |
| br.com.operadora.ticket.TicketIntegrationTest | 2 | 0 | 0 |

Testes de integração executaram as aplicações Spring com H2 em memória e Kafka embutido. Config Server foi verificado por HTTP. Os endpoints de negócio foram verificados com MockMvc. O teste unitário do encaminhador simulou falha e recuperação do Kafka.

Os arquivos YAML, POMs e a sintaxe do script Python também foram validados.

Limite da verificação: Docker Compose e scripts/smoke_test.py não foram executados neste ambiente, que não dispõe de Docker. Os JARs foram gerados pelo Maven, mas não estão incluídos no ZIP; podem ser recriados com mvn clean verify.
