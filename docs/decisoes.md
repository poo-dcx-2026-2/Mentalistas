# Decisões de projeto

Cada decisão segue o formato: contexto, decisão, alternativa rejeitada e consequência.

## Entregas 1 e 2

### Fila de reservas: composição em vez de herança

**Contexto:** A reserva precisa respeitar a ordem de chegada.

**Decisão:** `FilaDeReservas` tem uma `List<Reserva>` privada e expõe só `entrar`, `remover`, `primeiraSemExemplar`, `buscar`, `temReservaDe`, `posicaoDe`, `estaVazia` e `emOrdem` (cópia imutável).

**Alternativa rejeitada:** `FilaDeReservas extends ArrayList<Reserva>`: exporia `add(int, ...)`, `set` e `clear`, e qualquer classe poderia furar a fila.

**Consequência:** A ordem só muda por métodos da própria fila. Cada `Jogo` tem a sua fila, o que torna a fila por item automática.

### GRASP Criador: o Jogo cria os próprios exemplares

**Contexto:** `AcervoDeJogos.adicionarExemplar` e `restaurarExemplar` faziam `jogo.getExemplares().add(...)`, alterando de fora a lista interna do `Jogo`.

**Decisão:** Novo método `Jogo.adicionarExemplar(tombo)`, visível só no pacote. O `Jogo` contém os `Exemplar`, então é o criador natural.

**Alternativa rejeitada:** Manter a criação no `AcervoDeJogos`, o que obrigava a expor a lista do jogo.

**Consequência:** A criação fica junto de quem guarda os dados. A regra de tombo repetido continua no `AcervoDeJogos`, porque um `Jogo` isolado não enxerga os tombos dos outros; como o método é de pacote, código de fora não a contorna.

### Listas internas expostas só como visão somente leitura

**Contexto:** `Jogo.getExemplares()` e `AcervoDeJogos.itens()` devolviam a lista interna.

**Decisão:** Os dois passam a devolver `Collections.unmodifiableList`.

**Alternativa rejeitada:** Cópia defensiva: protege igualmente, mas aloca a cada chamada e entrega um retrato que pode ficar desatualizado.

**Consequência:** Nenhum comportamento observável mudou. Os dois testes de `EncapsulamentoTest` falharam antes da mudança e passam depois (commit 1 com os testes, commit 2 com a refatoração).

### GRASP Especialista: a regra fica em quem tem os dados

**Contexto:** O risco do serviço que faz tudo (domínio anêmico) é `EmprestimosDeJogos` virar o dono de todas as regras.

**Decisão:** Cada pergunta é respondida pelo objeto que tem a informação:

- `Emprestimo.estaAtrasadoEm(data)`: tem as datas;
- `Jogo.temExemplarDisponivel()`: tem os exemplares;
- `Exemplar.podeSerEmprestadoPara(usuario)`: tem o status e a reserva dona;
- `Jogo.admiteIdade(idade)`: tem a classificação indicativa.

**Alternativa rejeitada:** Deixar essas comparações no serviço, lendo getters das entidades.

**Consequência:** `EmprestimosDeJogos` orquestra (valida, cria, atualiza estado) e as regras são testáveis sem passar por ele.

### Usuario conta os próprios empréstimos ativos

**Contexto:** `UsuarioView` precisa de `emprestimosAtivos`, e `emprestar` e `desativarUsuario` dependem dele.

**Decisão:** `Usuario` guarda um contador (`registrarEmprestimo` e `registrarDevolucao`, de pacote). Na carga do arquivo, `restaurarEmprestimo` reconstrói o contador a partir dos empréstimos ativos.

**Alternativa rejeitada:** O serviço de empréstimos contar os ativos do usuário a cada consulta: menos acoplamento entre `Usuario` e `Emprestimo`, mas a conta ficaria fora de quem a usa.

**Consequência:** Consultar é barato e simples. O custo é que o contador precisa ser mantido em sincronia: só emprestar, devolver e a restauração o alteram, e os métodos são de pacote para impedir que de fora ele seja mexido.

### Reserva separa um exemplar, e o exemplar conhece a reserva dona

**Contexto:** Na devolução, o exemplar fica guardado para a reserva mais antiga sem exemplar; só o usuário dela pode levá-lo.

**Decisão:** `Reserva.separar(exemplar)` guarda o exemplar e chama `Exemplar.guardarPara(reserva)`, que muda o status para `RESERVADO` e registra a `reservaDona`. `liberarExemplar` desfaz as duas pontas e não decide o novo status: quem chama escolhe entre outra reserva, `DISPONIVEL` ou `INDISPONIVEL` (`destinarExemplarLiberado`, `baixarExemplar`).

**Alternativa rejeitada:** Só a reserva conhecer o exemplar: `podeSerEmprestadoPara` teria de procurar a reserva em toda a fila.

**Consequência:** A associação é bidirecional e pode ficar inconsistente. Por isso as duas pontas só mudam por `separar` e `liberarExemplar`, e a carga do arquivo confere `RESERVADO` sem reserva e `EMPRESTADO` sem empréstimo ativo.

### Facade: Locadora como porta única

**Contexto:** O contrato define `Biblioteca` como ponto de acesso aos quatro serviços e a `salvar`/`carregar`.

**Decisão:** `Locadora` implementa `Biblioteca` e delega. Não faz E/S: a conversão é do `RepositorioEmArquivos` e a leitura e gravação do `ArquivoDeTabela`. Quem está fora só recebe visões, nunca entidades.

**Alternativa rejeitada:** Os serviços lerem e gravarem os próprios arquivos, o que misturaria regra de negócio com formato de arquivo.

**Consequência:** Trocar o formato de persistência não toca nas regras.

### Persistência: gravar com segurança e carregar ao lado

**Contexto:** Um arquivo corrompido não pode deixar a biblioteca pela metade, e um salvamento que falha no meio não pode apagar o arquivo bom.

**Decisão:**

- `salvar`: grava cada arquivo em temporário; se algum falhar, descarta todos; só então publica os cinco.
- `carregar`: monta `AcervoDeJogos`, `DadosdoUsuario` e `EmprestimosDeJogos` novos e só os adota no fim; se qualquer linha for inválida, o estado em memória continua o de antes.
- Ordem de carga: jogos, exemplares, usuários, empréstimos e reservas, porque cada arquivo referencia o anterior.
- `DiretorioDeDados.atual()` é chamado dentro de `salvar` e `carregar`, não no construtor, porque os testes definem `biblioteca.dados` depois de criar a biblioteca.

**Alternativa rejeitada:** Carregar direto nos objetos atuais: uma linha ruim deixaria o sistema com metade dos dados novos.

**Consequência:** Pasta ou arquivos ausentes resultam em estado vazio, e erro de formato vira `PersistenciaException` com o número da linha.

### Extensão autoral por fora do contrato: classificação indicativa

**Contexto:** A regra própria é que o usuário só empresta um jogo se a idade dele for maior ou igual à classificação indicativa.

**Decisão:** `EmprestimoComClassificacao` confere a idade e delega a `EmprestimosDeJogos.emprestar`, que mantém todas as regras e a ordem de exceções do contrato. A `Locadora` expõe `emprestarComVerificacaoDeIdade`, criando o serviço a cada chamada para sempre usar o estado atual, inclusive depois de `carregar()`. `IdadeInsuficienteException` estende `OperacaoNaoPermitidaException`.

**Alternativa rejeitada:** Colocar a regra dentro de `EmprestimosDeJogos.emprestar`. Usuários sem idade informada (idade 0) seriam recusados em jogos classificados, o que mudaria o comportamento do contrato e quebraria os testes de correção.

**Consequência:** A regra só vale por `emprestarComVerificacaoDeIdade`. Quem chama `biblioteca.emprestimos().emprestar(...)` pelo contrato não a encontra. Ordem das verificações: parâmetros inválidos, tombo ou matrícula inexistente, idade insuficiente e, só então, usuário inativo, exemplar indisponível e limite.

## Entrega 3: relatórios

Os quatro relatórios ficam em `RelatoriosDeJogos`, que implementa `RelatorioService`. Todos usam Streams; nenhum foi escrito com laço.

### Relatórios só leem: classe própria, criada a cada chamada

**Contexto:** Os relatórios precisam enxergar acervo, usuários e empréstimos sem alterar nada. Além disso, `Locadora.carregar()` troca os três serviços por instâncias novas, então um relatório guardado de antes olharia dados velhos.

**Decisão:** `RelatoriosDeJogos` recebe os três serviços no construtor e só usa métodos de leitura: `listarTodosEmprestimos()` (devolve cópia da lista) e `itens()` (visão somente leitura). `Locadora.relatorios()` cria uma instância nova a cada chamada, como já é feito com `EmprestimoComClassificacao`. O resultado de cada método sai da operação terminal do pipeline; nenhum lambda altera variável de fora.

**Alternativa rejeitada:** Guardar um único `RelatoriosDeJogos` como campo da `Locadora`: precisaria ser recriado dentro de `carregar()`, e esquecer isso deixaria os relatórios com o estado anterior.

**Consequência:** Quem guarda a referência devolvida por `biblioteca.relatorios()` e depois chama `carregar()` continua vendo o estado antigo; deve pedir `relatorios()` de novo (`RelatoriosAposCarregarTest` cobre o caso de pedir depois de carregar). Criar o objeto é barato, pois ele só guarda três referências.

### emprestimosPorCategoria: Stream com groupingBy

**Contexto:** O relatório conta empréstimos (ativos e devolvidos) por categoria, somando "Livro" e "livro" na mesma chave, em minúsculas, e omitindo categorias sem empréstimo.

**Decisão:** Stream sobre todos os empréstimos: `map` para a categoria do item, `filter` para descartar categoria nula, `map` para minúsculas com `Locale.ROOT` e `collect(groupingBy(identity, TreeMap::new, counting()))`. Categoria sem empréstimo não aparece por construção, porque só se agrupa o que existe. Sem empréstimos, o resultado é um mapa vazio.

**Alternativa rejeitada:** Laço com `mapa.merge(categoria, 1L, Long::sum)`. Funciona e é curto, mas mistura a normalização e a contagem num bloco que altera o mapa; o pipeline lê como uma frase e o coletor já faz a contagem.

**Consequência:** `TreeMap` dá ordem alfabética previsível das chaves, útil em testes e na demonstração. `Locale.ROOT` evita que o resultado dependa do idioma da máquina. O contrato pede só `Map<String, Long>`, então o tipo concreto não é exposto.

### taxaDeOcupacaoDoAcervo: duas contagens em Stream

**Contexto:** A taxa é exemplares `EMPRESTADO` divididos pelos exemplares em circulação (todos menos os `INDISPONIVEL`), entre 0.0 e 1.0, e 0.0 quando não há exemplar em circulação.

**Decisão:** Um método privado `exemplares()` devolve o `Stream<Exemplar>` de todos os jogos (`flatMap`). O relatório conta em circulação (`filter(status != INDISPONIVEL).count()`), devolve 0.0 se for zero e só então conta os emprestados e divide. `RESERVADO` conta como em circulação, mas não como emprestado.

**Alternativa rejeitada:** Um laço com dois contadores, percorrendo os exemplares uma vez só. Seria mais eficiente, mas os contadores seriam alterados dentro do laço, e cada `count()` em Stream diz em uma linha o que está sendo contado.

**Consequência:** Os exemplares são percorridos duas vezes. Para o tamanho de um acervo de biblioteca isso é irrelevante. O retorno antecipado evita a divisão por zero sem depender de `NaN`.

### itensMaisEmprestados: contagem por item e Comparator nomeado

**Contexto:** O relatório devolve os n itens com mais empréstimos (ativos e devolvidos), do maior para o menor, desempatando pelo título sem diferenciar maiúsculas. Item sem empréstimo não aparece, e n menor ou igual a zero é inválido.

**Decisão:** Valida `n` primeiro e lança `DadosInvalidosException` antes de qualquer leitura. Depois: `groupingBy(Jogo, counting())` sobre os empréstimos, `entrySet().stream()`, `sorted(MAIS_EMPRESTADOS_PRIMEIRO)`, `limit(n)`, `map(paraView)` e `toList()`. O critério de ordem é uma constante `Comparator` com nome: quantidade decrescente, depois título com `String.CASE_INSENSITIVE_ORDER`, depois código.

**Alternativa rejeitada:** Escrever o `Comparator` dentro do `sorted(...)`. Deixaria o pipeline longo e esconderia a regra de desempate, que é a parte que o enunciado destaca.

**Consequência:** Item sem empréstimo não entra porque o agrupamento parte dos empréstimos, e `limit(n)` com n maior que o total devolve os que houver. O código é o terceiro critério e garante ordem determinística quando dois itens têm o mesmo título ignorando maiúsculas. As visões são criadas no momento da consulta, então refletem o estado atual.

### usuariosComAtraso: filtro, distinct e ordenação

**Contexto:** O relatório lista os usuários com pelo menos um empréstimo não devolvido cuja data prevista é anterior à data consultada, cada um uma vez, em ordem de matrícula. No próprio dia previsto ainda não há atraso.

**Decisão:** Valida a data (nula lança `DadosInvalidosException`). Depois: `filter(emprestimo -> emprestimo.estaAtrasadoEm(data))`, `map(Emprestimo::getUsuario)`, `distinct()`, `sorted(comparing(Usuario::getMatricula))`, `map(paraView)` e `toList()`. A regra do atraso fica em `Emprestimo.estaAtrasadoEm`, a mesma usada por `listarAtrasados`, em vez de repetir a comparação de datas no relatório.

**Alternativa rejeitada:** Laço que acumula matrículas num `Set` ou `TreeSet` de fora. Funciona, mas é exatamente o efeito colateral num acumulador externo que a entrega pede para evitar, e duplicaria a regra de atraso.

**Consequência:** `distinct()` compara por identidade, o que é correto porque `DadosdoUsuario` mantém uma única instância de `Usuario` por matrícula, inclusive depois de `carregar()`. Se um dia houver duas instâncias para a mesma matrícula, será preciso agrupar pela matrícula. A fronteira (`data` igual à data prevista não é atraso) é coberta por teste parametrizado.

### importarItensEmLote: fora desta entrega

**Contexto:** O método está marcado [E3] no contrato, mas o enunciado não o cobra e o contrato é congelado.

**Decisão:** Continua lançando `UnsupportedOperationException` com mensagem explicativa.

**Alternativa rejeitada:** Removê-lo de `RelatoriosDeJogos`: a classe deixaria de implementar `RelatorioService`, e o contrato não pode mudar.

**Consequência:** É uma limitação conhecida, registrada no README.

## Entrega 3: consolidação

### Exemplar.setStatus deixa de ser público

**Contexto:** A devolutiva apontou que qualquer classe podia mudar o status de um exemplar de fora, contornando as regras de empréstimo, reserva e baixa.

**Decisão:** `setStatus` passa a ser visível só no pacote `jogos`, onde ficam os únicos chamadores (`AcervoDeJogos` e `EmprestimosDeJogos`). Quem está fora só altera o status pelas operações do contrato.

**Alternativa rejeitada:** Manter público e confiar em convenção. O compilador deixaria de impedir o erro.

**Consequência:** Nenhum teste usava `setStatus` de fora, então nada mudou no comportamento. Dentro do pacote ainda é possível chamá-lo diretamente; a disciplina continua a cargo de `EmprestimosDeJogos` e `AcervoDeJogos`.

### Pacote inicial removido

**Contexto:** O código de partida (`AcervoEmMemoria`, `BibliotecaInicial` e outros) ficou sem uso depois que a `Fabrica` passou a devolver `Locadora`.

**Decisão:** Apagar o pacote `inicial`.

**Alternativa rejeitada:** Deixá-lo como referência. Código morto confunde quem lê o projeto e não é coberto por teste nenhum.

**Consequência:** O histórico do Git guarda o código antigo, se for preciso consultar.

### buscarPorTitulo ignora maiúsculas com Locale.ROOT

**Contexto:** `buscarPorTitulo` já tratava `null` e reaproveitava o helper `buscar`, mas usava `toLowerCase()` sem `Locale`, enquanto o relatório de categorias usa `Locale.ROOT`.

**Decisão:** Usar `toLowerCase(Locale.ROOT)` nos dois pontos da busca por título.

**Alternativa rejeitada:** Manter o `Locale` padrão da máquina: o resultado da busca poderia variar conforme o idioma do sistema.

**Consequência:** Comportamento igual em qualquer máquina e coerente com o restante do projeto.

### Usuário desativado com reserva pendente: não corrigido

**Contexto:** `desativarUsuario` só recusa quem tem empréstimo ativo. Um usuário desativado com reserva pendente continua na fila, e o exemplar separado para ele fica `RESERVADO` sem poder ser emprestado.

**Decisão:** Não alterar neste momento e documentar como limitação conhecida.

**Alternativa rejeitada:** Recusar a desativação de quem tem reserva (nova `OperacaoNaoPermitidaException`) ou cancelar as reservas na desativação. A primeira muda o comportamento de `desativarUsuario` além do que o contrato descreve, e os testes de correção podem esperar a desativação nesse caso. A segunda faz `DadosdoUsuario` mexer em reservas, que pertencem a `EmprestimosDeJogos`, e exigiria que um conhecesse o outro.

**Consequência:** O exemplar preso volta a circular se a reserva for cancelada por `cancelarReserva` ou se o usuário for reativado. Uma correção futura deveria ficar em `EmprestimosDeJogos`, que conhece as reservas.