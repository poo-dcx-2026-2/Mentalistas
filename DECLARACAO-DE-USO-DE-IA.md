# Declaração de uso de ferramentas de IA

Preencha e mantenha atualizado até a entrega final. A ausência da declaração, ou uma
declaração que não corresponde ao histórico do repositório, é tratada como problema de
autoria.

Usar IA não reduz a nota. Não conseguir explicar, testar e adaptar o que foi entregue,
sim.

## Equipe

| Nome | Matrícula |
|---|---|
| Gustavo Coutinho Soares | 20250104468 |
| Alan Pierre de Sousa Duarte | 20250144964 |

## Uso declarado

Uma linha por uso relevante. Se não houve uso, escreva "Não houve uso de ferramentas de IA".

### Entregas 1 e 2 (primeira etapa)

| Data        | Ferramenta | Finalidade                                                                                               | Arquivos/trechos afetados | O que foi revisado e alterado por vocês |
|-------------|----------|----------------------------------------------------------------------------------------------------------|---|---|
| 29/09/2026  | ChatGPT  | Auxílio na definição do domínio e das regras de negócio da locadora de jogos.                            |README e definição das regras do projeto|A equipe escolheu e adaptou a regra de negócio de empréstimo por faixa etária para o domínio de locadora de jogos.|
| 30/09/2026  | ChatGPT  | Auxílio na implementação das classes do domínio e integração com a fábrica.                              |Fabrica.java, Locadora.java, Jogo.java, Exemplar.java | O código foi revisado, adaptado à estrutura do projeto e ao contrato fornecido pela disciplina. |
| 01/10/2026  | ChatGPT  | Auxílio na identificação e correção de erros encontrados nos testes automatizados.                       |AcervoDeJogos.java e métodos relacionados ao acervo|A equipe analisou os erros dos testes, corrigiu a implementação e verificou o comportamento esperado.|
| 03/10/2026  | ChatGPT  | Auxílio na implementação do método de busca por título utilizando Stream e map.                          |AcervoDeJogos.java, método buscarPorTitulo |A equipe revisou e adaptou o código para atender às regras de busca, ordenação e contagem de exemplares disponíveis, realizando testes posteriormente.|
| 09/11/2026  | ChatGPT  | Auxílio na adaptação da classe de usuários para atender aos requisitos da Entrega 2.                     | DadosdoUsuario.java e Usuario.java  | A equipe revisou a implementação do armazenamento dos usuários, controle de situação ativa/inativa e quantidade de empréstimos ativos, mantendo a compatibilidade com o pacote contrato.  |
| 10/11/2026  | ChatGPT  | Auxílio na implementação e revisão das funcionalidades de empréstimos.                                   | EmprestimosDeJogos.java e Emprestimo.java | A equipe analisou e adaptou os métodos de empréstimo, devolução e consulta, considerando as regras de negócio, validações e exceções previstas no contrato. |
| 11/11/2026  | ChatGPT  | Auxílio na análise de erros e no desenvolvimento dos testes relacionados aos empréstimos e usuários.     | EmprestimosDeJogos.java, DadosdoUsuario.java e classes de teste  | A equipe revisou os cenários apresentados, adaptou as soluções e executou testes para verificar o funcionamento das operações. |
| 14/11/2026  | ChatGPT    | Auxílio na implementação da persistência de dados da locadora.                                           | Locadora.java, AcervoDeJogos.java, DadosdoUsuario.java e EmprestimosDeJogos.java  | A equipe revisou e adaptou os métodos salvar e carregar, incluindo a gravação e recuperação dos dados de jogos, exemplares, usuários, empréstimos e reservas.  |
| 14/11/2026  | ChatGPT    | Auxílio na elaboração e revisão dos testes de persistência e na verificação dos requisitos da Entrega 2. | Classes de teste, especialmente AcervoTest.java e testes de persistência  | A equipe analisou os cenários de teste, adaptou as implementações e executou a suíte de testes, verificando os resultados obtidos.  |

### Entregas 2 e 3 (reorganização, devolutivas e relatórios)

Nesta etapa a ferramenta usada foi o Claude (Anthropic), em conversa de chat, a partir do
código da equipe, dos enunciados, dos guias e das devolutivas anteriores. Em todos os usos
abaixo, a IA propôs código, testes ou texto; a equipe aplicou os arquivos em branches do
repositório, rodou `mvn -B verify` e integrou por pull request.

| Data       | Ferramenta | Finalidade                                                                                                                                                                                                                                                                                         | Arquivos/trechos afetados | O que foi revisado e alterado por vocês |
|------------|---|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---|---|
| 27/11/2026 | Claude | Auxílio na nálise do código contra os enunciados, guias e rubricas das Entregas 2 e 3, e definição da ordem de trabalho (testes primeiro, depois reservas, persistência, extensão e documentação).                                                                                                 | Nenhum arquivo foi alterado nesta etapa; resultou na lista de tarefas e nas divisões em pull requests. | A equipe conferiu a lista contra o enunciado e a rubrica e decidiu o que aplicar e em que ordem. |
| 27/11/2026 | Claude | Modelagem e implementação do ciclo de reserva no domínio (reserva que separa um exemplar, fila por item, exemplar RESERVADO só para o dono da reserva) e correção da ordem das exceções de emprestar, devolver e reservar.                                                                         | `Reserva.java`, `FilaDeReservas.java`, `Exemplar.java`, `Jogo.java`, `AcervoDeJogos.java`, `EmprestimosDeJogos.java`, trecho de reservas de `Locadora.java`, `CicloDeReservaTest.java`, `OrdemDasExcecoesTest.java`, `TesteDeBiblioteca.java` | A equipe aplicou os arquivos em branch própria, rodou a suíte, abriu pull request com revisão de outro integrante e passou a usar os testes como referência do comportamento da §3. |
| 30/11/2026 | Claude | Correção do teste `AcervoTest.devolverSemEmprestimoAtivo`, que usava um tombo inexistente e esperava a exceção errada.                                                                                                                                                                             | `AcervoTest.java` (um teste) | A equipe conferiu a §3.2 do enunciado, aplicou a correção em pull request separado e verificou que a suíte seguiu verde. |
| 30/11/2026 | Claude | Auxílio na extração da persistência da `Locadora` para classes próprias (gravação em arquivo temporário, leitura com try-with-resources, `initCause`, carga que não altera a memória se o arquivo estiver corrompido) e testes com `@TempDir`.                                                     | `ArquivoDeTabela.java`, `CampoDeTexto.java`, `DiretorioDeDados.java`, `ErrosDePersistencia.java`, `RepositorioEmArquivos.java`, `Locadora.java`, métodos `restaurar*` de `AcervoDeJogos.java` e `DadosdoUsuario.java`, `PersistenciaDaBibliotecaTest.java`, `ArquivoDeTabelaTest.java`, `.gitignore` | A equipe aplicou os arquivos, rodou os testes, criou as pastas `persistencia` em `src/main` e `src/test`, configurou o `.gitignore` da raiz e abriu pull request revisado. |
| 30/11/2026 | Claude | Extensão autoral (classificação indicativa por idade) movida para um serviço próprio, com exceção que herda de `OperacaoNaoPermitidaException`, e testes da regra.                                                                                                                                 | `IdadeInsuficienteException.java`, `EmprestimoComClassificacao.java`, `Jogo.java`, `Usuario.java`, `AcervoDeJogos.java`, `DadosdoUsuario.java`, `Locadora.java`, `ClassificacaoIndicativaTest.java`, dois testes de `AcervoTest.java`, seção da extensão no README | A equipe aplicou os arquivos, atualizou os dois testes que esperavam `IllegalArgumentException`, colou a seção no README e abriu pull request revisado. |
| 30/11/2026 | Claude | Testes de `desativarUsuario` e `reativarUsuario` e correção da validação de matrícula nula ou em branco.                                                                                                                                                                                           | `UsuarioAtivacaoTest.java`, `DadosdoUsuario.java` | A equipe aplicou os arquivos, conferiu a ordem de verificação da §3.1 e abriu pull request revisado. |
| 01/12/2026 | Claude | Refatorações dos cheiros da Entrega 1: busca única de jogo e exemplar, encapsulamento das listas internas (`Jogo.adicionarExemplar`, visões somente leitura) e busca comum de itens (`buscarPorTitulo`, `buscarPorCategoria`, `listarItens`), cada uma com teste de caracterização antes e depois. | `AcervoDeJogos.java`, `EmprestimosDeJogos.java`, `EmprestimoComClassificacao.java`, `DadosdoUsuario.java`, `Jogo.java`, `RecursoNaoEncontradoTest.java`, `EncapsulamentoTest.java`, `JogoTest.java`, `BuscaDeItensTest.java` | A equipe aplicou cada refatoração em pull request separado, primeiro os testes e depois a mudança, e conferiu que a suíte continuou verde. |
| 01/12/2026 | Claude | Redação de `docs/decisoes.md` (decisões de design, com contexto, decisão, alternativa rejeitada e consequência), de `docs/modelo.puml` e de trechos do README (mapa do projeto, onde ficam os dados, limitações).                                                                                  | `docs/decisoes.md`, `docs/modelo.puml`, `README.md` | A equipe revisou os textos contra o código, ajustou o que não correspondia e integrou por pull request. |
| 01/12/2026 | Claude | Implementação dos quatro relatórios da Entrega 3 com Streams e dos testes (inclusive parametrizados e casos-limite), escritos antes da implementação.                                                                                                                                              | `RelatoriosDeJogos.java`, `Locadora.java`, `TesteDeRelatorios.java`, `EmprestimosPorCategoriaTest.java`, `TaxaDeOcupacaoTest.java`, `ItensMaisEmprestadosTest.java`, `UsuariosComAtrasoTest.java`, `RelatoriosSomenteLeituraTest.java`, `RelatoriosAposCarregarTest.java` | Cada integrante ficou com um relatório e os seus testes, aplicou o trecho correspondente em pull request próprio e revisou o de outro integrante. |
| 02/12/2026 | Claude | Auxílio na correção dos pontos das devolutivas das Entregas 1 e 2: ordenação de `listarExemplares` por tombo, testes de regressão da comparação de `String`, testes de isolamento de falhas, Javadoc dos métodos públicos, justificativa das coleções e relato do defeito no README.               | `AcervoDeJogos.java` e demais classes de `jogos/` e `persistencia/` (Javadoc), `ExemplaresOrdenadosPorTomboTest.java`, `RegressaoComparacaoDeStringTest.java`, `IsolamentoDeFalhasTest.java`, `README.md`, `docs/decisoes.md` | A equipe aplicou as correções em pull requests separados, conferiu o texto do relato do defeito com o que de fato observou e verificou que o diff do Javadoc alterou só comentários. |
| 02/12/2026 | Claude | Atualização de `docs/decisoes.md` e `docs/modelo.puml` com as decisões e a classe de relatórios da Entrega 3, e redação desta declaração.                                                                                                                                                          | `docs/decisoes.md`, `docs/modelo.puml`, `README.md`, `DECLARACAO-DE-USO-DE-IA.md` | A equipe gerou a imagem do UML, conferiu os documentos contra o código e preencheu as datas e a revisão desta declaração. |

### Observações

- As regras de negócio do projeto, inclusive a extensão autoral de classificação indicativa,
  foram definidas pela equipe. A IA ajudou a implementá-las e a testá-las.
- As verificações feitas pela IA foram feitas fora do repositório, sem o Maven do projeto.
  Quem rodou `mvn -B verify` e conferiu o pipeline foi a equipe.
- Nenhum trecho do pacote `contrato` foi alterado.

## Compromisso

Ao entregar, a equipe declara que:

- entende cada trecho do código entregue e consegue explicá-lo oralmente;
- testou o que foi gerado, e não apenas verificou que compila;
- adaptou o que foi gerado ao contrato e às decisões de design do projeto;
- manteve esta declaração de acordo com o histórico de commits e pull requests do repositório.

Assinaturas (nome e data)

Gustavo Coutinho Soares 02/12/2026
Alan Pierre de Sousa Duarte 02/12/2026