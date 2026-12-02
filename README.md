# Sistema de Gestão de Biblioteca/Acervo

Projeto incremental da disciplina de **Programação Orientada a Objetos** — DCX/CCAE/UFPB.

Nosso acervo é uma **locadora de jogos**. O sistema cadastra jogos e exemplares, usuários, empréstimos, devoluções e reservas, grava e carrega tudo em arquivos e gera quatro relatórios com Streams. Esta é a versão da Entrega 3.

---

## Como compilar e rodar os testes

Você precisa de **JDK 21** e **Maven**. No IntelliJ IDEA, abra a pasta do projeto e ele reconhece o `pom.xml` sozinho.

```bash
mvn -B verify      # compila e roda todos os testes
mvn -B test        # só os testes
```

Se tudo estiver certo, você verá `BUILD SUCCESS`, sem falhas nem erros. Para rodar uma classe de teste só:

```bash
mvn -B test -Dtest=UsuariosComAtrasoTest
```

---

## Como rodar o DemoRelatorios

O `DemoRelatorios` monta uma biblioteca pela `Fabrica`, faz alguns empréstimos e imprime os quatro relatórios.

```bash
mvn -B compile
java -cp target/classes br.ufpb.dcx.poo.biblioteca.DemoRelatorios
```

---

## Onde ficam os dados

Os dados ficam em `jogos.txt`, `exemplares.txt`, `usuarios.txt`, `emprestimos.txt` e `reservas.txt`. `salvar()` e `carregar()` usam a pasta `dados/` ou, se existir, o diretório da propriedade de sistema `biblioteca.dados` (`-Dbiblioteca.dados=/outro/caminho`). `Fabrica.novaBiblioteca()` não lê nada do disco: quem carrega é quem chama `carregar()`.

---

## Documentação

- [`docs/decisoes.md`](docs/decisoes.md): decisões de projeto, com a alternativa rejeitada de cada uma
- [`docs/modelo.puml`](docs/modelo.puml): diagrama de classes (PlantUML)

---

## Mapa do projeto

```
src/main/java/br/ufpb/dcx/poo/biblioteca/
├── contrato/          ← CONGELADO. Não edite nada aqui.
│   ├── Biblioteca.java              ponto único de acesso aos serviços
│   ├── AcervoService.java           itens e exemplares
│   ├── UsuarioService.java          usuários
│   ├── EmprestimoService.java       empréstimos, devoluções e reservas
│   ├── RelatorioService.java        consultas e importação em lote
│   ├── *View.java                   o que as consultas devolvem
│   ├── Status*.java                 estados de exemplar e de empréstimo
│   └── excecoes/                    a hierarquia de erros do sistema
│
├── Fabrica.java       ← devolve uma Locadora nova e vazia a cada chamada
│
├── jogos/             ← implementação do contrato e extensão autoral
│   ├── Locadora.java                  Facade: porta única do sistema
│   ├── AcervoDeJogos.java             itens e exemplares
│   ├── DadosdoUsuario.java            usuários
│   ├── EmprestimosDeJogos.java        empréstimos, devoluções e reservas
│   ├── RelatoriosDeJogos.java         os quatro relatórios (Streams)
│   ├── Jogo, Exemplar, Usuario, Emprestimo, Reserva, FilaDeReservas
│   ├── RepositorioEmArquivos.java     conversão entre objetos e arquivos
│   ├── EmprestimoComClassificacao.java   extensão autoral
│   └── IdadeInsuficienteException.java   extensão autoral
│
└── persistencia/      ← leitura e gravação segura de arquivos
    ├── ArquivoDeTabela.java
    ├── CampoDeTexto.java
    ├── DiretorioDeDados.java
    └── ErrosDePersistencia.java

src/test/java/…        ← testes da equipe
dados/                 ← arquivos de exemplo
.github/workflows/     ← a integração contínua
```

---

## As duas regras

**1. O pacote `contrato` é congelado.** Não renomeie, não altere assinaturas, não acrescente nem remova métodos.

**2. `Fabrica.novaBiblioteca()` precisa continuar funcionando.** Cada chamada devolve uma instância nova e independente, vazia, sem carregar nada do disco. Não há estado `static` compartilhado.

---

## Relatórios

Os relatórios são lidos por `biblioteca.relatorios()` e só leem o estado, nunca alteram nada.

| Método | O que devolve |
|---|---|
| `emprestimosPorCategoria()` | Mapa da categoria (em minúsculas) para o número de empréstimos, ativos e devolvidos. Categoria sem empréstimo não aparece. |
| `taxaDeOcupacaoDoAcervo()` | Exemplares `EMPRESTADO` divididos pelos exemplares em circulação (todos menos os `INDISPONIVEL`), entre 0.0 e 1.0. Sem exemplares em circulação, 0.0. |
| `itensMaisEmprestados(n)` | Os `n` itens com mais empréstimos, do maior para o menor; empate por título sem diferenciar maiúsculas. `n <= 0` lança `DadosInvalidosException`. |
| `usuariosComAtraso(data)` | Usuários com empréstimo não devolvido e data prevista anterior a `data`, cada um uma vez, em ordem de matrícula. `data` nula lança `DadosInvalidosException`. |

---

## Extensão autoral

> Nosso acervo: Acervo de Jogos
>
> Regra de negócio: Empréstimo por faixa etária
>
> O que ela muda no comportamento do sistema: um usuário só pode alugar um jogo se sua idade for igual ou superior à classificação indicativa do jogo.

### O que é

Cada jogo tem uma classificação indicativa (0, 10, 12, 14, 16 ou 18 anos) e cada usuário tem uma idade. A extensão recusa o empréstimo quando o usuário é mais novo do que a classificação do jogo. A regra fica por fora do contrato: o `emprestar` de `EmprestimoService` continua igual e não checa idade.

### Como usar

```java
Locadora locadora = new Locadora();
AcervoDeJogos acervo = (AcervoDeJogos) locadora.acervo();
DadosdoUsuario usuarios = (DadosdoUsuario) locadora.usuarios();

acervo.definirClassificacaoIndicativa("J1", 16);   // jogo indicado a partir de 16 anos
usuarios.definirIdade("U1", 15);                   // usuário com 15 anos

// lança IdadeInsuficienteException (15 < 16)
locadora.emprestarComVerificacaoDeIdade("T-1", "U1", LocalDate.of(2026, 1, 10));
```

### Regras

- Idade maior ou igual à classificação: o empréstimo segue para o `emprestar` do contrato, com todas as regras dele.
- Idade menor: `IdadeInsuficienteException` (herda de `OperacaoNaoPermitidaException`). Nada muda no estado.
- Jogo sem classificação definida vale 0 (livre); usuário sem idade informada vale 0, então só pode levar jogos livres.
- Ordem de verificação: parâmetro inválido, tombo ou matrícula inexistente, idade e, só então, as regras do contrato (usuário inativo, exemplar indisponível, limite de empréstimos).
- Classificação e idade são gravadas por `salvar()` e restauradas por `carregar()`.

### Onde está no código

| O quê | Onde |
|---|---|
| Regra de idade | `Jogo.admiteIdade(int)` |
| Serviço da extensão | `jogos/EmprestimoComClassificacao` |
| Exceção nova | `jogos/IdadeInsuficienteException` |
| Ponto de entrada | `Locadora.emprestarComVerificacaoDeIdade` |
| Definir classificação / idade | `AcervoDeJogos.definirClassificacaoIndicativa`, `DadosdoUsuario.definirIdade` |
| Testes | `ClassificacaoIndicativaTest` e os de idade em `AcervoTest` |

---

## Limitações conhecidas

- A regra de idade só vale por `Locadora.emprestarComVerificacaoDeIdade`; `biblioteca.emprestimos().emprestar(...)` (o contrato) não a aplica, de propósito, para não mudar o comportamento esperado pelos testes de correção.
- A idade começa em 0. Um usuário sem idade informada só empresta jogos com classificação 0.
- A reserva não confere a idade: um usuário pode reservar um jogo que ainda não pode emprestar.
- `desativarUsuario` só recusa quem tem empréstimo ativo. Um usuário desativado com reserva pendente continua na fila, e o exemplar separado para ele fica `RESERVADO` sem poder ser emprestado (a razão de não corrigir está em `docs/decisoes.md`).
- `biblioteca.relatorios()` devolve uma instância nova a cada chamada. Quem guarda a referência e depois chama `carregar()` continua vendo o estado anterior e deve pedir `relatorios()` de novo.
- `importarItensEmLote` não foi implementado: lança `UnsupportedOperationException`, pois não faz parte desta entrega e o contrato não pode mudar.
- A tela Swing, a importação em lote e a concorrência não fazem parte desta entrega.

---

## Uso de ferramentas de IA

O uso é permitido como apoio, desde que declarado em [`DECLARACAO-DE-USO-DE-IA.md`](DECLARACAO-DE-USO-DE-IA.md). Continuamos responsáveis por explicar, testar e adaptar todo o código entregue.

---

## Equipe

| Nome | Matrícula | GitHub |
|---|---|---|
| Gustavo Coutinho | 20250104468 | gustacsdev |
| Alan Pierre | 20250144964 | Alan-Pierre75 |