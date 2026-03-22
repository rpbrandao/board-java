# 📋 Kanban Board — Java + H2 + Liquibase

> Implementação de um **quadro Kanban** em Java puro com persistência em banco H2 embarcado e migração de schema via Liquibase. Fork e evolução do projeto [DIO Board](https://github.com/digitalinnovationone/board).

<div align="center">

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-C71A36?style=flat&logo=apache-maven&logoColor=white)
![H2](https://img.shields.io/badge/H2-Database-1021FF?style=flat)
![Liquibase](https://img.shields.io/badge/Liquibase-4.27-2962FF?style=flat)
![JUnit5](https://img.shields.io/badge/JUnit-5-25A162?style=flat&logo=junit5&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green?style=flat)

</div>

---

## 📋 Funcionalidades

- Criar boards com colunas customizáveis (INITIAL → PENDING → FINAL + CANCEL)
- Criar, mover, cancelar e deletar cards
- Bloquear/desbloquear cards com motivo
- Persistência automática em banco H2 (arquivo local)
- Migração de schema via Liquibase
- Interface de linha de comando com cores ANSI
- Testes unitários com JUnit 5 + Mockito

---

## 🏗️ Arquitetura

```
com.dio.board/
├── model/
│   ├── Board.java                  # Aggregate root — lista de colunas
│   ├── BoardColumn.java            # Coluna do quadro — lista de cards
│   ├── Card.java                   # Card com block/unblock
│   └── BoardColumnKindEnum.java    # INITIAL | PENDING | FINAL | CANCEL
├── repository/
│   ├── DatabaseConfig.java         # JDBC connection factory (H2)
│   └── BoardRepository.java        # CRUD com JDBC puro (sem ORM)
├── service/
│   └── BoardService.java           # Regras de negócio
├── ui/
│   └── BoardMenu.java              # Interface CLI com menus
├── exception/
│   ├── EntityNotFoundException.java
│   ├── CardBlockedException.java
│   └── InvalidBoardOperationException.java
└── Main.java                       # Entry point + Liquibase migrations
```

### Regras de negócio

| Regra | Descrição |
|-------|-----------|
| Board válido | Exatamente 1 coluna INITIAL, 1 FINAL, 1 CANCEL |
| Card bloqueado | Não pode ser movido enquanto `blocked = true` |
| CANCEL direto | Card pode ir para CANCEL de qualquer coluna |
| FINAL | Card no FINAL não pode avançar mais |
| Motivo de bloqueio | Campo obrigatório e não pode ser vazio |

---

## 🚀 Como Rodar

### Pré-requisitos

- Java 17+
- Maven 3.9+

### Compilar e executar

```bash
git clone https://github.com/SEU_USUARIO/board.git
cd board

# Compilar
mvn clean package -DskipTests

# Executar
java --enable-preview -jar target/board.jar
```

### Executar testes

```bash
mvn test
```

---

## 💾 Banco de Dados

O projeto usa **H2 embarcado em modo arquivo** — os dados persistem entre execuções no arquivo `board-data.mv.db` criado na pasta onde o programa é executado.

O schema é criado e atualizado automaticamente via **Liquibase** ao iniciar o programa.

### Schema

```sql
board
  id   BIGINT PK AUTOINCREMENT
  name VARCHAR(255)

board_column
  id        BIGINT PK AUTOINCREMENT
  name      VARCHAR(255)
  col_order INT
  kind      VARCHAR(50)   -- INITIAL | PENDING | FINAL | CANCEL
  board_id  BIGINT FK → board

card
  id           BIGINT PK AUTOINCREMENT
  title        VARCHAR(255)
  description  TEXT
  blocked      BOOLEAN
  block_reason VARCHAR(500)
  created_at   TIMESTAMP
  updated_at   TIMESTAMP
  column_id    BIGINT FK → board_column
```

---

## 🧪 Testes

```
BoardServiceTest
  ✔ createBoard — happy path
  ✔ createBoard — throws when missing CANCEL column
  ✔ moveCardForward — advances column
  ✔ moveCardForward — blocked card throws
  ✔ moveCardForward — at FINAL throws
  ✔ cancelCard — moves to CANCEL
  ✔ blockCard — sets state
  ✔ blockCard — already blocked throws
  ✔ unblockCard — clears state
  ✔ unblockCard — not blocked throws

BoardModelTest
  ✔ Board.isValid() — valid board
  ✔ Board.isValid() — missing CANCEL
  ✔ Board.getNextColumn() — skips CANCEL
  ✔ Board.getNextColumn() — empty at FINAL
  ✔ Card.block() — sets state
  ✔ Card.block() — blank reason throws
  ✔ Card.unblock() — clears state
  ✔ BoardColumn.cardCount()
```

---

## 📚 Referências

- [Repositório original DIO](https://github.com/digitalinnovationone/board)
- [H2 Database](https://h2database.com)
- [Liquibase Docs](https://docs.liquibase.com)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
