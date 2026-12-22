<div align="center">

# Carranca Bank

**Internet banking em Java e Spring Boot, com foco em segurança e consistência das transações.**

Como as carrancas do Rio São Francisco guardam as embarcações, o projeto foi pensado para proteger cada operação.

[![CI/CD](https://github.com/adanwilliamdev/carranca-bank/actions/workflows/ci.yml/badge.svg)](https://github.com/adanwilliamdev/carranca-bank/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

</div>

> Projeto fictício de estudo. Não é uma instituição financeira: não informe dados reais.

![Painel da conta](docs/screenshots/dashboard.png)

## Telas

| Login | Extrato |
|---|---|
| ![Login](docs/screenshots/login.png) | ![Extrato](docs/screenshots/extrato.png) |
| **Chaves PIX** | **Atividade da conta** |
| ![Chaves PIX](docs/screenshots/pix.png) | ![Histórico de atividade](docs/screenshots/atividade.png) |

<div align="center">
  <img src="docs/screenshots/comprovante.png" alt="Comprovante de transferência" width="70%">
</div>

<sub>Imagens renderizadas a partir dos templates, com dados fictícios. Para capturar da aplicação em execução: <code>node tools/screenshots.mjs</code>.</sub>

## Funcionalidades

- Abertura e encerramento de conta, com validação de CPF/CNPJ.
- Depósito, saque e transferência por PIX (chave ou conta) e TED.
- Painel com saldo, gráfico de entradas e saídas e notificações.
- Extrato com filtros e comprovante imprimível.
- Cadastro e remoção de chaves PIX (até 5 por conta).
- Histórico de atividade, com filtro de falhas.

## Decisões de engenharia

| Problema | Solução |
|---|---|
| Duas operações disputando o mesmo saldo | Lock pessimista, sempre em ordem de ID para evitar deadlock |
| Duplo clique ou reenvio de rede | `Idempotency-Key` com constraint única no banco |
| Sessão sequestrada movimentando dinheiro | Senha exigida em transferência, saque, troca de e-mail e encerramento |
| Adivinhação de senha | Bloqueio por conta (5 falhas em 15 min) e rate limit por IP |
| Chave PIX em nome de terceiro | CPF, e-mail e telefone precisam ser os do próprio cadastro |
| Sessão antiga após troca de e-mail ou encerramento | Todas as sessões do login são encerradas |
| Rastreabilidade | Auditoria *append-only*, protegida por trigger no PostgreSQL |
| Vazamento de detalhes internos | Erros inesperados retornam só um código de ocorrência |
| Servidor em UTC | Aplicação fixada em `America/Sao_Paulo` |

**Limite conhecido:** não há envio de código por e-mail ou SMS. A chave PIX confere o dado com o cadastro, mas não prova a posse do e-mail ou telefone.

## Tecnologias

| Camada | Ferramentas |
|---|---|
| Backend | Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, Spring Session |
| Banco | PostgreSQL 16, Flyway |
| Interface | Thymeleaf, Bootstrap 5.3, Chart.js, JavaScript |
| Testes | JUnit 5, Mockito, Testcontainers, JaCoCo |
| Infraestrutura | Docker, Docker Compose, GitHub Actions |

## Arquitetura

```mermaid
flowchart LR
    B[Navegador] --> S[Spring Security<br/>+ rate limit]
    S --> W[Controllers web<br/>Thymeleaf]
    S --> A[API REST]
    W --> N[Serviços<br/>regras de negócio]
    A --> N
    N --> R[Repositórios JPA]
    R --> D[(PostgreSQL)]
    N -. aspecto @Auditado .-> D
```

## Como executar

Com Docker e Compose v2:

```bash
git clone https://github.com/adanwilliamdev/carranca-bank.git
cd carranca-bank
docker compose up -d --build
```

| Endereço | O que é |
|---|---|
| <http://localhost:8080> | Aplicação |
| <http://localhost:8080/swagger-ui.html> | Documentação da API (perfil `dev`) |
| <http://localhost:8080/actuator/health> | Saúde |

**Conta de demonstração** (perfil `dev`): `cliente@carrancabank.com` / `123456`

Para rodar pela IDE (Java 17 e Maven): `docker compose up -d db` e depois `mvn spring-boot:run`.

### Configuração

Copie `.env.example` para `.env` e ajuste.

| Variável | Padrão | Descrição |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | `prod` desliga o Swagger e a conta de demonstração |
| `DB_URL` | `jdbc:postgresql://localhost:5432/carrancabank` | URL JDBC |
| `DB_USERNAME` / `DB_PASSWORD` | `carrancabank` | Obrigatórias em `prod` |
| `FORWARD_HEADERS_STRATEGY` | `none` (`framework` em `prod`) | IP real atrás de proxy |
| `SEGURANCA_MAX_TENTATIVAS` | `5` | Falhas até o bloqueio |
| `RATE_LIMIT_MAX_API` | `120` | Requisições por IP por minuto em `/api` |

## API

A API usa a sessão do login web e proteção CSRF.

| Método | Rota | Ação |
|---|---|---|
| `POST` | `/api/transferencia` | Transferir (aceita `Idempotency-Key`) |
| `POST` | `/api/deposito` | Depositar |
| `POST` | `/api/saque` | Sacar (`valor` e `senha`) |
| `GET` | `/api/comprovante/{codigo}` | Consultar comprovante |
| `GET` `POST` | `/api/pix/keys` | Listar e cadastrar chaves |
| `DELETE` | `/api/pix/keys/{id}` | Remover chave |
| `GET` | `/api/notificacoes` | Últimas movimentações |
| `GET` | `/api/auditoria` | Histórico paginado |
| `POST` | `/api/conta/encerrar` | Encerrar a conta |

## Testes e CI

```bash
mvn verify   # testes e relatório de cobertura em target/site/jacoco
```

Os testes de integração com PostgreSQL usam Testcontainers e são pulados sem Docker. O GitHub Actions roda os testes, um smoke test com Docker Compose e publica a imagem no GitHub Container Registry.

## Deploy

A imagem do `Dockerfile` roda em qualquer host de containers, com um PostgreSQL gerenciado. No Vercel (Container Runtime, região `gru1`), defina `PORT=8080`, `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. O rate limit é em memória, então vale por instância.

## Próximos passos

- Confirmação do destinatário antes da transferência.
- Verificação de e-mail e telefone por código.
- Troca e recuperação de senha.
- Paginação e exportação do extrato.
- Ledger de partidas dobradas.
- Atualização para Spring Boot 4 e Java 21.

## Autor

**Adan William Oliveira Santos**, desenvolvedor backend (Java e Spring Boot).
[GitHub](https://github.com/adanwilliamdev) · [LinkedIn](https://www.linkedin.com/in/adan-william-9593163b7/)
