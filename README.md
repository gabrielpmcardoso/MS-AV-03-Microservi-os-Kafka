# Operadora de internet — Microsserviços

Projeto acadêmico em Java 21, Spring Boot 3.5.7, Spring Cloud 2025.0.0, Spring Data JPA, H2 e Apache Kafka. São quatro aplicações independentes, reunidas em um projeto Maven para facilitar a compilação.

## Arquitetura

```mermaid
flowchart TD
    Cliente --> Ticket["ticket-service :8081"]
    Ticket --> DB1[(H2 ticket)]
    Ticket --> Kafka[Kafka]
    Kafka -->|chamado-tecnico| Tecnico["technical-service :8082"]
    Kafka -->|chamado-financeiro| Financeiro["financial-service :8083"]
    Tecnico --> DB2[(H2 technical)]
    Financeiro --> DB3[(H2 financial)]
```

O `config-server`, na porta 8888, fornece as configurações de porta, Kafka e banco dos três serviços. Os arquivos ficam em `config-server/src/main/resources/config-repo/`. O perfil `native` permite centralizar as configurações sem depender de um repositório Git externo. Cada cliente exige o Config Server ao iniciar.

## Executar com Docker

Pré-requisito: Docker com Docker Compose v2 (no Windows, Docker Desktop em execução, com containers Linux). Na pasta que contém `compose.yml`:

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f
```

A primeira execução baixa imagens e dependências e pode levar alguns minutos. Kafka e Config Server iniciam antes dos outros serviços. Se os endpoints ainda não responderem, acompanhe os logs até as aplicações terminarem de iniciar.

```bash
# Parar mantendo os dados
docker compose down
# Apagar TODOS os dados locais deste projeto, se quiser reiniciar a demonstração
docker compose down -v
```

Os três bancos H2 são persistidos em volumes separados. O Kafka também possui volume próprio. Esta configuração é destinada à demonstração local, sem autenticação ou TLS; não deve ser exposta diretamente à internet.

## Executar com Java e Maven

Pré-requisitos: JDK 21, Maven 3.9+ e Docker para o Kafka.

```bash
docker compose up -d kafka
mvn clean verify
java -jar config-server/target/config-server-1.0.0.jar
```

Espere o Config Server iniciar. Em outros três terminais, sempre a partir da raiz do projeto:

```bash
java -jar ticket-service/target/ticket-service-1.0.0.jar
java -jar technical-service/target/technical-service-1.0.0.jar
java -jar financial-service/target/financial-service-1.0.0.jar
```

Execute cada comando em um terminal diferente. Não execute simultaneamente a versão Java e a versão Docker dos mesmos serviços, pois as portas entrarão em conflito. Os bancos ficam em `./data/`, com arquivos distintos para cada serviço. É possível importar o `pom.xml` raiz no IntelliJ/Eclipse e iniciar cada classe `Application`.

## Endpoints

| Serviço / porta | Método | Caminho | Resultado |
|---|---|---|---|
| Ticket / 8081 | POST | `/api/chamados` | Abre chamado, HTTP 201 e header Location |
| Ticket / 8081 | GET | `/api/chamados` | Lista chamados |
| Ticket / 8081 | GET | `/api/chamados/{id}` | Consulta chamado |
| Ticket / 8081 | GET | `/api/chamados/{id}/historico` | Histórico em ordem de registro |
| Técnico / 8082 | PUT | `/api/chamados/tecnico/{id}` | Substitui os campos complementares |
| Técnico / 8082 | GET | `/api/chamados/tecnico/{id}` | Consulta chamado técnico |
| Técnico / 8082 | GET | `/api/chamados/tecnico` | Lista chamados técnicos |
| Financeiro / 8083 | PUT | `/api/chamados/financeiro/{id}` | Substitui os campos complementares |
| Financeiro / 8083 | GET | `/api/chamados/financeiro/{id}` | Consulta chamado financeiro |
| Financeiro / 8083 | GET | `/api/chamados/financeiro` | Lista chamados financeiros |
| Config / 8888 | GET | `/{nome-do-servico}/default` | Configuração centralizada |

GET/PUT bem-sucedidos retornam 200. ID inexistente retorna 404; dados inválidos retornam 400. Cada aplicação também oferece `/actuator/health`.

## Testar manualmente

Use `requests.http` na extensão REST Client do VS Code ou copie as requisições para o Postman. Exemplos abaixo usam Bash; no PowerShell, prefira o arquivo HTTP ou adapte a chamada usando `Invoke-RestMethod`.

### 1. Abrir um chamado técnico

```bash
curl -i -X POST http://localhost:8081/api/chamados \
  -H 'Content-Type: application/json' \
  -d '{"nomeCliente":"Gabriel","email":"gabriel@example.com","telefone":"11999999999","categoria":"TECNICO","descricao":"Internet lenta e com quedas"}'
```

Anote o `id` retornado. Aguarde alguns segundos para o consumo assíncrono. Nos exemplos seguintes, troque `1` pelo ID real:

```bash
curl http://localhost:8082/api/chamados/tecnico/1
curl -X PUT http://localhost:8082/api/chamados/tecnico/1 \
  -H 'Content-Type: application/json' \
  -d '{"tipoConexao":"FIBRA","velocidadeContratada":500,"velocidadeInformada":40,"possuiSinal":true,"enderecoInstalacao":"Rua A, 100","necessitaVisita":true}'
curl http://localhost:8081/api/chamados/1/historico
```

### 2. Abrir um chamado financeiro

```bash
curl -i -X POST http://localhost:8081/api/chamados \
  -H 'Content-Type: application/json' \
  -d '{"nomeCliente":"Maria","email":"maria@example.com","telefone":"11988888888","categoria":"FINANCEIRO","descricao":"Pagamento não reconhecido"}'
```

Troque `2` pelo ID retornado e aguarde o consumo:

```bash
curl http://localhost:8083/api/chamados/financeiro/2
curl -X PUT http://localhost:8083/api/chamados/financeiro/2 \
  -H 'Content-Type: application/json' \
  -d '{"numeroFatura":"FAT-2026-001","valorFatura":129.90,"dataVencimento":"2026-12-10","dataPagamento":"2026-12-07","formaPagamento":"PIX"}'
```

### 3. Listagens e Config Server

```bash
curl http://localhost:8081/api/chamados
curl http://localhost:8082/api/chamados/tecnico
curl http://localhost:8083/api/chamados/financeiro
curl http://localhost:8888/ticket-service/default
curl http://localhost:8888/technical-service/default
curl http://localhost:8888/financial-service/default
```

## Regras implementadas

- Abertura exige nome, e-mail válido, telefone, categoria e descrição. ID, data e status são definidos pelo servidor. Status inicial: `ABERTO`.
- Categoria `TECNICO` publica em `chamado-tecnico`; `FINANCEIRO` publica em `chamado-financeiro`. O JSON contém exatamente `id`, `nomeCliente` e `descricao`. O ID também é a chave Kafka.
- Os consumidores mantêm o ID original. Somente esses três atributos são preenchidos no primeiro recebimento. Booleanos usam `Boolean`, permitindo `null` em vez de um `false` indevido.
- PUT atualiza apenas os atributos complementares: ID, nome e descrição não são alterados. A operação substitui o conjunto complementar: atributos omitidos passam a `null`. Use todos os campos que deseja manter.
- Conexão: `FIBRA`, `RADIO`, `CABO`. Pagamento: `PIX`, `BOLETO`, `CARTAO`. Datas usam `AAAA-MM-DD`. Velocidade contratada deve ser positiva, velocidade informada e valor de fatura não podem ser negativos. Valores monetários usam `BigDecimal`, com até duas casas decimais.
- O histórico registra abertura e confirmação de publicação no Kafka. A confirmação indica que o broker recebeu a mensagem, não que a equipe concluiu o atendimento. Atualizações de outros serviços não são copiadas para esse histórico, pois o enunciado não define eventos de retorno.
- `FECHADO` está definido no enum, mas não existe endpoint de fechamento no enunciado. Atualizar dados complementares não fecha automaticamente o chamado.

## Consistência e falhas

Uma flag persistida no chamado funciona como uma outbox simplificada: a abertura e o registro de envio pendente ocorrem na mesma transação H2. A cada dois segundos, o serviço tenta publicar os pendentes. Só depois da confirmação Kafka a flag é removida e o histórico registra o encaminhamento. Se o Kafka estiver indisponível, o POST continua aceitando chamados e o envio é tentado novamente. O retorno 201 confirma a abertura, não o processamento pelos outros serviços.

Se houver falha entre a publicação e o commit no H2, a mensagem poderá ser reenviada. Os consumidores ignoram IDs já existentes, preservando atualizações anteriores. Os offsets são confirmados após o processamento, e falhas no consumo são tentadas novamente. Mensagem malformada externa bloqueia a respectiva partição até intervenção; este exemplo não inclui dead-letter topic.

A outbox foi projetada para uma única instância do ticket-service, como no Compose. Para múltiplas réplicas, seria necessário coordenar a seleção dos pendentes. Os tópicos têm uma partição e uma réplica, adequadas ao ambiente local, sem alta disponibilidade.

## Testes automatizados

```bash
mvn clean verify
```

Os testes usam H2 em memória e um broker Kafka embutido de verdade (`spring-kafka-test`); não exigem Docker. Cobrem configurações do Config Server, abertura, roteamento para ambos os tópicos, conteúdo das mensagens, histórico, consumo, campos inicialmente nulos, atualização, reentrega sem sobrescrita e erros de validação/ID inexistente.

Para testar o fluxo completo com os serviços rodando, execute `python3 scripts/smoke_test.py`. O script cria dois chamados, espera os consumidores, atualiza os dados e verifica o histórico. Os dados criados são mantidos para consulta.

## Referências

- Compatibilidade entre Spring Boot e Spring Cloud: https://spring.io/projects/spring-cloud/
- Config Server com arquivos locais: https://docs.spring.io/spring-cloud-config/reference/server/environment-repository/file-system-backend.html
