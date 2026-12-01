# Decisões de projeto:

Cada decisão segue o formato: contexto, decisão, alternativa rejeitada e consequência.

### Fila de reservas: composição em vez de herança

Contexto: A reserva precisa respeitar a ordem de chegada.

Decisão: FilaDeReservas tem uma List<Reserva> privada e expõe só entrar, remover, primeiraSemExemplar, buscar, temReservaDe, posicaoDe, estaVazia e emOrdem (cópia imutável).

Alternativa rejeitada: FilaDeReservas extends ArrayList<Reserva>: exporia add(int, ...), set e clear, e qualquer classe poderia furar a fila.

Consequência: A ordem só muda por métodos da própria fila. Cada Jogo tem a sua fila, o que torna a fila por item automática.

### GRASP Criador: o Jogo cria os próprios exemplares

Contexto: AcervoDeJogos.adicionarExemplar e restaurarExemplar faziam jogo.getExemplares().add(...), alterando de fora a lista interna do Jogo.

Decisão: Novo método Jogo.adicionarExemplar(tombo), visível só no pacote. O Jogo contém os Exemplar, então é o criador natural.

Alternativa rejeitada: Manter a criação no AcervoDeJogos, o que obrigava a expor a lista do jogo.

Consequência: A criação fica junto de quem guarda os dados. A regra de tombo repetido continua no AcervoDeJogos, porque um Jogo isolado não enxerga os tombos dos outros; como o método é de pacote, código de fora não a contorna.

### Listas internas expostas só como visão somente leitura

Contexto: Jogo.getExemplares() e AcervoDeJogos.itens() devolviam a lista interna.

Decisão: Os dois passam a devolver Collections.unmodifiableList.

Alternativa rejeitada: Cópia defensiva: protege igualmente, mas aloca a cada chamada e entrega um retrato que pode ficar desatualizado.

Consequência: Nenhum comportamento observável mudou. Os dois testes de EncapsulamentoTest falharam antes da mudança e passam depois (commit 1 com os testes, commit 2 com a refatoração).

### GRASP Especialista: a regra fica em quem tem os dados

Contexto: O risco do serviço que faz tudo (domínio anêmico) é EmprestimosDeJogos virar o dono de todas as regras.

Decisão: Cada pergunta é respondida pelo objeto que tem a informação:

Emprestimo.estaAtrasadoEm(data): tem as datas;
Jogo.temExemplarDisponivel(): tem os exemplares;
Exemplar.podeSerEmprestadoPara(usuario): tem o status e a reserva dona;
Jogo.admiteIdade(idade): tem a classificação indicativa.

Alternativa rejeitada: Deixar essas comparações no serviço, lendo getters das entidades.

Consequência: EmprestimosDeJogos orquestra (valida, cria, atualiza estado) e as regras são testáveis sem passar por ele.

### Usuario conta os próprios empréstimos ativos

Contexto: UsuarioView precisa de emprestimosAtivos, e emprestar e desativarUsuario dependem dele.

Decisão: Usuario guarda um contador (registrarEmprestimo e registrarDevolucao, de pacote). Na carga do arquivo, restaurarEmprestimo reconstrói o contador a partir dos empréstimos ativos.

Alternativa rejeitada: O serviço de empréstimos contar os ativos do usuário a cada consulta: menos acoplamento entre Usuario e Emprestimo, mas a conta ficaria fora de quem a usa.

Consequência: Consultar é barato e simples. O custo é que o contador precisa ser mantido em sincronia: só emprestar, devolver e a restauração o alteram, e os métodos são de pacote para impedir que de fora ele seja mexido.

### Reserva separa um exemplar, e o exemplar conhece a reserva dona

Contexto: Na devolução, o exemplar fica guardado para a reserva mais antiga sem exemplar; só o usuário dela pode levá-lo.

Decisão: Reserva.separar(exemplar) guarda o exemplar e chama Exemplar.guardarPara(reserva), que muda o status para RESERVADO e registra a reservaDona. liberarExemplar desfaz as duas pontas e não decide o novo status: quem chama escolhe entre outra reserva, DISPONIVEL ou INDISPONIVEL (destinarExemplarLiberado, baixarExemplar).

Alternativa rejeitada: Só a reserva conhecer o exemplar: podeSerEmprestadoPara teria de procurar a reserva em toda a fila.

Consequência: A associação é bidirecional e pode ficar inconsistente. Por isso as duas pontas só mudam por separar e liberarExemplar, e a carga do arquivo confere RESERVADO sem reserva e EMPRESTADO sem empréstimo ativo.

### Facade: Locadora como porta única

Contexto: O contrato define Biblioteca como ponto de acesso aos quatro serviços e a salvar/carregar.

Decisão: Locadora implementa Biblioteca e delega. Não faz E/S: a conversão é do RepositorioEmArquivos e a leitura e gravação do ArquivoDeTabela. Quem está fora só recebe visões, nunca entidades.

Alternativa rejeitada: Os serviços lerem e gravarem os próprios arquivos, o que misturaria regra de negócio com formato de arquivo.

Consequência: Trocar o formato de persistência não toca nas regras.

### Persistência: gravar com segurança e carregar ao lado

Contexto: Um arquivo corrompido não pode deixar a biblioteca pela metade, e um salvamento que falha no meio não pode apagar o arquivo bom.

Decisão:

salvar: grava cada arquivo em temporário; se algum falhar, descarta todos; só então publica os cinco.

carregar: monta AcervoDeJogos, DadosdoUsuario e EmprestimosDeJogos novos e só os adota no fim; se qualquer linha for inválida, o estado em memória continua o de antes.

Ordem de carga: jogos, exemplares, usuários, empréstimos e reservas, porque cada arquivo referencia o anterior.

DiretorioDeDados.atual() é chamado dentro de salvar e carregar, não no construtor, porque os testes definem biblioteca.dados depois de criar a biblioteca.

Alternativa rejeitada. Carregar direto nos objetos atuais: uma linha ruim deixaria o sistema com metade dos dados novos.

Consequência: Pasta ou arquivos ausentes resultam em estado vazio, e erro de formato vira PersistenciaException com o número da linha.

### Extensão autoral por fora do contrato: classificação indicativa

Contexto: A regra própria é que o usuário só empresta um jogo se a idade dele for maior ou igual à classificação indicativa.

Decisão: EmprestimoComClassificacao confere a idade e delega a EmprestimosDeJogos.emprestar, que mantém todas as regras e a ordem de exceções do contrato. A Locadora expõe emprestarComVerificacaoDeIdade, criando o serviço a cada chamada para sempre usar o estado atual, inclusive depois de carregar(). IdadeInsuficienteException estende OperacaoNaoPermitidaException.

Alternativa rejeitada: Colocar a regra dentro de EmprestimosDeJogos.emprestar. Usuários sem idade informada (idade 0) seriam recusados em jogos classificados, o que mudaria o comportamento do contrato e quebraria os testes de correção.

Consequência: A regra só vale por emprestarComVerificacaoDeIdade. Quem chama biblioteca.emprestimos().emprestar(...) pelo contrato não a encontra. Ordem das verificações: parâmetros inválidos, tombo ou matrícula inexistente, idade insuficiente e, só então, usuário inativo, exemplar indisponível e limite.

### Ainda a registrar

Entrega 3: Streams ou laço em cada um dos quatro relatórios.