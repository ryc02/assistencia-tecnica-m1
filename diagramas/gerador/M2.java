import com.change_vision.jude.api.inf.model.IModel;
import com.change_vision.jude.api.inf.model.IPackage;
import com.change_vision.jude.api.inf.presentation.ILinkPresentation;

/** Diagramas da M2, conforme o codigo atual (Calistenia, Decorator, REST e testes). */
final class M2 extends GeradorAstah {

    private static IPackage dominio, valor, arquitetura, decorator, api, seguranca, casosDeUso, implantacao, sequencias;

    static void gerar(final IModel raiz) {
        etapa("Pacotes", () -> {
            dominio = pacote(raiz, "model");
            valor = pacote(raiz, "model.valor");
            arquitetura = pacote(raiz, "arquitetura");
            decorator = pacote(raiz, "decorator");
            api = pacote(raiz, "api");
            seguranca = pacote(raiz, "seguranca");
            casosDeUso = pacote(raiz, "casos de uso");
            implantacao = pacote(raiz, "implantacao");
            sequencias = pacote(raiz, "sequencias");
        });
        etapa("Tipos do modelo", M2::tipos);
        etapa("4.1 Classes de dominio", M2::classesDeDominio);
        etapa("4.1b Composicao: Cliente e Usuario", M2::composicaoPessoas);
        etapa("4.1c Composicao: Equipamento e Orcamento", M2::composicaoEquipamentoOrcamento);
        etapa("4.1d Composicao: Ordem de Servico e Ficha", M2::composicaoOrdemFicha);
        etapa("4.2a Arquitetura", M2::arquitetura);
        etapa("4.2b Decorator", M2::decorator);
        etapa("4.2c API REST", M2::apiRest);
        etapa("4.3 Casos de uso", M2::casosDeUso);
        etapa("4.4 Implantacao", () -> desenharImplantacao(implantacao, "4.4 Implantacao", "4.4-implantacao", false));
        etapa("4.5 SD Abertura de OS", M2::sdAberturaDeOs);
        etapa("4.6 SD Elaboracao de orcamento", M2::sdElaboracaoDeOrcamento);
        etapa("4.7 SD Aprovacao e conclusao", M2::sdAprovacaoEConclusao);
        etapa("4.8 SD Exclusao de OS", M2::sdExclusaoDeOs);
    }

    // ------------------------------------------------------------------ todos os tipos primeiro

    private static void tipos() throws Exception {
        classes(valor, "Campos", "Identificador", "Texto", "Cpf", "Email", "DataHora", "Dinheiro", "Percentual",
                "Voltagem", "Verificacao", "Anotacao", "PrazoGarantia", "Vinculo");
        interfaceUml(dominio, "Entidade");
        abstrata(dominio, "EntidadeComId");
        abstrata(dominio, "Pessoa");
        classes(dominio, "Cliente", "Usuario", "Equipamento", "Orcamento", "OrdemServico", "FichaTecnica",
                "CadastroCliente", "DadosPessoais", "Identidade", "Contato", "Residencia", "Endereco", "LinhaEndereco",
                "Localidade", "Conta", "PerfilUsuario", "Credenciais", "Cargo", "SenhaHash",
                "Aparelho", "Especificacao", "Fabricacao", "Categoria", "Fabricante", "Detalhes", "Aparencia",
                "ConteudoOrcamento", "Solicitacao", "Avaliacao", "Relato", "Situacao", "Proposta", "Custos",
                "Condicoes", "Adicionais",
                "Atendimento", "Execucao", "Andamento", "EtapaAtual", "Planejamento", "Responsabilidade",
                "Compromisso", "Termos",
                "Inspecao", "Laudo", "Condicao", "Avarias", "Recebimento", "Testes", "Entrega");
        enumeracao(dominio, "StatusOrcamento", "PENDENTE", "APROVADO", "RECUSADO");
        enumeracao(dominio, "StatusOrdem", "ABERTA", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA");
        enumeracao(dominio, "Prioridade", "BAIXA", "NORMAL", "ALTA");
        enumeracao(dominio, "EstadoConservacao", "NAO_AVALIADO", "BOM", "REGULAR", "RUIM");
        enumeracao(dominio, "MudancaDeOrcamento", "APROVAR", "RECUSAR", "VOLTAR_PARA_PENDENTE");
        enumeracao(dominio, "ExigenciaDoOrcamento", "PENDENTE_PARA_ALTERAR", "EXCLUIVEL");
        enumeracao(dominio, "MudancaDeOrdem", "INICIAR", "CONCLUIR", "CANCELAR");
        enumeracao(dominio, "ExigenciaDaOrdem", "EDITAVEL", "ABERTA_PARA_EXCLUIR");
        enumeracao(decorator, "TipoAdicional", "BACKUP_DADOS", "LIMPEZA_INTERNA", "PELICULA_PROTECAO",
                "GARANTIA_ESTENDIDA", "ATENDIMENTO_URGENTE");
        interfaceUml(decorator, "ServicoOrcamento");
        classes(seguranca, "CriptografiaSenha", "Pbkdf2");
    }

    // ------------------------------------------------------------------ 4.1

    private static void classesDeDominio() throws Exception {
        operacoes("Entidade", "+possuiId(id:Long):boolean", "+exportar():Campos");
        atributos("EntidadeComId", "-identificador:Identificador");
        operacoes("EntidadeComId", "+possuiId(id:Long):boolean", "+exportar():Campos",
                "#*exportarDados(destino:Campos)");
        atributos("Cliente", "-cadastro:CadastroCliente");
        operacoes("Cliente", "+$de(dados:Campos):Cliente", "#exportarDados(destino:Campos)");
        atributos("Usuario", "-conta:Conta");
        operacoes("Usuario", "+$de(dados:Campos):Usuario", "+$novo(dados:Campos):Usuario",
                "+autenticar(senhaDigitada:String):Usuario", "+ehAdministrador():boolean",
                "+exportarComSenha():Campos");
        atributos("Equipamento", "-identificador:Identificador", "-aparelho:Aparelho");
        operacoes("Equipamento", "+$de(dados:Campos):Equipamento", "+pertenceAoCliente(clienteId:Long):boolean");
        atributos("Orcamento", "-conteudo:ConteudoOrcamento");
        operacoes("Orcamento", "+$de(dados:Campos):Orcamento", "+mudar(mudanca:MudancaDeOrcamento)",
                "+exigir(exigencia:ExigenciaDoOrcamento)", "+aprovado():boolean");
        atributos("OrdemServico", "-atendimento:Atendimento");
        operacoes("OrdemServico", "+$de(dados:Campos):OrdemServico", "+reprogramar(dados:Campos)",
                "+mudar(mudanca:MudancaDeOrdem)", "+exigir(exigencia:ExigenciaDaOrdem)");
        atributos("FichaTecnica", "-identificador:Identificador", "-inspecao:Inspecao");
        operacoes("FichaTecnica", "+$de(dados:Campos):FichaTecnica", "+atualizar(dados:Campos)");

        diagramaDeClasses(dominio, "4.1 Classes de Dominio", "4.1-classes-dominio");
        no("Entidade", 820, 20);
        no("EntidadeComId", 330, base("Entidade") + 60);
        no("Pessoa", 200, base("EntidadeComId") + 60);
        double yLinha = base("Pessoa") + 80;
        no("Usuario", 20, yLinha);
        no("Cliente", direita("Usuario") + 50, yLinha);
        no("Equipamento", direita("Cliente") + 120, yLinha);
        no("Orcamento", direita("Equipamento") + 150, yLinha);
        no("OrdemServico", direita("Orcamento") + 150, yLinha);
        no("FichaTecnica", esquerda("OrdemServico"), base("OrdemServico") + 130);
        no("MudancaDeOrcamento", esquerda("Orcamento"), base("Orcamento") + 90);
        no("ExigenciaDoOrcamento", direita("MudancaDeOrcamento") + 30, topo("MudancaDeOrcamento"));
        no("MudancaDeOrdem", direita("OrdemServico") + 90, yLinha);
        no("ExigenciaDaOrdem", direita("OrdemServico") + 90, base("MudancaDeOrdem") + 40);

        realiza("EntidadeComId", "Entidade");
        realiza("Equipamento", "Entidade");
        realiza("FichaTecnica", "Entidade");
        heranca("Pessoa", "EntidadeComId");
        heranca("Orcamento", "EntidadeComId");
        heranca("OrdemServico", "EntidadeComId");
        heranca("Cliente", "Pessoa");
        heranca("Usuario", "Pessoa");
        associacao("Equipamento", "Cliente", "dono", "0..*", "1", "navegavel");
        associacao("Orcamento", "Equipamento", "equipamento", "0..*", "1", "navegavel");
        associacao("OrdemServico", "Orcamento", "orcamento", "0..1", "1", "navegavel");
        associacao("FichaTecnica", "OrdemServico", "ordemServico", "1", "1", "navegavel");
        usa("Orcamento", "MudancaDeOrcamento", "");
        usa("Orcamento", "ExigenciaDoOrcamento", "");
        usa("OrdemServico", "MudancaDeOrdem", "");
        usa("OrdemServico", "ExigenciaDaOrdem", "");
        nota("Atributos reais das entidades (Calistenia: no maximo 2 variaveis de instancia, sem getters/setters).\n"
                + "Os dados ficam em objetos de valor compostos: ver 4.1b, 4.1c e 4.1d.\n"
                + "As associacoes entre entidades sao feitas por Vinculo<T> dentro desses objetos\n"
                + "(Aparelho.dono, Solicitacao.equipamento, Execucao.orcamento, Inspecao.ordemServico).\n"
                + "A ficha e criada e excluida junto com a ordem, na mesma transacao (AprovacaoService).",
                20, maisEmbaixo("Usuario", "Cliente", "Equipamento") + 60);
    }

    // ------------------------------------------------------------------ 4.1b

    private static void composicaoPessoas() throws Exception {
        atributos("CadastroCliente", "-pessoais:DadosPessoais", "-residencia:Residencia");
        atributos("DadosPessoais", "-identidade:Identidade", "-contato:Contato");
        atributos("Identidade", "-nome:Texto", "-cpf:Cpf");
        atributos("Contato", "-email:Email", "-telefone:Texto");
        atributos("Residencia", "-endereco:Endereco", "-dataCadastro:DataHora");
        atributos("Endereco", "-linha:LinhaEndereco", "-localidade:Localidade");
        atributos("LinhaEndereco", "-logradouro:Texto", "-numero:Texto");
        atributos("Localidade", "-bairro:Texto", "-cidade:Texto");
        atributos("Conta", "-perfil:PerfilUsuario", "-credenciais:Credenciais");
        atributos("PerfilUsuario", "-nome:Texto", "-cargo:Cargo");
        atributos("Credenciais", "-email:Email", "-senha:SenhaHash");
        atributos("Cargo", "-nome:String");
        operacoes("Cargo", "+$de(dados:Campos):Cargo", "~ehAdministrador():boolean");
        atributos("SenhaHash", "-hash:String");
        operacoes("SenhaHash", "+$armazenada(dados:Campos):SenhaHash", "+$nova(dados:Campos):SenhaHash",
                "~confere(senhaDigitada:String):boolean");
        operacoes("CriptografiaSenha", "+$gerarHash(senha:String):String",
                "+$confere(senhaDigitada:String, armazenada:String):boolean");

        diagramaDeClasses(dominio, "4.1b Composicao - Cliente e Usuario", "4.1b-composicao-cliente-usuario");
        no("Cliente", 20, 160);
        no("CadastroCliente", direita("Cliente") + 90, 160);
        double x3 = direita("CadastroCliente") + 110;
        no("DadosPessoais", x3, 60);
        no("Residencia", x3, 280);
        double x4 = maisADireita("DadosPessoais", "Residencia") + 110;
        no("Identidade", x4, 20);
        no("Contato", x4, base("Identidade") + 40);
        no("Endereco", x4, 280);
        double x5 = direita("Endereco") + 110;
        no("LinhaEndereco", x5, 220);
        no("Localidade", x5, base("LinhaEndereco") + 40);
        double yU = maisEmbaixo("Localidade", "Endereco", "Residencia", "Cliente") + 130;
        no("Usuario", 20, yU + 60);
        no("Conta", direita("Usuario") + 90, yU + 60);
        x3 = direita("Conta") + 110;
        no("PerfilUsuario", x3, yU);
        no("Credenciais", x3, base("PerfilUsuario") + 70);
        x4 = maisADireita("PerfilUsuario", "Credenciais") + 110;
        no("Cargo", x4, yU);
        no("SenhaHash", x4, topo("Credenciais"));
        no("CriptografiaSenha", direita("SenhaHash") + 90, topo("Credenciais"));
        no("Pbkdf2", direita("CriptografiaSenha") + 70, topo("Credenciais"));

        composicao("Cliente", "CadastroCliente", "cadastro");
        composicao("CadastroCliente", "DadosPessoais", "pessoais");
        composicao("CadastroCliente", "Residencia", "residencia");
        composicao("DadosPessoais", "Identidade", "identidade");
        composicao("DadosPessoais", "Contato", "contato");
        composicao("Residencia", "Endereco", "endereco");
        composicao("Endereco", "LinhaEndereco", "linha");
        composicao("Endereco", "Localidade", "localidade");
        composicao("Usuario", "Conta", "conta");
        composicao("Conta", "PerfilUsuario", "perfil");
        composicao("Conta", "Credenciais", "credenciais");
        composicao("PerfilUsuario", "Cargo", "cargo");
        composicao("Credenciais", "SenhaHash", "senha");
        usa("SenhaHash", "CriptografiaSenha", "");
        usa("CriptografiaSenha", "Pbkdf2", "");
        nota("Calistenia: cada classe tem no maximo 2 variaveis de instancia e os primitivos ficam\n"
                + "embrulhados em objetos de valor (Texto, Cpf, Email, DataHora).\n"
                + "A senha so e guardada como hash PBKDF2 ($pbkdf2$10000$salt$hash).", 20, 20);
    }

    // ------------------------------------------------------------------ 4.1c

    private static void composicaoEquipamentoOrcamento() throws Exception {
        atributos("Aparelho", "-dono:Vinculo<Cliente>", "-especificacao:Especificacao");
        atributos("Especificacao", "-fabricacao:Fabricacao", "-detalhes:Detalhes");
        atributos("Fabricacao", "-categoria:Categoria", "-fabricante:Fabricante");
        atributos("Categoria", "-tipo:Texto", "-voltagem:Voltagem");
        atributos("Fabricante", "-marca:Texto", "-modelo:Texto");
        atributos("Detalhes", "-aparencia:Aparencia", "-anotacao:Anotacao");
        atributos("Aparencia", "-numeroSerie:Texto", "-cor:Texto");
        atributos("ConteudoOrcamento", "-solicitacao:Solicitacao", "-proposta:Proposta");
        atributos("Solicitacao", "-equipamento:Vinculo<Equipamento>", "-avaliacao:Avaliacao");
        atributos("Avaliacao", "-relato:Relato", "-situacao:Situacao");
        atributos("Relato", "-descricaoProblema:Texto", "-diagnostico:Texto");
        atributos("Situacao", "-status:StatusOrcamento", "-dataCriacao:DataHora");
        atributos("Proposta", "-custos:Custos", "-condicoes:Condicoes");
        operacoes("Proposta", "~montarServico():ServicoOrcamento", "~calcularTotal():Dinheiro");
        atributos("Custos", "-pecas:Dinheiro", "-maoDeObra:Dinheiro");
        operacoes("Custos", "~comoServico():ServicoOrcamento");
        atributos("Condicoes", "-desconto:Percentual", "-adicionais:Adicionais");
        operacoes("Condicoes", "~decorar(servico:ServicoOrcamento):ServicoOrcamento",
                "~aplicarDesconto(custo:Dinheiro):Dinheiro");
        atributos("Adicionais", "-tipos:List<TipoAdicional>");
        operacoes("Adicionais", "~decorar(servico:ServicoOrcamento):ServicoOrcamento");

        diagramaDeClasses(dominio, "4.1c Composicao - Equipamento e Orcamento", "4.1c-composicao-equipamento-orcamento");
        no("Cliente", 20, 20);
        double yE = base("Cliente") + 110;
        no("Equipamento", 20, yE);
        no("Aparelho", direita("Equipamento") + 90, yE);
        no("Especificacao", direita("Aparelho") + 110, yE);
        double x4 = direita("Especificacao") + 110;
        no("Fabricacao", x4, yE - 90);
        no("Detalhes", x4, yE + 110);
        double x5 = maisADireita("Fabricacao", "Detalhes") + 110;
        no("Categoria", x5, yE - 150);
        no("Fabricante", x5, base("Categoria") + 30);
        no("Aparencia", x5, topo("Detalhes"));
        double yO = maisEmbaixo("Equipamento", "Aparelho", "Detalhes", "Aparencia") + 160;
        no("Orcamento", 20, yO + 150);
        no("ConteudoOrcamento", direita("Orcamento") + 90, yO + 150);
        double x3 = direita("ConteudoOrcamento") + 110;
        no("Solicitacao", x3, yO);
        no("Proposta", x3, yO + 300);
        x4 = maisADireita("Solicitacao", "Proposta") + 110;
        no("Avaliacao", x4, yO);
        no("Custos", x4, topo("Proposta") - 40);
        no("Condicoes", x4, base("Custos") + 50);
        x5 = direita("Avaliacao") + 110;
        no("Relato", x5, yO - 60);
        no("Situacao", x5, base("Relato") + 40);
        no("StatusOrcamento", direita("Situacao") + 100, topo("Situacao"));
        no("Adicionais", direita("Condicoes") + 100, topo("Condicoes"));
        no("TipoAdicional", direita("Adicionais") + 100, topo("Condicoes"));

        composicao("Equipamento", "Aparelho", "aparelho");
        composicao("Aparelho", "Especificacao", "especificacao");
        composicao("Especificacao", "Fabricacao", "fabricacao");
        composicao("Especificacao", "Detalhes", "detalhes");
        composicao("Fabricacao", "Categoria", "categoria");
        composicao("Fabricacao", "Fabricante", "fabricante");
        composicao("Detalhes", "Aparencia", "aparencia");
        associacao("Aparelho", "Cliente", "dono (Vinculo)", "0..*", "1", "navegavel");
        composicao("Orcamento", "ConteudoOrcamento", "conteudo");
        composicao("ConteudoOrcamento", "Solicitacao", "solicitacao");
        composicao("ConteudoOrcamento", "Proposta", "proposta");
        composicao("Solicitacao", "Avaliacao", "avaliacao");
        composicao("Avaliacao", "Relato", "relato");
        composicao("Avaliacao", "Situacao", "situacao");
        navega("Situacao", "StatusOrcamento", "status");
        composicao("Proposta", "Custos", "custos");
        composicao("Proposta", "Condicoes", "condicoes");
        composicao("Condicoes", "Adicionais", "adicionais");
        associacao("Adicionais", "TipoAdicional", "tipos", "", "0..*", "navegavel");
    }

    // ------------------------------------------------------------------ 4.1d

    private static void composicaoOrdemFicha() throws Exception {
        atributos("Atendimento", "-execucao:Execucao", "-planejamento:Planejamento");
        atributos("Execucao", "-orcamento:Vinculo<Orcamento>", "-andamento:Andamento");
        atributos("Andamento", "-etapa:EtapaAtual", "-dataAbertura:DataHora");
        atributos("EtapaAtual", "-status:StatusOrdem", "-dataConclusao:DataHora");
        atributos("Planejamento", "-responsabilidade:Responsabilidade", "-compromisso:Compromisso");
        atributos("Responsabilidade", "-responsavel:Texto", "-prioridade:Prioridade");
        atributos("Compromisso", "-previsaoConclusao:DataHora", "-termos:Termos");
        atributos("Termos", "-observacoes:Texto", "-prazo:PrazoGarantia");
        atributos("Inspecao", "-ordemServico:Vinculo<OrdemServico>", "-laudo:Laudo");
        atributos("Laudo", "-condicao:Condicao", "-recebimento:Recebimento");
        atributos("Condicao", "-estado:EstadoConservacao", "-avarias:Avarias");
        atributos("Avarias", "-possuiAvarias:Verificacao", "-descricao:Texto");
        atributos("Recebimento", "-testes:Testes", "-entrega:Entrega");
        atributos("Testes", "-ligaNormalmente:Verificacao", "-testeInicial:Texto");
        atributos("Entrega", "-acessoriosEntregues:Texto", "-registro:Anotacao");

        diagramaDeClasses(dominio, "4.1d Composicao - Ordem de Servico e Ficha Tecnica", "4.1d-composicao-ordem-ficha");
        no("Orcamento", 20, 20);
        double yOS = base("Orcamento") + 170;
        no("OrdemServico", 20, yOS);
        no("Atendimento", direita("OrdemServico") + 90, yOS);
        double x3 = direita("Atendimento") + 110;
        no("Execucao", x3, yOS - 120);
        no("Planejamento", x3, yOS + 140);
        double x4 = maisADireita("Execucao", "Planejamento") + 110;
        no("Andamento", x4, topo("Execucao") - 30);
        no("Responsabilidade", x4, topo("Planejamento") - 40);
        no("Compromisso", x4, base("Responsabilidade") + 50);
        double x5 = maisADireita("Andamento", "Responsabilidade", "Compromisso") + 110;
        no("EtapaAtual", x5, topo("Andamento"));
        no("Prioridade", x5, topo("Responsabilidade") - 20);
        no("Termos", x5, topo("Compromisso"));
        no("StatusOrdem", direita("EtapaAtual") + 100, topo("EtapaAtual"));
        double yF = maisEmbaixo("Planejamento", "Compromisso", "Termos", "OrdemServico") + 200;
        no("FichaTecnica", 20, yF + 110);
        no("Inspecao", direita("FichaTecnica") + 90, yF + 110);
        no("Laudo", direita("Inspecao") + 110, yF + 110);
        x4 = direita("Laudo") + 110;
        no("Condicao", x4, yF);
        no("Recebimento", x4, yF + 230);
        x5 = maisADireita("Condicao", "Recebimento") + 110;
        no("EstadoConservacao", x5, yF - 120);
        no("Avarias", x5, base("EstadoConservacao") + 30);
        no("Testes", x5, yF + 200);
        no("Entrega", x5, base("Testes") + 30);

        composicao("OrdemServico", "Atendimento", "atendimento");
        composicao("Atendimento", "Execucao", "execucao");
        composicao("Atendimento", "Planejamento", "planejamento");
        composicao("Execucao", "Andamento", "andamento");
        composicao("Andamento", "EtapaAtual", "etapa");
        navega("EtapaAtual", "StatusOrdem", "status");
        composicao("Planejamento", "Responsabilidade", "responsabilidade");
        composicao("Planejamento", "Compromisso", "compromisso");
        navega("Responsabilidade", "Prioridade", "prioridade");
        composicao("Compromisso", "Termos", "termos");
        associacao("Execucao", "Orcamento", "orcamento (Vinculo)", "0..1", "1", "navegavel");
        composicao("FichaTecnica", "Inspecao", "inspecao");
        composicao("Inspecao", "Laudo", "laudo");
        composicao("Laudo", "Condicao", "condicao");
        composicao("Laudo", "Recebimento", "recebimento");
        navega("Condicao", "EstadoConservacao", "estado");
        composicao("Condicao", "Avarias", "avarias");
        composicao("Recebimento", "Testes", "testes");
        composicao("Recebimento", "Entrega", "entrega");
        associacao("Inspecao", "OrdemServico", "ordemServico (Vinculo)", "1", "1", "navegavel");
    }

    // ------------------------------------------------------------------ 4.2a

    private static final String[] COMANDOS = {"ClienteInserirCommand", "EfetuarLoginCommand",
        "OrcamentoInserirCommand", "OrcamentoAprovarCommand", "OrdemServicoInserirCommand",
        "OrdemServicoIniciarCommand", "OrdemServicoConcluirCommand", "OrdemServicoExcluirCommand"};
    private static final String[] SERVICOS = {"ClienteService", "AutenticacaoService", "OrcamentoService",
        "AprovacaoService", "OrdemServicoService"};
    private static final String[] DAOS = {"ClienteDAO", "UsuarioDAO", "OrcamentoDAO", "OrdemServicoDAO",
        "FichaTecnicaDAO"};

    private static void arquitetura() throws Exception {
        IPackage p = arquitetura;
        interfaces(p, "ICommand", "GerenciadorTransacao");
        interfaces(p, DAOS);
        for (String d : DAOS) {
            classe(p, d + "JDBC");
        }
        classe(p, "IniciadorAplicacao", "Tomcat embarcado");
        classe(p, "AuthFilter", "filter");
        classes(p, "FiltroDeTelas", "FiltroDeApi", "TokenCsrf", "RegistroDeComandos", "Navegacao",
                "RepositorioOrcamento", "RepositorioAprovacao", "RegistroDeAtendimento", "OrcamentoMontado",
                "TransactionManager", "ConnectionFactory", "OrcamentoBuilder", "OrdemServicoBuilder", "ClienteBuilder");
        classe(p, "FrontControllerServlet", "front controller");
        classe(p, "ApiServlet", "front controller");
        classe(p, "CommandFactory", "factory");
        classe(p, "FabricaDeAtendimentos", "factory");
        classes(p, COMANDOS);
        for (String s : SERVICOS) {
            classe(p, s, "service");
        }
        abstrata(p, "BuilderDeEntidade");
        classe(p, "JSP", "view");
        classe(p, "Banco H2", "database");

        operacoes("FrontControllerServlet", "#doGet(requisicao:HttpServletRequest, resposta:HttpServletResponse)",
                "#doPost(requisicao:HttpServletRequest, resposta:HttpServletResponse)");
        operacoes("CommandFactory", "+$criar(acao:String):ICommand");
        operacoes("ICommand", "+execute(requisicao:HttpServletRequest, resposta:HttpServletResponse):String");
        operacoes("GerenciadorTransacao", "+executar(acao:Acao<T>):T");
        operacoes("AprovacaoService", "+aprovarOrcamento(id:Long, dadosOrdem:Campos, dadosFicha:Campos):OrdemServico",
                "+excluirOrdemAberta(ordemId:Long)");
        operacoes("OrdemServicoService", "+iniciar(id:Long):OrdemServico", "+concluir(id:Long):OrdemServico",
                "+cancelar(id:Long):OrdemServico", "+reprogramar(id:Long, dados:Campos):OrdemServico");
        operacoes("OrcamentoService", "+cadastrar(dados:Campos):Orcamento", "+atualizar(id:Long, dados:Campos)");
        operacoes("AutenticacaoService", "+efetuarLogin(email:String, senha:String):Usuario");
        operacoes("ClienteService", "+cadastrar(dados:Campos):Cliente", "+atualizar(id:Long, dados:Campos)",
                "+excluir(id:Long)");
        operacoes("BuilderDeEntidade", "+build():T");

        diagramaDeClasses(arquitetura, "4.2a Arquitetura e Padroes", "4.2a-arquitetura");
        coluna(20, 20, 45, "IniciadorAplicacao", "AuthFilter", "FiltroDeTelas", "FiltroDeApi", "FrontControllerServlet",
                "TokenCsrf", "Navegacao", "JSP");
        double x2 = maisADireita("IniciadorAplicacao", "AuthFilter", "FrontControllerServlet", "TokenCsrf") + 110;
        coluna(x2, 20, 80, "CommandFactory", "RegistroDeComandos", "ICommand", "FabricaDeAtendimentos");
        double x3 = maisADireita("CommandFactory", "RegistroDeComandos", "ICommand", "FabricaDeAtendimentos") + 130;
        coluna(x3, 20, 22, COMANDOS);
        double x4 = maisADireita(COMANDOS) + 160;
        coluna(x4, 20, 50, SERVICOS);
        double x5 = maisADireita(SERVICOS) + 160;
        coluna(x5, 20, 60, "OrcamentoMontado", "RepositorioOrcamento", "RepositorioAprovacao", "RegistroDeAtendimento");
        double x6 = maisADireita("OrcamentoMontado", "RepositorioOrcamento", "RepositorioAprovacao",
                "RegistroDeAtendimento") + 160;
        coluna(x6, 20, 50, DAOS);
        double x7 = maisADireita(DAOS) + 110;
        for (String d : DAOS) {
            no(d + "JDBC", x7, topo(d));
        }
        double yBaixo = Math.max(maisEmbaixo(SERVICOS), maisEmbaixo(DAOS)) + 120;
        no("GerenciadorTransacao", x5, yBaixo);
        no("TransactionManager", x5, base("GerenciadorTransacao") + 70);
        no("ConnectionFactory", x6, topo("TransactionManager"));
        no("Banco H2", x7, topo("TransactionManager"));
        no("BuilderDeEntidade", x4, yBaixo);
        linha(x3, base("BuilderDeEntidade") + 80, 30, "OrcamentoBuilder", "OrdemServicoBuilder", "ClienteBuilder");

        usa("IniciadorAplicacao", "FrontControllerServlet", "registra");
        usa("IniciadorAplicacao", "AuthFilter", "registra");
        usa("AuthFilter", "FiltroDeTelas", "/controle");
        usa("AuthFilter", "FiltroDeApi", "/api/*");
        usa("FrontControllerServlet", "TokenCsrf", "");
        usa("FrontControllerServlet", "CommandFactory", "");
        usa("FrontControllerServlet", "Navegacao", "");
        usa("Navegacao", "JSP", "forward");
        associacao("CommandFactory", "RegistroDeComandos", "", "", "", "agregacao");
        usa("RegistroDeComandos", "ICommand", "guarda");
        usa("FabricaDeAtendimentos", "AprovacaoService", "new + injeta DAOs");
        for (String comando : COMANDOS) {
            realiza(comando, "ICommand");
        }
        navega("OrdemServicoInserirCommand", "OrcamentoAprovarCommand", "aprovar (ICommand)");
        navega("ClienteInserirCommand", "ClienteService", "");
        navega("EfetuarLoginCommand", "AutenticacaoService", "");
        navega("OrcamentoInserirCommand", "OrcamentoService", "");
        navega("OrcamentoAprovarCommand", "AprovacaoService", "");
        navega("OrdemServicoExcluirCommand", "AprovacaoService", "");
        navega("OrdemServicoIniciarCommand", "OrdemServicoService", "");
        navega("OrdemServicoConcluirCommand", "OrdemServicoService", "");
        navega("ClienteService", "ClienteDAO", "");
        navega("AutenticacaoService", "UsuarioDAO", "");
        navega("OrcamentoService", "RepositorioOrcamento", "");
        usa("OrcamentoService", "OrcamentoMontado", "");
        usa("OrcamentoMontado", "OrcamentoBuilder", "");
        navega("RepositorioOrcamento", "OrcamentoDAO", "");
        navega("AprovacaoService", "RepositorioAprovacao", "");
        navega("RepositorioAprovacao", "OrcamentoDAO", "");
        navega("RepositorioAprovacao", "RegistroDeAtendimento", "");
        navega("RegistroDeAtendimento", "OrdemServicoDAO", "");
        navega("RegistroDeAtendimento", "FichaTecnicaDAO", "");
        navega("OrdemServicoService", "OrdemServicoDAO", "");
        for (String s : SERVICOS) {
            navega(s, "GerenciadorTransacao", "");
        }
        for (String d : DAOS) {
            realiza(d + "JDBC", d);
        }
        realiza("TransactionManager", "GerenciadorTransacao");
        usa("TransactionManager", "ConnectionFactory", "");
        navega("ConnectionFactory", "Banco H2", "JDBC");
        heranca("OrcamentoBuilder", "BuilderDeEntidade");
        heranca("OrdemServicoBuilder", "BuilderDeEntidade");
        heranca("ClienteBuilder", "BuilderDeEntidade");
        nota("DIP: os Services recebem DAOs e GerenciadorTransacao pelo construtor; so as fabricas\n"
                + "(FabricaDeClientes, FabricaDeOrcamentos, FabricaDeAtendimentos...) conhecem as classes JDBC.\n"
                + "Aparecem os Commands do fluxo principal: ao todo sao 36, um por acao.\n"
                + "Todo SQL usa PreparedStatement (ComandoSql). A API REST esta no diagrama 4.2c.",
                20, base("JSP") + 60);
    }

    // ------------------------------------------------------------------ 4.2b

    private static void decorator() throws Exception {
        IPackage p = decorator;
        classe(p, "ServicoBase");
        abstrata(p, "AdicionalDecorator", "Decorator");
        classes(p, "BackupDados", "LimpezaInterna", "PeliculaProtecao", "GarantiaEstendida", "AtendimentoUrgente");
        classe(p, "AdicionalFactory", "factory");
        operacoes("ServicoOrcamento", "+descrever():String", "+calcularCusto():Dinheiro");
        atributos("ServicoBase", "-pecas:Dinheiro", "-maoDeObra:Dinheiro");
        operacoes("ServicoBase", "+descrever():String", "+calcularCusto():Dinheiro");
        atributos("AdicionalDecorator", "#servico:ServicoOrcamento");
        operacoes("AdicionalDecorator", "+descrever():String", "+calcularCusto():Dinheiro");
        for (String n : new String[] {"BackupDados", "LimpezaInterna", "PeliculaProtecao", "GarantiaEstendida",
            "AtendimentoUrgente"}) {
            operacoes(n, "+descrever():String", "+calcularCusto():Dinheiro");
        }
        operacoes("AdicionalFactory", "+$decorar(servico:ServicoOrcamento, tipo:TipoAdicional):ServicoOrcamento");
        operacoes("TipoAdicional", "+$deNome(nome:String):TipoAdicional",
                "~anexarDescricao(descricaoAnterior:String):String", "~acrescentarValor(custoAnterior:Dinheiro):Dinheiro");

        diagramaDeClasses(decorator, "4.2b Decorator - Adicionais do Orcamento", "4.2b-decorator");
        no("Proposta", 20, 20);
        no("Custos", 20, base("Proposta") + 60);
        no("Condicoes", 20, base("Custos") + 60);
        no("Adicionais", 20, base("Condicoes") + 60);
        no("ServicoOrcamento", 520, 20);
        no("ServicoBase", 380, base("ServicoOrcamento") + 90);
        no("AdicionalDecorator", 700, base("ServicoOrcamento") + 90);
        linha(380, base("AdicionalDecorator") + 90, 24, "BackupDados", "LimpezaInterna", "PeliculaProtecao",
                "GarantiaEstendida", "AtendimentoUrgente");
        no("AdicionalFactory", 1120, 20);
        no("TipoAdicional", 1180, NOS.get("AdicionalDecorator").getLocation().getY());

        realiza("ServicoBase", "ServicoOrcamento");
        realiza("AdicionalDecorator", "ServicoOrcamento");
        associacao("AdicionalDecorator", "ServicoOrcamento", "servico (envolve)", "", "1", "agregacao");
        for (String n : new String[] {"BackupDados", "LimpezaInterna", "PeliculaProtecao", "GarantiaEstendida",
            "AtendimentoUrgente"}) {
            heranca(n, "AdicionalDecorator");
        }
        usa("AdicionalFactory", "AdicionalDecorator", "cria");
        usa("AdicionalFactory", "TipoAdicional", "");
        usa("Proposta", "ServicoOrcamento", "calcularCusto()");
        usa("Custos", "ServicoBase", "new (comoServico)");
        usa("Adicionais", "AdicionalFactory", "decorar() para cada tipo");
        nota("Component = ServicoOrcamento | ConcreteComponent = ServicoBase (pecas + mao de obra)\n"
                + "Decorator = AdicionalDecorator | ConcreteDecorators = os 5 adicionais\n"
                + "Valores: Backup R$ 50, Limpeza R$ 40, Pelicula R$ 30, Garantia R$ 80, Urgente R$ 60 (TipoAdicional).\n"
                + "Total = custo decorado x (1 - desconto/100), HALF_UP (Proposta.calcularTotal).",
                20, base("Adicionais") + 60);
    }

    // ------------------------------------------------------------------ 4.2c

    private static final String[] RECURSOS = {"ClienteRecurso", "EquipamentoRecurso", "OrcamentoRecurso",
        "AcoesDeOrcamentoRecurso", "OrdemServicoRecurso", "AcoesDeOrdemServicoRecurso", "ExclusaoDeOrdemRecurso",
        "FichaTecnicaRecurso"};
    private static final String[] CONTRATOS = {"RecursoConsultavel", "RecursoCriavel", "RecursoAtualizavel",
        "RecursoExcluivel", "RecursoComAcoes"};

    private static void apiRest() throws Exception {
        IPackage p = api;
        interfaces(p, CONTRATOS);
        classes(p, "ExecucaoApi", "CaminhoApi", "RotaApi", "ProcessadorApi", "LoginApi", "RespostaRest", "LeitorJson",
                "EscritorJson");
        classe(p, "RecursoFactory", "factory");
        classes(p, RECURSOS);
        classes(arquitetura, "EquipamentoService", "GestaoOrcamentoService", "FichaTecnicaService");
        for (String s : new String[] {"EquipamentoService", "GestaoOrcamentoService", "FichaTecnicaService"}) {
            C.get(s).addStereotype("service");
        }
        operacoes("ExecucaoApi", "+$executar(requisicao:HttpServletRequest, resposta:HttpServletResponse)");
        operacoes("RotaApi", "~eh(metodo:String, recurso:String):boolean", "~alteraDados():boolean",
                "~executar(corpo:Campos):RespostaRest");
        operacoes("ProcessadorApi", "~processar():RespostaRest");
        operacoes("LoginApi", "~$entrar(requisicao:HttpServletRequest, corpo:Campos):RespostaRest");
        atributos("RecursoFactory", "+CONSULTAVEIS:Registro<RecursoConsultavel>", "+CRIAVEIS:Registro<RecursoCriavel>",
                "+ATUALIZAVEIS:Registro<RecursoAtualizavel>", "+EXCLUIVEIS:Registro<RecursoExcluivel>",
                "+COM_ACOES:Registro<RecursoComAcoes>");

        diagramaDeClasses(api, "4.2c API REST", "4.2c-api-rest");
        coluna(20, 20, 70, "AuthFilter", "FiltroDeApi", "ApiServlet", "ExecucaoApi");
        double x2 = maisADireita("AuthFilter", "FiltroDeApi", "ApiServlet", "ExecucaoApi") + 130;
        String[] nucleo = {"CaminhoApi", "RotaApi", "ProcessadorApi", "LoginApi", "TokenCsrf", "RespostaRest", "LeitorJson",
            "EscritorJson"};
        coluna(x2, 20, 45, nucleo);
        double x3 = maisADireita(nucleo) + 160;
        no("RecursoFactory", x3, 20);
        linha(x3, base("RecursoFactory") + 90, 30, CONTRATOS);
        linha(x3, maisEmbaixo(CONTRATOS) + 130, 26, "ClienteRecurso", "EquipamentoRecurso", "OrcamentoRecurso",
                "AcoesDeOrcamentoRecurso");
        linha(x3, base("ClienteRecurso") + 50, 26, "OrdemServicoRecurso", "AcoesDeOrdemServicoRecurso",
                "ExclusaoDeOrdemRecurso", "FichaTecnicaRecurso");
        linha(x3 - 120, maisEmbaixo("OrdemServicoRecurso", "AcoesDeOrdemServicoRecurso") + 150, 26, "ClienteService",
                "EquipamentoService", "OrcamentoService", "GestaoOrcamentoService", "AprovacaoService",
                "OrdemServicoService", "FichaTecnicaService");

        usa("AuthFilter", "FiltroDeApi", "/api/*: 401 sem login, 403 se nao for Administrador");
        usa("ApiServlet", "ExecucaoApi", "");
        usa("ExecucaoApi", "CaminhoApi", "");
        usa("ExecucaoApi", "RotaApi", "");
        usa("ExecucaoApi", "ProcessadorApi", "");
        usa("ProcessadorApi", "LoginApi", "POST login");
        usa("ProcessadorApi", "TokenCsrf", "X-CSRF-Token");
        usa("ProcessadorApi", "RotaApi", "executar");
        usa("ProcessadorApi", "LeitorJson", "corpo");
        usa("RespostaRest", "EscritorJson", "");
        usa("CaminhoApi", "RecursoFactory", "busca o recurso");
        usa("ExecucaoApi", "RespostaRest", "envia");
        realiza("ClienteRecurso", "RecursoConsultavel");
        realiza("ClienteRecurso", "RecursoCriavel");
        realiza("ClienteRecurso", "RecursoAtualizavel");
        realiza("ClienteRecurso", "RecursoExcluivel");
        realiza("EquipamentoRecurso", "RecursoConsultavel");
        realiza("EquipamentoRecurso", "RecursoCriavel");
        realiza("EquipamentoRecurso", "RecursoAtualizavel");
        realiza("EquipamentoRecurso", "RecursoExcluivel");
        realiza("OrcamentoRecurso", "RecursoConsultavel");
        realiza("OrcamentoRecurso", "RecursoCriavel");
        realiza("OrcamentoRecurso", "RecursoAtualizavel");
        realiza("AcoesDeOrcamentoRecurso", "RecursoExcluivel");
        realiza("AcoesDeOrcamentoRecurso", "RecursoComAcoes");
        realiza("OrdemServicoRecurso", "RecursoConsultavel");
        realiza("OrdemServicoRecurso", "RecursoAtualizavel");
        realiza("AcoesDeOrdemServicoRecurso", "RecursoComAcoes");
        realiza("ExclusaoDeOrdemRecurso", "RecursoExcluivel");
        realiza("FichaTecnicaRecurso", "RecursoConsultavel");
        realiza("FichaTecnicaRecurso", "RecursoAtualizavel");
        navega("ClienteRecurso", "ClienteService", "");
        navega("EquipamentoRecurso", "EquipamentoService", "");
        navega("OrcamentoRecurso", "OrcamentoService", "");
        navega("AcoesDeOrcamentoRecurso", "GestaoOrcamentoService", "recusar, excluir");
        navega("AcoesDeOrcamentoRecurso", "AprovacaoService", "aprovar");
        navega("OrdemServicoRecurso", "OrdemServicoService", "");
        navega("AcoesDeOrdemServicoRecurso", "OrdemServicoService", "iniciar, concluir, cancelar");
        navega("ExclusaoDeOrdemRecurso", "AprovacaoService", "excluirOrdemAberta");
        navega("FichaTecnicaRecurso", "FichaTecnicaService", "");
        nota("ISP/LSP: cada recurso implementa so as interfaces que suporta (FichaTecnicaRecurso nao cria nem exclui).\n"
                + "Endpoints: /api/login, /api/logout, /api/clientes, /api/equipamentos, /api/orcamentos\n"
                + "(PATCH .../aprovar e .../recusar), /api/ordens-servico (PATCH iniciar | concluir | cancelar),\n"
                + "/api/fichas-tecnicas. Toda requisicao que altera dados exige o cabecalho X-CSRF-Token.",
                20, Math.max(maisEmbaixo(nucleo), maisEmbaixo("ClienteService", "AprovacaoService")) + 60);
    }

    // ------------------------------------------------------------------ 4.3

    private static void casosDeUso() throws Exception {
        String[] doTecnico = {"Fazer login / logout", "Consultar clientes", "Cadastrar e atualizar equipamento",
            "Elaborar e alterar orçamento com adicionais", "Aprovar ou recusar orçamento",
            "Excluir orçamento pendente ou recusado", "Abrir ordem de serviço", "Atualizar ordem de serviço",
            "Iniciar, concluir ou cancelar OS", "Atualizar ficha técnica", "Excluir OS aberta"};
        String[] doAdministrador = {"Cadastrar, alterar e excluir clientes", "Excluir equipamento",
            "Gerenciar usuários"};
        desenharCasos(casosDeUso, "4.3 Casos de Uso", "4.3-casos-de-uso", doTecnico, doAdministrador);
        nota("As mesmas operacoes estao na API REST (/api), com as mesmas permissoes (RegrasDeAcesso).", 760, 20);
    }

    /** Casos de uso compartilhados por M1 e M2. */
    static void desenharCasos(IPackage p, String nome, String arquivo, String[] doTecnico, String[] doAdministrador)
            throws Exception {
        if (!C.containsKey("Tecnico")) {
            C.put("Tecnico", casos.createActor(p, "Técnico"));
        }
        if (!C.containsKey("Administrador")) {
            C.put("Administrador", casos.createActor(p, "Administrador"));
        }
        for (String caso : doTecnico) {
            C.put(caso, (com.change_vision.jude.api.inf.model.IClass) (Object) casos.createUseCase(p, caso));
        }
        for (String caso : doAdministrador) {
            C.put(caso, (com.change_vision.jude.api.inf.model.IClass) (Object) casos.createUseCase(p, caso));
        }
        diagramaDeCasos(p, nome, arquivo);
        double passo = 62;
        double yCaso = 20;
        for (String caso : doTecnico) {
            no(caso, 330, yCaso);
            yCaso += passo;
        }
        double yAdm = yCaso + 40;
        for (String caso : doAdministrador) {
            no(caso, 330, yAdm);
            yAdm += passo;
        }
        no("Tecnico", 60, (20 + yCaso) / 2 - 40);
        no("Administrador", 60, (yCaso + 40 + yAdm) / 2 - 40);
        heranca("Administrador", "Tecnico");
        for (String caso : doTecnico) {
            associacao("Tecnico", caso, "", "", "", "");
        }
        for (String caso : doAdministrador) {
            associacao("Administrador", caso, "", "", "", "");
        }
        usa("Abrir ordem de serviço", "Aprovar ou recusar orçamento", "", "include");
    }

    // ------------------------------------------------------------------ 4.4

    /** Implantacao compartilhada por M1 e M2 (a M1 tinha o driver MySQL como alternativa). */
    static void desenharImplantacao(IPackage p, String nome, String arquivo, boolean comMySQL) throws Exception {
        classe(p, "Computador do usuario", "device");
        classe(p, "Navegador web", "executionEnvironment");
        classe(p, "Render Web Service", "node");
        classe(p, "Container Docker", "executionEnvironment");
        classe(p, "assistencia-tecnica", "artifact");
        classe(p, "Banco H2", "database");
        classe(p, "Disco persistente", "device");
        diagramaDeClasses(p, nome, arquivo);
        no("Computador do usuario", 20, 40);
        no("Navegador web", 20, 200);
        no("Render Web Service", 420, 40);
        no("Container Docker", 420, 200);
        no("assistencia-tecnica", 420, 360);
        no("Banco H2", 780, 360);
        no("Disco persistente", 780, 520);
        composicao("Computador do usuario", "Navegador web", "");
        composicao("Render Web Service", "Container Docker", "");
        composicao("Container Docker", "assistencia-tecnica", "");
        composicao("Container Docker", "Banco H2", "");
        composicao("Render Web Service", "Disco persistente", "");
        navega("Navegador web", "assistencia-tecnica", "HTTPS");
        navega("assistencia-tecnica", "Banco H2", "JDBC");
        navega("Banco H2", "Disco persistente", "grava em /app/data");
        String detalhes = "Render.com: Web Service, plano free, regiao Ohio (render.yaml).\n"
                + "Container Docker: maven:3.9-eclipse-temurin-17-alpine (Dockerfile), executa mvn exec:exec.\n"
                + "assistencia-tecnica 1.0.0: Java 17, Tomcat embarcado 9.0.86, "
                + (comMySQL ? "Servlets + JSP" : "Servlets + JSP + API REST") + ", porta 8080 (PORT).\n"
                + "Banco H2 2.2.224 modo MySQL, arquivo /app/data/assistenciadb (DATABASE_FILE).\n"
                + "Disco persistente: 1 GB montado em /app/data.";
        if (comMySQL) {
            classe(p, "MySQL opcional", "database");
            no("MySQL opcional", 780, 200);
            usa("assistencia-tecnica", "MySQL opcional", "JDBC, se DB_URL apontar para MySQL");
            detalhes += "\nMySQL: driver mysql-connector-j 8.3.0 no pom.xml, usado so se DB_URL for informada.";
        }
        nota(detalhes, 20, 700);
    }

    // ------------------------------------------------------------------ sequencias

    private static void classesDaSequencia() throws Exception {
        if (!C.containsKey("Tecnico")) {
            C.put("Tecnico", casos.createActor(sequencias, "Técnico"));
        }
        classes(arquitetura, "OrdemServicoDAO", "OrcamentoDAO", "FichaTecnicaDAO", "EquipamentoDAO");
    }

    private static void sdAberturaDeOs() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "4.5 SD Abertura de OS", "4.5-seq-abertura-os");
        linhasDeVida(200, "U", "Tecnico", "F", "FrontControllerServlet", "CF", "CommandFactory",
                "C", "OrdemServicoInserirCommand", "A", "OrcamentoAprovarCommand", "S", "AprovacaoService",
                "T", "TransactionManager", "R", "RepositorioAprovacao", "O", "Orcamento",
                "RA", "RegistroDeAtendimento", "B", "Banco H2");
        msg("U", "F", "POST /controle (acao=ordemServico.inserir, id, ficha.*, csrfToken)");
        msg("F", "F", "TokenCsrf.validoNoFormulario(requisicao)");
        resposta(msg("F", "CF", "criar(acao)"), "OrdemServicoInserirCommand");
        msg("F", "C", "execute(requisicao, resposta)");
        msg("C", "A", "aprovar.execute(requisicao, resposta)");
        msg("A", "S", "aprovarOrcamento(id, dadosOrdem, dadosFicha)");
        msg("S", "T", "executar(conexao -> aprovar(...))");
        msg("S", "R", "orcamentoParaAtualizar(conexao, id)");
        msg("R", "B", "SELECT orcamento ... FOR UPDATE");
        msg("S", "R", "ordemCompleta(conexao, id)");
        double f1 = inicioDeFragmento();
        msg("S", "A", "devolve a ordem existente (sem alterar nada)");
        fragmento("break", "orcamento.aprovado() e ordem com ficha ja existem: repeticao idempotente", "A", "B", f1);
        msg("S", "O", "mudar(APROVAR): exige diagnostico e recusa RECUSADO");
        double f2 = inicioDeFragmento();
        msg("O", "S", "ConflictException / ValidationException");
        msg("T", "B", "rollback");
        fragmento("break", "RECUSADO ou sem diagnostico: HTTP 409 / 400", "S", "B", f2);
        msg("S", "R", "atualizar(conexao, orcamento)");
        msg("R", "B", "UPDATE orcamento (APROVADO)");
        msg("S", "R", "registrar(conexao, orcamento, dadosOrdem, dadosFicha)");
        msg("R", "RA", "registrar(...)");
        msg("RA", "B", "INSERT ordem_servico (OrdemServicoBuilder, ABERTA)");
        msg("RA", "B", "INSERT ficha_tecnica");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");
    }

    private static void sdElaboracaoDeOrcamento() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "4.6 SD Elaboracao de Orcamento", "4.6-seq-elaboracao-orcamento");
        linhasDeVida(190, "U", "Tecnico", "F", "FrontControllerServlet", "C", "OrcamentoInserirCommand",
                "S", "OrcamentoService", "T", "TransactionManager", "M", "OrcamentoMontado", "RO", "RepositorioOrcamento",
                "Bd", "OrcamentoBuilder", "O", "Orcamento", "DAO", "OrcamentoDAO", "P", "Proposta",
                "D", "ServicoOrcamento", "B", "Banco H2");
        msg("U", "F", "POST /controle (acao=orcamento.inserir, equipamentoId, problema, pecas, mao de obra, desconto, adicionais)");
        msg("F", "F", "TokenCsrf.validoNoFormulario(requisicao)");
        msg("F", "C", "execute(requisicao, resposta)");
        msg("C", "S", "cadastrar(dados)");
        msg("S", "T", "executar(conexao -> inserir(...))");
        msg("S", "M", "novo(repositorio, conexao, dados)");
        msg("M", "RO", "equipamentoInformado(conexao, dados)");
        msg("RO", "B", "SELECT equipamento (404 se nao existir)");
        msg("M", "Bd", "dados(...).equipamento(...).status(PENDENTE).build()");
        msg("Bd", "O", "Orcamento.de(campos): valida textos, valores e adicionais");
        msg("S", "RO", "inserir(conexao, orcamento)");
        msg("RO", "DAO", "inserir(conexao, orcamento)");
        msg("DAO", "O", "exportar()");
        msg("O", "P", "calcularTotal()");
        msg("P", "D", "Custos.comoServico(): new ServicoBase(pecas, maoDeObra)");
        msg("P", "D", "Condicoes.decorar(): AdicionalFactory.decorar(servico, tipo) por adicional");
        msg("P", "D", "calcularCusto()");
        msg("P", "P", "aplicarDesconto(custo): x (1 - desconto/100), HALF_UP");
        msg("DAO", "B", "INSERT orcamento (com valorTotal)");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para orcamento.consultar");
    }

    private static void sdAprovacaoEConclusao() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "4.7 SD Aprovacao e Conclusao", "4.7-seq-aprovacao-conclusao");
        linhasDeVida(210, "U", "Tecnico", "F", "FrontControllerServlet", "CA", "OrcamentoAprovarCommand",
                "AS", "AprovacaoService", "CI", "OrdemServicoIniciarCommand", "CC", "OrdemServicoConcluirCommand",
                "OS", "OrdemServicoService", "R", "OrdemServicoDAO", "OR", "OrdemServico", "B", "Banco H2");
        msg("U", "F", "POST acao=orcamento.aprovar (id, dados da OS e da ficha)");
        msg("F", "CA", "execute(requisicao, resposta)");
        msg("CA", "AS", "aprovarOrcamento(id, dadosOrdem, dadosFicha): ver 4.5");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar (OS ABERTA)");

        msg("U", "F", "POST acao=ordemServico.iniciar (id)");
        msg("F", "CI", "execute(requisicao, resposta)");
        msg("CI", "OS", "iniciar(id)");
        msg("OS", "R", "buscarPorIdParaUpdate(conexao, id)");
        msg("R", "B", "SELECT ordem_servico ... FOR UPDATE");
        msg("OS", "OR", "mudar(INICIAR): exige ABERTA -> EM_ANDAMENTO");
        msg("OS", "R", "atualizar(conexao, ordem)");
        msg("R", "B", "UPDATE ordem_servico + commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");

        msg("U", "F", "POST acao=ordemServico.concluir (id)");
        msg("F", "CC", "execute(requisicao, resposta)");
        msg("CC", "OS", "concluir(id)");
        msg("OS", "R", "buscarPorIdParaUpdate(conexao, id)");
        msg("OS", "OR", "mudar(CONCLUIR): exige EM_ANDAMENTO -> CONCLUIDA e grava dataConclusao");
        double f = inicioDeFragmento();
        msg("OR", "OS", "ConflictException (transicao invalida)");
        fragmento("break", "estado incompativel: HTTP 409, rollback", "OS", "OR", f);
        msg("OS", "R", "atualizar(conexao, ordem)");
        msg("R", "B", "UPDATE ordem_servico + commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");
    }

    private static void sdExclusaoDeOs() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "4.8 SD Exclusao de OS", "4.8-seq-exclusao-os");
        linhasDeVida(210, "U", "Tecnico", "F", "FrontControllerServlet", "C", "OrdemServicoExcluirCommand",
                "S", "AprovacaoService", "T", "TransactionManager", "R", "RepositorioAprovacao",
                "RA", "RegistroDeAtendimento", "OR", "OrdemServico", "O", "Orcamento", "B", "Banco H2");
        msg("U", "F", "POST acao=ordemServico.excluir (id, csrfToken)");
        msg("F", "C", "execute(requisicao, resposta)");
        msg("C", "S", "excluirOrdemAberta(id)");
        msg("S", "T", "executar(conexao -> excluirOrdem(...))");
        msg("S", "R", "ordemParaAtualizar(conexao, id)");
        msg("R", "B", "SELECT ordem_servico ... FOR UPDATE");
        msg("S", "OR", "exigir(ABERTA_PARA_EXCLUIR)");
        double f = inicioDeFragmento();
        msg("OR", "S", "ConflictException");
        msg("T", "B", "rollback");
        fragmento("break", "OS nao esta ABERTA: HTTP 409, registros preservados", "S", "B", f);
        msg("S", "R", "orcamentoDaOrdem(conexao, ordem)");
        msg("R", "B", "SELECT orcamento ... FOR UPDATE");
        msg("S", "R", "remover(conexao, ordemId)");
        msg("R", "RA", "remover(conexao, ordemId)");
        msg("RA", "B", "DELETE ficha_tecnica");
        msg("RA", "B", "DELETE ordem_servico");
        msg("S", "O", "mudar(VOLTAR_PARA_PENDENTE)");
        msg("S", "R", "atualizar(conexao, orcamento)");
        msg("R", "B", "UPDATE orcamento (PENDENTE)");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.listar");
    }
}
