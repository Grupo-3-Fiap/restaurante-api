# Decisões de Modelagem — API de Cadastro de Usuários (MySQL 8)

Documento de apoio ao Diagrama Entidade-Relacionamento ([der.png](der.png) / [der.drawio](der.drawio)) e ao relatório técnico da disciplina (Cartões **1.3 — Contrato da API** e **2.4 — Modelagem de Banco**).

Perfis suportados na fase inicial: `DONO_RESTAURANTE` e `CLIENTE`.

---

## Resumo das Decisões

| # | Tema | Decisão adotada | Alternativas consideradas |
|---|---|---|---|
| 1 | Endereço | Objeto embutido (`@Embeddable`) na tabela `usuario` (1:1 obrigatório) | String única; tabela separada `endereco` (1:1 ou 1:N) |
| 2 | Tipo de usuário (Java) | `enum TipoUsuario` (`DONO_RESTAURANTE`, `CLIENTE`) | Tabela própria `perfil` com FK; herança JPA (`@Inheritance`) |
| 3 | Armazenamento do tipo (MySQL) | `VARCHAR(30)` + `CHECK` mapeado com `@Enumerated(EnumType.STRING)` | `EnumType.ORDINAL` (número); `ENUM` nativo do MySQL |
| 4 | Senha | Hash **BCrypt** em `senha_hash VARCHAR(255)` | Texto puro ou criptografia reversível (descartadas) |
| 5 | Data da última alteração | `DATETIME NOT NULL` atualizado via `@PrePersist` e `@PreUpdate` | `TIMESTAMP ... ON UPDATE CURRENT_TIMESTAMP` apenas no banco |
| 6 | Unicidade e tamanhos | `UNIQUE` em `email` e `login`; `nome VARCHAR(100)` e `login VARCHAR(50)` | Validação apenas na aplicação; tamanhos divergentes do contrato |
| 7 | CEP | `CHAR(8)` apenas com dígitos + normalização na camada de serviço/DTO | `VARCHAR(9)` com hífen salvo no banco |
| 8 | Gestão do schema | Migrations versionadas com **Flyway** + Hibernate em `ddl-auto=validate` | Geração automática de tabelas pelo Hibernate (`update`/`create`) |

---

## 1. Endereço como objeto embutido (`@Embeddable`)

**Decisão:** modelar `Endereco` como Value Object (`@Embeddable`) em Java e embuti-lo na entidade `Usuario` (`@Embedded`), persistindo as colunas `rua`, `numero`, `cidade` e `cep` (todas `NOT NULL`) diretamente na tabela `usuario`.

**Comparação das alternativas (Cartão 2.4):**
- **String única (`endereco VARCHAR`):** descartada porque dificulta validar o CEP separadamente e exigiria *parsing* frágil para compor o objeto JSON estruturado (`{ "rua", "numero", "cidade", "cep" }`) exigido pelo Contrato da API (Cartão 1.3).
- **Objeto embutido (`@Embeddable`) — escolhida:**
  - Mantém o modelo orientado a objetos limpo e coeso (princípio da responsabilidade única — `Endereco` encapsula os dados de localização sem poluir `Usuario` com atributos soltos).
  - Garante no próprio banco a cardinalidade **1:1 obrigatória** exigida pelo Contrato 1.3 (todo usuário possui exatamente um endereço com os quatro campos preenchidos).
  - Elimina `JOIN`s e riscos de consultas N+1 nas buscas por nome (`GET /api/v1/users?nome=...`).
  - Garante que qualquer alteração em campo de endereço marque a entidade `Usuario` como alterada e dispare automaticamente `@PreUpdate` para atualizar `data_ultima_alteracao`.
- **Tabela separada `endereco` (1:1 ou 1:N):** descartada nesta fase porque o contrato da API expõe apenas um endereço único obrigatório por usuário. Uma relação 1:N permitiria estados inconsistentes com a API (0 ou vários endereços), adicionaria complexidade de `JOIN`s e impediria que alterações isoladas no endereço disparassem automaticamente `@PreUpdate` em `Usuario`. Caso requisitos futuros passem a exigir múltiplos endereços (ex.: vários endereços de entrega ou filiais), a extração para tabela própria poderá ser feita em uma migration `V2`.

---

## 2. Tipo de usuário como `enum TipoUsuario`

**Decisão:** representar o perfil de usuário com o `enum TipoUsuario` contendo `DONO_RESTAURANTE` e `CLIENTE`.

**Comparação das alternativas (Cartão 2.4):**
- **`enum` — escolhida:** os dois perfis possuem exatamente os mesmos campos obrigatórios nesta fase. Um `enum` oferece validação forte em tempo de compilação, código simples de manter e mapeamento direto para o campo textual `tipo` definido no Contrato 1.3.
- **Tabela própria `perfil` com chave estrangeira:** opção recomendada se futuramente os perfis passarem a ser cadastrados dinamicamente ou possuírem tabela de permissões/RBAC; para dois valores fixos, introduziria uma tabela e um `JOIN` desnecessários.
- **Herança JPA (`@Inheritance` — `SINGLE_TABLE`, `JOINED` ou `TABLE_PER_CLASS`):** descartada porque não há atributos ou comportamentos divergentes entre `DONO_RESTAURANTE` e `CLIENTE` nesta fase; herança traria complexidade adicional de consultas polimórficas e discriminadores sem ganho funcional.

---

## 3. Como guardar o tipo de usuário no banco (`VARCHAR(30) + CHECK`)

**Decisão:** mapear com `@Enumerated(EnumType.STRING)` sobre a coluna `tipo VARCHAR(30) NOT NULL`, protegida no MySQL 8 por `CONSTRAINT ck_usuario_tipo CHECK (tipo IN ('DONO_RESTAURANTE', 'CLIENTE'))`.

**Comparação entre texto e número (Cartão 2.4):**
- **Número (`EnumType.ORDINAL`) — descartada:** armazena a posição do valor no `enum` (`0`, `1`...). Se no futuro alguém reordenar o `enum` ou inserir um novo perfil no meio da lista, todos os registros já salvos no banco passam a apontar silenciosamente para o tipo errado, corrompendo os dados. Além disso, dificulta a leitura direta das tabelas em consultas SQL.
- **Texto (`EnumType.STRING`) com `VARCHAR(30) + CHECK` — escolhida:**
  - Mantém os registros autoexplicativos no banco e completamente imunes a reordenações do `enum`.
  - A `CHECK` constraint (suportada nativamente a partir do MySQL 8.0.16) garante no próprio banco que apenas `DONO_RESTAURANTE` e `CLIENTE` sejam aceitos, mesmo em inserções SQL diretas.
  - Evita conflitos comuns de validação de schema (`spring.jpa.hibernate.ddl-auto=validate`) entre o tipo nativo `ENUM(...)` do MySQL e o Hibernate 7, além de tornar eventual inclusão de novos perfis mais simples via atualização da constraint em uma migration futura.

---

## 4. Senha armazenada com hash BCrypt

**Decisão:** armazenar exclusivamente o hash **BCrypt** na coluna `senha_hash VARCHAR(255) NOT NULL` (mapeada no atributo `senha` da entidade `Usuario`), utilizando `BCryptPasswordEncoder` (`spring-security-crypto`, já presente no `pom.xml`).

**Justificativa:**
- Atende diretamente ao Contrato 1.3 (senha obrigatória de 8 a 60 caracteres na entrada, persistida com hash BCrypt e nunca retornada nos DTOs de resposta).
- Nunca armazenar senha em texto puro nem com criptografia reversível.
- O hash BCrypt possui 60 caracteres e já incorpora o *salt* aleatório, dispensando coluna separada; `VARCHAR(255)` garante folga caso o projeto evolua futuramente para outro algoritmo de hash.

---

## 5. Data da última alteração (`DATETIME` + `@PrePersist` / `@PreUpdate`)

**Decisão:** coluna `data_ultima_alteracao DATETIME NOT NULL` mapeada para `LocalDateTime dataUltimaAlteracao` na entidade `Usuario`, preenchida automaticamente por um método anotado com `@PrePersist` e `@PreUpdate` (`this.dataUltimaAlteracao = LocalDateTime.now()`).

**Justificativa:**
- Atende explicitamente aos requisitos dos cartões 1.3 e 2.4 (`LocalDateTime / DATETIME` atualizado automaticamente no cadastro e em **toda** alteração, incluindo edição de endereço e troca de senha, sem depender de quem chama o repositório).
- Como `Endereco` é `@Embeddable`, qualquer modificação em `rua`, `numero`, `cidade` ou `cep` dispara `@PreUpdate` em `Usuario` automaticamente.
- Em contraste com `TIMESTAMP ... ON UPDATE CURRENT_TIMESTAMP` controlado apenas pelo banco:
  - `DATETIME` não sofre o limite do ano 2038 nem conversões implícitas de fuso horário de sessão do MySQL, correspondendo diretamente ao formato ISO local (`2026-12-01T10:15:30`) do Contrato 1.3.
  - O callback JPA atualiza o atributo em memória antes do `INSERT`/`UPDATE`, garantindo que o `PUT /api/v1/users/{id}` retorne imediatamente o timestamp atualizado na resposta HTTP 200 sem precisar recarregar a entidade do banco.

---

## 6. Unicidade de e-mail e login e tamanhos das colunas

**Decisão:** constraints `CONSTRAINT uk_usuario_email UNIQUE (email)` e `CONSTRAINT uk_usuario_login UNIQUE (login)`, com tamanhos compatíveis com o Contrato 1.3:
- `nome VARCHAR(100) NOT NULL` (regra da API: 3 a 100 caracteres)
- `email VARCHAR(255) NOT NULL` (padrão RFC 5321)
- `login VARCHAR(50) NOT NULL` (regra da API: 3 a 50 caracteres, sem espaços)

**Justificativa:**
- As constraints `UNIQUE` no MySQL são a garantia definitiva contra duplicidade mesmo sob requisições concorrentes, onde validações apenas na aplicação podem falhar por condição de corrida.
- Criam índices únicos automaticamente, acelerando `findByLogin`, `existsByEmail` e `existsByLogin`.
- A collation `utf8mb4_0900_ai_ci` do MySQL 8 já realiza comparações case-insensitive por padrão; ainda assim, recomenda-se normalizar `email` para minúsculas na camada de serviço na Sprint 2.
- Para o endpoint `PUT /api/v1/users/{id}` (onde reenviar o próprio `email` ou `login` não deve gerar erro 409), o `UsuarioRepository` já disponibiliza `existsByEmailAndIdNot` e `existsByLoginAndIdNot`.

---

## 7. CEP em `CHAR(8)` e alinhamento com o Contrato 1.3

**Decisão:** persistir apenas os 8 dígitos numéricos do CEP em `cep CHAR(8) NOT NULL`, anotado na classe `Endereco` com `@Column(name = "cep", nullable = false, length = 8, columnDefinition = "CHAR(8)")` para compatibilidade estrita com `ddl-auto=validate` no Hibernate 7.

**Alinhamento com a camada de serviço/DTO (Sprint 2 — Pedro e Lucas):**
- **Entrada (`POST` / `PUT`):** conforme o Contrato 1.3, a API aceita `00000-000` ou `00000000`; antes de persistir, a camada de serviço/mapeamento remove o hífen (`-`) para gravar exatamente 8 dígitos.
- **Saída (DTO de resposta):** a camada de DTO formata os 8 dígitos como `00000-000` para manter consistência com o exemplo de saída (`"cep": "01310-100"`) definido no Contrato 1.3.

---

## 8. Versionamento de schema com Flyway e validação pelo Hibernate

**Decisão:** toda criação e evolução de tabelas é gerenciada por migrations SQL versionadas pelo **Flyway** em `src/main/resources/db/migration/`, com `spring.jpa.hibernate.ddl-auto=validate` e `spring.jpa.open-in-view=false`.

**Regra operacional:** após o merge da `V1__create_usuario_table.sql` na branch `main`, o arquivo **nunca mais deve ser alterado**; qualquer ajuste futuro de schema deve ser feito por meio de uma nova migration (`V2__...sql`).

---

## DDL de Referência (`V1__create_usuario_table.sql`)

```sql
CREATE TABLE usuario (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    nome                  VARCHAR(100) NOT NULL,
    email                 VARCHAR(255) NOT NULL,
    login                 VARCHAR(50)  NOT NULL,
    senha_hash            VARCHAR(255) NOT NULL,
    tipo                  VARCHAR(30)  NOT NULL,
    rua                   VARCHAR(150) NOT NULL,
    numero                VARCHAR(20)  NOT NULL,
    cidade                VARCHAR(100) NOT NULL,
    cep                   CHAR(8)      NOT NULL,
    data_ultima_alteracao DATETIME     NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT uk_usuario_login UNIQUE (login),
    CONSTRAINT ck_usuario_tipo CHECK (tipo IN ('DONO_RESTAURANTE', 'CLIENTE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
```
