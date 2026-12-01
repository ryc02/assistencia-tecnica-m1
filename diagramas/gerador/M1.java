import com.change_vision.jude.api.inf.model.IModel;
import com.change_vision.jude.api.inf.model.IPackage;
import com.change_vision.jude.api.inf.presentation.ILinkPresentation;

/** Diagramas da M1, conforme o codigo do commit 1d88d76 (entrega da M1). */
final class M1 extends GeradorAstah {

    private static IPackage dominio, arquitetura, casosDeUso, implantacao, sequencias;

    static void gerar(final IModel raiz) {
        etapa("Pacotes", () -> {
            dominio = pacote(raiz, "dominio");
            arquitetura = pacote(raiz, "arquitetura");
            casosDeUso = pacote(raiz, "casos de uso");
            implantacao = pacote(raiz, "implantacao");
            sequencias = pacote(raiz, "sequencias");
        });
        etapa("M1-1 Classes de dominio", M1::classesDeDominio);
        etapa("M1-2 Arquitetura e padroes", M1::arquitetura);
        etapa("M1-3 Casos de uso", M1::casosDeUso);
        etapa("M1-4 Implantacao", M1::implantacao);
        etapa("M1-5 SD01 Abertura de OS", M1::sdAberturaDeOs);
        etapa("M1-6 SD02 Elaboracao de orcamento", M1::sdElaboracaoDeOrcamento);
        etapa("M1-7 SD03 Aprovacao e conclusao", M1::sdAprovacaoEConclusao);
        etapa("M1-8 SD04 Exclusao de OS", M1::sdExclusaoDeOs);
    }

    // ------------------------------------------------------------------ M1-1

    private static void classesDeDominio() throws Exception {
        IPackage p = dominio;
        interfaceUml(p, "Serializable");
        abstrata(p, "Pessoa");
        classes(p, "Cliente", "Usuario", "Equipamento", "Orcamento", "OrdemServico", "FichaTecnica");
        enumeracao(p, "StatusOrcamento", "PENDENTE", "APROVADO", "RECUSADO");
        enumeracao(p, "StatusOrdem", "ABERTA", "EM_ANDAMENTO", "CONCLUIDA", "CANCELADA");
        enumeracao(p, "Prioridade", "BAIXA", "NORMAL", "ALTA");
        enumeracao(p, "EstadoConservacao", "NAO_AVALIADO", "BOM", "REGULAR", "RUIM");

        atributos("Pessoa", "-id:Long", "-nome:String", "-email:String");
        atributos("Cliente", "-cpf:String", "-telefone:String", "-logradouro:String", "-numero:String",
                "-bairro:String", "-cidade:String", "-dataCadastro:LocalDateTime");
        atributos("Usuario", "-senha:String", "-cargo:String");
        atributos("Equipamento", "-id:Long", "-cliente:Cliente", "-tipo:String", "-marca:String", "-modelo:String",
                "-numeroSerie:String", "-cor:String", "-voltagem:String", "-descricao:String",
                "-dataCadastro:LocalDateTime");
        atributos("Orcamento", "-id:Long", "-equipamento:Equipamento", "-descricaoProblema:String",
                "-diagnostico:String", "-valorPecas:BigDecimal", "-valorMaoDeObra:BigDecimal",
                "-percentualDesconto:BigDecimal", "-valorTotal:BigDecimal", "-status:StatusOrcamento",
                "-dataCriacao:LocalDateTime");
        operacoes("Orcamento", "+calcularTotal():BigDecimal");
        atributos("OrdemServico", "-id:Long", "-orcamento:Orcamento", "-responsavel:String",
                "-prioridade:Prioridade", "-status:StatusOrdem", "-dataAbertura:LocalDateTime",
                "-previsaoConclusao:LocalDateTime", "-dataConclusao:LocalDateTime", "-observacoes:String",
                "-prazoGarantiaDias:Integer");
        atributos("FichaTecnica", "-id:Long", "-ordemServico:OrdemServico",
                "-estadoConservacao:EstadoConservacao", "-acessoriosEntregues:String", "-ligaNormalmente:Boolean",
                "-possuiAvarias:Boolean", "-descricaoAvarias:String", "-testeInicial:String",
                "-observacoesRecebimento:String", "-dataRegistro:LocalDateTime");

        diagramaDeClasses(dominio, "M1-1 Classes de Dominio", "M1-1-classes-dominio");
        no("Serializable", 300, 20);
        no("Pessoa", 270, base("Serializable") + 60);
        no("Cliente", 20, base("Pessoa") + 70);
        no("Usuario", direita("Cliente") + 60, base("Pessoa") + 70);
        no("Equipamento", maisADireita("Usuario", "Pessoa") + 130, 20);
        no("Orcamento", direita("Equipamento") + 150, 20);
        no("OrdemServico", esquerda("Orcamento"), base("Orcamento") + 110);
        no("FichaTecnica", esquerda("Equipamento"), topo("OrdemServico"));
        no("EstadoConservacao", esquerda("FichaTecnica"), base("FichaTecnica") + 60);
        coluna(direita("Orcamento") + 140, 20, 40, "StatusOrcamento", "StatusOrdem", "Prioridade");

        realiza("Pessoa", "Serializable");
        heranca("Cliente", "Pessoa");
        heranca("Usuario", "Pessoa");
        associacao("Equipamento", "Cliente", "cliente", "0..*", "1", "navegavel");
        associacao("Orcamento", "Equipamento", "equipamento", "0..*", "1", "navegavel");
        associacao("OrdemServico", "Orcamento", "orcamento", "0..1", "1", "navegavel");
        associacao("OrdemServico", "FichaTecnica", "ordemServico", "1", "1", "composicao");
        navega("Orcamento", "StatusOrcamento", "");
        navega("OrdemServico", "StatusOrdem", "");
        navega("OrdemServico", "Prioridade", "");
        navega("FichaTecnica", "EstadoConservacao", "");
        nota("Todas as classes tem getters e setters publicos para cada atributo (omitidos).\n"
                + "Cargo do usuario e texto: Administrador ou Tecnico.\n"
                + "A ficha guarda a referencia a ordem e nasce e morre junto com ela (composicao).",
                40, Math.max(base("Cliente"), base("Usuario")) + 40);
    }

    // ------------------------------------------------------------------ M1-2

    private static final String[] COMANDOS = {"ClienteInserirCommand", "EfetuarLoginCommand",
        "OrcamentoInserirCommand", "OrcamentoAprovarCommand", "OrdemServicoInserirCommand",
        "OrdemServicoIniciarCommand", "OrdemServicoConcluirCommand", "OrdemServicoExcluirCommand"};

    private static void arquitetura() throws Exception {
        IPackage p = arquitetura;
        interfaces(p, "ICommand", "ClienteDAO", "UsuarioDAO", "OrcamentoDAO", "OrdemServicoDAO", "FichaTecnicaDAO");
        classe(p, "AppLauncher", "Tomcat embarcado");
        classe(p, "AuthFilter", "filter");
        classe(p, "FrontControllerServlet", "front controller");
        classe(p, "CsrfUtil");
        classe(p, "CommandFactory", "factory");
        classes(p, COMANDOS);
        classes(p, "ClienteService", "UsuarioService", "OrcamentoService", "OrdemServicoService");
        classe(p, "OrcamentoBuilder", "builder");
        classe(p, "OrdemServicoBuilder", "builder");
        classe(p, "FichaTecnicaBuilder", "builder");
        classes(p, "TransactionManager", "ConnectionFactory", "ClienteDAOJDBC", "UsuarioDAOJDBC",
                "OrcamentoDAOJDBC", "OrdemServicoDAOJDBC", "FichaTecnicaDAOJDBC");
        classe(p, "JSP", "view");
        classe(p, "BancoDeDados", "database");

        operacoes("AppLauncher", "+$main(args:String[])");
        operacoes("AuthFilter", "+doFilter(req:ServletRequest, res:ServletResponse, chain:FilterChain)");
        operacoes("FrontControllerServlet", "#doGet(request:HttpServletRequest, response:HttpServletResponse)",
                "#doPost(request:HttpServletRequest, response:HttpServletResponse)");
        operacoes("CsrfUtil", "+$getToken(session:HttpSession):String", "+$isValid(request:HttpServletRequest):boolean");
        atributos("CommandFactory", "-comandos:Map<String,ICommand>");
        operacoes("CommandFactory", "+$createCommand(acao:String):ICommand", "+$isPostAction(acao:String):boolean");
        operacoes("ICommand", "+execute(request:HttpServletRequest, response:HttpServletResponse):String");
        operacoes("OrcamentoService", "+cadastrar(equipamentoId:Long, descricaoProblema:String, diagnostico:String, "
                + "valorPecas:BigDecimal, valorMaoDeObra:BigDecimal, percentualDesconto:BigDecimal):Orcamento",
                "+aprovarOrcamento(orcamentoId:Long, responsavel:String, prioridade:Prioridade, "
                + "previsaoConclusao:LocalDateTime, observacoesOrdem:String, prazoGarantiaDias:Integer, "
                + "estadoConservacao:EstadoConservacao, acessoriosEntregues:String, ligaNormalmente:Boolean, "
                + "possuiAvarias:Boolean, descricaoAvarias:String, testeInicial:String, "
                + "observacoesFicha:String):OrdemServico",
                "+excluirOrdemAberta(ordemServicoId:Long)");
        operacoes("OrdemServicoService", "+iniciar(id:Long)", "+concluir(id:Long)", "+cancelar(id:Long)");
        operacoes("ClienteService", "+cadastrar(nome:String, cpf:String, email:String, telefone:String, "
                + "logradouro:String, numero:String, bairro:String, cidade:String):Cliente");
        operacoes("UsuarioService", "+efetuarLogin(email:String, senha:String):Usuario");
        operacoes("TransactionManager", "+$executeInTransaction(action:TransactionAction):T");
        operacoes("ConnectionFactory", "+$getConnection():Connection");

        diagramaDeClasses(arquitetura, "M1-2 Arquitetura e Padroes", "M1-2-arquitetura");
        coluna(20, 20, 60, "AppLauncher", "AuthFilter", "FrontControllerServlet", "CsrfUtil", "JSP");
        double x2 = maisADireita("AppLauncher", "AuthFilter", "FrontControllerServlet", "CsrfUtil") + 110;
        coluna(x2, 20, 90, "CommandFactory", "ICommand");
        double x3 = maisADireita("CommandFactory", "ICommand") + 130;
        coluna(x3, 20, 22, COMANDOS);
        double x4 = maisADireita(COMANDOS) + 150;
        coluna(x4, 20, 60, "ClienteService", "UsuarioService", "OrdemServicoService");
        no("TransactionManager", x4, base("OrdemServicoService") + 70);
        no("ConnectionFactory", x4, base("TransactionManager") + 50);
        String[] daos = {"ClienteDAO", "UsuarioDAO", "OrcamentoDAO", "OrdemServicoDAO", "FichaTecnicaDAO"};
        double x5 = maisADireita("ClienteService", "UsuarioService", "OrdemServicoService", "TransactionManager",
                "ConnectionFactory") + 170;
        coluna(x5, 20, 40, daos);
        double x6 = maisADireita(daos) + 120;
        for (String dao : daos) {
            no(dao + "JDBC", x6, topo(dao));
        }
        no("BancoDeDados", x5, topo("ConnectionFactory"));
        double yBaixo = Math.max(maisEmbaixo(COMANDOS), maisEmbaixo("ConnectionFactory", "FichaTecnicaDAO",
                "BancoDeDados")) + 130;
        no("OrcamentoService", x3, yBaixo);
        linha(x3, base("OrcamentoService") + 80, 40, "OrcamentoBuilder", "OrdemServicoBuilder", "FichaTecnicaBuilder");

        usa("AppLauncher", "FrontControllerServlet", "registra");
        usa("AppLauncher", "AuthFilter", "registra");
        usa("AuthFilter", "FrontControllerServlet", "filtra");
        usa("FrontControllerServlet", "CsrfUtil", "");
        usa("FrontControllerServlet", "CommandFactory", "");
        usa("FrontControllerServlet", "JSP", "forward");
        usa("CommandFactory", "ICommand", "cria");
        for (String comando : COMANDOS) {
            realiza(comando, "ICommand");
        }
        navega("OrdemServicoInserirCommand", "OrcamentoAprovarCommand", "delega");
        navega("ClienteInserirCommand", "ClienteService", "new");
        navega("EfetuarLoginCommand", "UsuarioService", "new");
        navega("OrcamentoInserirCommand", "OrcamentoService", "new");
        navega("OrcamentoAprovarCommand", "OrcamentoService", "new");
        navega("OrdemServicoExcluirCommand", "OrcamentoService", "new");
        navega("OrdemServicoIniciarCommand", "OrdemServicoService", "new");
        navega("OrdemServicoConcluirCommand", "OrdemServicoService", "new");
        usa("OrcamentoService", "OrcamentoBuilder", "");
        usa("OrcamentoService", "OrdemServicoBuilder", "");
        usa("OrcamentoService", "FichaTecnicaBuilder", "");
        navega("ClienteService", "ClienteDAO", "");
        navega("UsuarioService", "UsuarioDAO", "");
        navega("OrcamentoService", "OrcamentoDAO", "");
        navega("OrcamentoService", "OrdemServicoDAO", "");
        navega("OrcamentoService", "FichaTecnicaDAO", "");
        navega("OrdemServicoService", "OrdemServicoDAO", "");
        for (String dao : new String[] {"ClienteDAO", "UsuarioDAO", "OrcamentoDAO", "OrdemServicoDAO",
            "FichaTecnicaDAO"}) {
            realiza(dao + "JDBC", dao);
        }
        usa("OrcamentoService", "TransactionManager", "");
        usa("OrdemServicoService", "TransactionManager", "");
        usa("TransactionManager", "ConnectionFactory", "");
        navega("ConnectionFactory", "BancoDeDados", "JDBC");
        nota("M1: a CommandFactory guarda um Map com new de cada Command.\n"
                + "Cada Command cria seu Service com new, e cada Service cria seus DAOs com new ...DAOJDBC()\n"
                + "(sem injecao de dependencia). Aparecem os Commands do fluxo principal: ao todo sao 35.\n"
                + "Banco: H2 em arquivo por padrao; MySQL se a variavel DB_URL apontar para ele.",
                20, base("JSP") + 60);
    }

    // ------------------------------------------------------------------ M1-3

    private static void casosDeUso() throws Exception {
        IPackage p = casosDeUso;
        C.put("Tecnico", casos.createActor(p, "Técnico"));
        C.put("Administrador", casos.createActor(p, "Administrador"));
        String[] doTecnico = {"Fazer login / logout", "Consultar clientes", "Cadastrar e atualizar equipamento",
            "Elaborar e alterar orçamento", "Aprovar ou recusar orçamento", "Excluir orçamento pendente ou recusado",
            "Abrir ordem de serviço", "Atualizar ordem de serviço", "Iniciar, concluir ou cancelar OS",
            "Atualizar ficha técnica", "Excluir OS aberta"};
        String[] doAdministrador = {"Cadastrar, alterar e excluir clientes", "Excluir equipamento",
            "Gerenciar usuários"};
        M2.desenharCasos(p, "M1-3 Casos de Uso", "M1-3-casos-de-uso", doTecnico, doAdministrador);
    }

    // ------------------------------------------------------------------ M1-4

    private static void implantacao() throws Exception {
        M2.desenharImplantacao(implantacao, "M1-4 Implantacao", "M1-4-implantacao", true);
    }

    // ------------------------------------------------------------------ sequencias

    private static void classesDaSequencia() throws Exception {
        IPackage p = sequencias;
        if (!C.containsKey("Tecnico")) {
            C.put("Tecnico", casos.createActor(p, "Técnico"));
        }
        classes(p, "OrcamentoInserirCommand", "OrcamentoAprovarCommand", "OrdemServicoInserirCommand",
                "OrdemServicoIniciarCommand", "OrdemServicoConcluirCommand", "OrdemServicoExcluirCommand",
                "FrontControllerServlet", "CommandFactory", "OrcamentoService", "OrdemServicoService",
                "TransactionManager", "OrcamentoBuilder", "Orcamento", "Banco H2");
        interfaces(p, "OrcamentoDAO", "OrdemServicoDAO", "FichaTecnicaDAO", "EquipamentoDAO");
    }

    private static void sdAberturaDeOs() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "M1-5 SD01 Abertura de OS", "M1-5-seq-abertura-os");
        linhasDeVida(190, "U", "Tecnico", "F", "FrontControllerServlet", "CF", "CommandFactory",
                "C", "OrdemServicoInserirCommand", "A", "OrcamentoAprovarCommand", "S", "OrcamentoService",
                "T", "TransactionManager", "OD", "OrcamentoDAO", "OSD", "OrdemServicoDAO", "FD", "FichaTecnicaDAO",
                "B", "Banco H2");
        msg("U", "F", "POST /controle (acao=ordemServico.inserir, id, dados da OS e da ficha, csrfToken)");
        msg("F", "F", "CsrfUtil.isValid(request)");
        resposta(msg("F", "CF", "createCommand(acao)"), "OrdemServicoInserirCommand");
        msg("F", "C", "execute(request, response)");
        msg("C", "A", "execute(request, response)");
        msg("A", "S", "aprovarOrcamento(id, responsavel, prioridade, ..., observacoesFicha)");
        msg("S", "T", "executeInTransaction(conn -> ...)");
        msg("S", "OD", "buscarPorIdParaUpdate(conn, id)");
        msg("OD", "B", "SELECT orcamento ... FOR UPDATE");
        double f1 = inicioDeFragmento();
        msg("S", "OSD", "buscarPorOrcamentoId(conn, id)");
        msg("S", "FD", "buscarPorOrdemServicoId(conn, ordemId)");
        fragmento("break", "ja APROVADO com ordem e ficha: devolve a ordem existente", "S", "FD", f1);
        double f2 = inicioDeFragmento();
        msg("S", "T", "ConflictException (RECUSADO) / ValidationException (sem diagnostico)");
        msg("T", "B", "rollback");
        fragmento("break", "RECUSADO ou sem diagnostico", "S", "B", f2);
        msg("S", "S", "orc.setValorTotal(orc.calcularTotal())");
        msg("S", "S", "new OrdemServicoBuilder()...status(ABERTA).build()");
        msg("S", "OSD", "inserir(conn, ordem)");
        msg("OSD", "B", "INSERT ordem_servico");
        msg("S", "S", "new FichaTecnicaBuilder()...build()");
        msg("S", "FD", "inserir(conn, ficha)");
        msg("FD", "B", "INSERT ficha_tecnica");
        msg("S", "OD", "atualizar(conn, orc) com status APROVADO");
        msg("OD", "B", "UPDATE orcamento");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");
    }

    private static void sdElaboracaoDeOrcamento() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "M1-6 SD02 Elaboracao de Orcamento", "M1-6-seq-elaboracao-orcamento");
        linhasDeVida(200, "U", "Tecnico", "F", "FrontControllerServlet", "C", "OrcamentoInserirCommand",
                "S", "OrcamentoService", "T", "TransactionManager", "ED", "EquipamentoDAO", "Bd", "OrcamentoBuilder",
                "O", "Orcamento", "OD", "OrcamentoDAO", "B", "Banco H2");
        msg("U", "F", "POST /controle (acao=orcamento.inserir, equipamentoId, problema, diagnostico, pecas, mao de obra, desconto)");
        msg("F", "F", "CsrfUtil.isValid(request)");
        msg("F", "C", "execute(request, response)");
        msg("C", "S", "cadastrar(equipamentoId, descricaoProblema, diagnostico, valorPecas, valorMaoDeObra, percentualDesconto)");
        msg("S", "T", "executeInTransaction(conn -> ...)");
        msg("S", "ED", "buscarPorId(conn, equipamentoId)");
        msg("ED", "B", "SELECT equipamento");
        double f = inicioDeFragmento();
        msg("S", "T", "NotFoundException");
        msg("T", "B", "rollback");
        fragmento("break", "equipamento nao existe: HTTP 404", "S", "B", f);
        msg("S", "Bd", "equipamento(...).descricaoProblema(...)...status(PENDENTE)");
        msg("S", "Bd", "build()");
        msg("Bd", "Bd", "valida obrigatorios, valores >= 0 e desconto de 0 a 100%");
        msg("Bd", "O", "new Orcamento(...)");
        msg("O", "O", "calcularTotal(): (pecas + mao de obra) x (1 - desconto/100), HALF_UP");
        msg("S", "OD", "inserir(conn, orcamento)");
        msg("OD", "B", "INSERT orcamento");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para orcamento.consultar");
    }

    private static void sdAprovacaoEConclusao() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "M1-7 SD03 Aprovacao e Conclusao", "M1-7-seq-aprovacao-conclusao");
        linhasDeVida(210, "U", "Tecnico", "F", "FrontControllerServlet", "CA", "OrcamentoAprovarCommand",
                "OrS", "OrcamentoService", "CI", "OrdemServicoIniciarCommand", "CC", "OrdemServicoConcluirCommand",
                "OS", "OrdemServicoService", "R", "OrdemServicoDAO", "B", "Banco H2");
        msg("U", "F", "POST acao=orcamento.aprovar (id, dados da OS e da ficha)");
        msg("F", "CA", "execute(request, response)");
        msg("CA", "OrS", "aprovarOrcamento(...): mesma transacao do SD01 (OS ABERTA + ficha + orcamento APROVADO)");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");

        msg("U", "F", "POST acao=ordemServico.iniciar (id)");
        msg("F", "CI", "execute(request, response)");
        msg("CI", "OS", "iniciar(id)");
        msg("OS", "OS", "alterarStatus(id, ABERTA, EM_ANDAMENTO, null)");
        msg("OS", "R", "buscarPorIdParaUpdate(conn, id)");
        msg("R", "B", "SELECT ordem_servico ... FOR UPDATE");
        double f1 = inicioDeFragmento();
        msg("OS", "OS", "ConflictException + rollback");
        fragmento("break", "status diferente de ABERTA: HTTP 409", "OS", "B", f1);
        msg("OS", "OS", "os.setStatus(EM_ANDAMENTO)");
        msg("OS", "R", "atualizar(conn, os)");
        msg("R", "B", "UPDATE ordem_servico + commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");

        msg("U", "F", "POST acao=ordemServico.concluir (id)");
        msg("F", "CC", "execute(request, response)");
        msg("CC", "OS", "concluir(id)");
        msg("OS", "OS", "alterarStatus(id, EM_ANDAMENTO, CONCLUIDA, now())");
        msg("OS", "R", "buscarPorIdParaUpdate(conn, id)");
        double f2 = inicioDeFragmento();
        msg("OS", "OS", "ConflictException + rollback");
        fragmento("break", "status diferente de EM_ANDAMENTO: HTTP 409", "OS", "B", f2);
        msg("OS", "OS", "setStatus(CONCLUIDA), setDataConclusao(now())");
        msg("OS", "R", "atualizar(conn, os)");
        msg("R", "B", "UPDATE ordem_servico + commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.consultar");
    }

    private static void sdExclusaoDeOs() throws Exception {
        classesDaSequencia();
        sequencia(sequencias, "M1-8 SD04 Exclusao de OS", "M1-8-seq-exclusao-os");
        linhasDeVida(200, "U", "Tecnico", "F", "FrontControllerServlet", "C", "OrdemServicoExcluirCommand",
                "S", "OrcamentoService", "T", "TransactionManager", "OSD", "OrdemServicoDAO", "OD", "OrcamentoDAO",
                "FD", "FichaTecnicaDAO", "B", "Banco H2");
        msg("U", "F", "POST acao=ordemServico.excluir (id, csrfToken)");
        msg("F", "C", "execute(request, response)");
        msg("C", "S", "excluirOrdemAberta(id)");
        msg("S", "T", "executeInTransaction(conn -> ...)");
        msg("S", "OSD", "buscarPorIdParaUpdate(conn, id)");
        msg("OSD", "B", "SELECT ordem_servico ... FOR UPDATE");
        double f = inicioDeFragmento();
        msg("S", "T", "ConflictException");
        msg("T", "B", "rollback");
        fragmento("break", "status diferente de ABERTA: HTTP 409, registros preservados", "S", "B", f);
        msg("S", "OD", "buscarPorIdParaUpdate(conn, orcamentoId)");
        msg("OD", "B", "SELECT orcamento ... FOR UPDATE");
        msg("S", "FD", "excluirPorOrdemServicoId(conn, id)");
        msg("FD", "B", "DELETE ficha_tecnica");
        msg("S", "OSD", "excluir(conn, id)");
        msg("OSD", "B", "DELETE ordem_servico");
        msg("S", "S", "orc.setStatus(PENDENTE)");
        msg("S", "OD", "atualizar(conn, orc)");
        msg("OD", "B", "UPDATE orcamento");
        msg("T", "B", "commit");
        fim("Resposta ao navegador: 303 See Other, redireciona para ordemServico.listar");
    }

}
