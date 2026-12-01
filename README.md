# Sistema de Gestão de Biblioteca/Acervo

Projeto incremental da disciplina de **Programação Orientada a Objetos** — DCX/CCAE/UFPB.

Este repositório é o ponto de partida do seu projeto. Ele compila, executa e tem testes passando, mas está **deliberadamente incompleto** e contém decisões de design questionáveis. Encontrá-las, justificá-las e corrigi-las faz parte da disciplina.

---

## Começando

Você precisa de **JDK 21** e **Maven**. No IntelliJ IDEA, abra a pasta do projeto e ele reconhece o `pom.xml` sozinho.

```bash
mvn -B verify      # compila e roda os testes
mvn -B test        # só os testes
```

Se tudo estiver certo, você verá `Tests run: 19, Failures: 0, Errors: 0, Skipped: 5`.

Os 5 pulados são os testes marcados com `@Disabled`: eles cobrem o que você ainda vai implementar. Remova a anotação de cada um quando implementar o método correspondente.

Se tudo estiver certo, você verá `BUILD SUCCESS`, sem falhas nem erros. Para rodar uma classe de teste só:

```bash
mvn -B test -Dtest=EncapsulamentoTest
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
├── Fabrica.java       ← nome e assinatura congelados; o corpo é seu
│
└── jogos/           ← ponto de partida; altere, mova, renomeie ou apague
    ├── Jogo.java
    ├── Exemplar.java
    ├── AcervoDeJogos.java
    ├── DadosdoUsuario.java
    ├── EmprestimosNaoImplementados.java
    ├── RelatoriosNaoImplementados.java
    └── Locadora.java

src/test/java/…       ← seus testes; comece pelos que já estão aqui
dados/                ← arquivos de exemplo
.github/workflows/    ← a integração contínua, já configurada
```

---

## As duas regras

**1. O pacote `contrato` é congelado.** Não renomeie, não altere assinaturas, não acrescente nem remova métodos. Os testes de correção são escritos contra esses tipos: se você mudar qualquer coisa ali, eles não compilam e a entrega não pode ser avaliada.

**2. `Fabrica.novaBiblioteca()` precisa continuar funcionando.** É por esse método que os testes obtêm o seu sistema. Você vai trocar o que ele devolve — não troque o nome, o pacote nem a assinatura. Cada chamada precisa devolver uma instância nova e independente.

Fora isso, **tudo é seu**. O pacote `inicial` não é modelo: é matéria-prima. Você pode reescrevê-lo inteiro.

---

## O que já funciona e o que falta

| Serviço | Situação |
|---|---|
| `AcervoService` | `cadastrarItem`, `buscarItem` e `listarItens` funcionam para os casos simples. O resto é seu. |
| `UsuarioService` | `cadastrarUsuario`, `buscarUsuario` e `listarUsuarios` funcionam. `desativar`/`reativar` são da Entrega 2. |
| `EmprestimoService` | Esqueleto. Entrega 2. |
| `RelatorioService` | Esqueleto. Entrega 3. |
| `Biblioteca.salvar/carregar` | Esqueleto. Entrega 2. |

Métodos ainda não implementados lançam `UnsupportedOperationException` com a indicação da entrega. Cada mensagem diz o que fazer.

---

## Um aviso honesto

O código do pacote `inicial` **tem problemas**. Alguns são de design e você vai reconhecê-los conforme a disciplina avançar. Pelo menos um é um defeito de comportamento que os testes atuais **não** pegam: o sistema faz a coisa errada em uma situação que ninguém testou ainda.

Isso é proposital. Encontrar esse tipo de defeito — reproduzir, escrever o teste que falha, corrigir, ver o teste passar — é uma das competências avaliadas. Não confie em suíte verde como prova de correção.

---

## Extensão autoral

Sua equipe escolhe um acervo próprio: jogos, filmes, quadrinhos, instrumentos, obras locais, recursos de laboratório. A extensão vive **por fora** do contrato — novos tipos, novos serviços, novas regras — e precisa incluir ao menos **uma regra de negócio própria**, documentada abaixo, que os testes de correção não conhecem e que você demonstra na defesa.

### Nossa extensão

> Nosso Acervo: Acervo de Jogos
> 
> Regra de negócio: Empréstimo por faixa etária de idade
> 
> O que ela muda no comportamento do sistema: Um cliente só pode alugar um jogo se sua idade for igual ou superior à classificação indicativa do jogo

### O que é:

Cada jogo tem uma classificação indicativa (0, 10, 12, 14, 16 ou 18 anos) e
cada usuário tem uma idade. A extensão recusa o empréstimo quando o usuário é
mais novo do que a classificação do jogo. A regra fica por fora do
contrato: o emprestar de EmprestimoService continua igual e não checa
idade.

### Como usar:

```java
Locadora locadora = new Locadora();
AcervoDeJogos acervo = (AcervoDeJogos) locadora.acervo();
DadosdoUsuario usuarios = (DadosdoUsuario) locadora.usuarios();

acervo.definirClassificacaoIndicativa("J1", 16);   // jogo indicado a partir de 16 anos
usuarios.definirIdade("U1", 15);                   // usuário com 15 anos

// lança IdadeInsuficienteException (15 < 16)
locadora.emprestarComVerificacaoDeIdade("T-1", "U1", LocalDate.of(2026, 1, 10));
```

### Regras:

- Idade maior ou igual à classificação: o empréstimo segue para oemprestar do contrato, com todas as regras dele.
- Idade menor: IdadeInsuficienteException (herda deOperacaoNaoPermitidaException). Nada muda no estado.
- Jogo sem classificação definida vale 0 (livre); usuário sem idade
- informada vale 0, então só pode levar jogos livres.
- Ordem de verificação: parâmetro inválido, tombo ou matrícula inexistente,
idade, e só então as regras do contrato (usuário inativo, exemplar
indisponível, limite de empréstimos).
- Classificação e idade são gravadas por salvar() e restauradas porcarregar().

### Onde está no código
| O quê | Onde |
|---|---|
| Regra de idade | Jogo.admiteIdade(int) |
| Serviço da extensão | jogos/EmprestimoComClassificacao |
| Exceção nova | jogos/IdadeInsuficienteException |
| Ponto de entrada | Locadora.emprestarComVerificacaoDeIdade |
| Definir classificação / idade | AcervoDeJogos.definirClassificacaoIndicativa, DadosdoUsuario.definirIdade |
| Testes | ClassificacaoIndicativaTest e os de idade em AcervoTest |

---

## Limitações conhecidas

- A regra de idade só vale por `Locadora.emprestarComVerificacaoDeIdade`; `biblioteca.emprestimos().emprestar(...)` (o contrato) não a aplica, de propósito, para não mudar o comportamento esperado pelos testes de correção.
- A idade começa em 0. Um usuário sem idade informada só empresta jogos com classificação 0.
- A reserva não confere a idade: um usuário pode reservar um jogo que ainda não pode emprestar.
- `desativarUsuario` só recusa quem tem empréstimo ativo. Um usuário desativado com reserva pendente continua na fila, e o exemplar separado para ele fica `RESERVADO` sem poder ser emprestado.
- `buscarPorTitulo` ainda duplica a lógica de `buscarPorCategoria` e não trata `null`.
- `Exemplar.setStatus` ainda é público.
- Os relatórios da Entrega 3 ainda não foram implementados (`RelatoriosNaoImplementados`).

---

## Uso de ferramentas de IA

O uso é permitido como apoio, desde que declarado em [`DECLARACAO-DE-USO-DE-IA.md`](DECLARACAO-DE-USO-DE-IA.md). Você continua responsável por explicar, testar e adaptar todo o código entregue — inclusive em uma alteração feita presencialmente, sem consulta, na defesa da Entrega 3.

---

## Equipe

| Nome | Matrícula | GitHub |
|---|---|---|
|Gustavo Coutinho | 20250104468 | gustacsdev |
|Alan Pierre | 20250144964 | Alan-Pierre75 |