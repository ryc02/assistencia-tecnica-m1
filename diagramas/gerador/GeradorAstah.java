import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.editor.BasicModelEditor;
import com.change_vision.jude.api.inf.editor.ClassDiagramEditor;
import com.change_vision.jude.api.inf.editor.IDiagramEditorFactory;
import com.change_vision.jude.api.inf.editor.IModelEditorFactory;
import com.change_vision.jude.api.inf.editor.SequenceDiagramEditor;
import com.change_vision.jude.api.inf.editor.TransactionManager;
import com.change_vision.jude.api.inf.editor.UseCaseDiagramEditor;
import com.change_vision.jude.api.inf.editor.UseCaseModelEditor;
import com.change_vision.jude.api.inf.model.IAssociation;
import com.change_vision.jude.api.inf.model.IAttribute;
import com.change_vision.jude.api.inf.model.IClass;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.IElement;
import com.change_vision.jude.api.inf.model.IModel;
import com.change_vision.jude.api.inf.model.IMultiplicityRange;
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.model.IOperation;
import com.change_vision.jude.api.inf.model.IPackage;
import com.change_vision.jude.api.inf.presentation.ILinkPresentation;
import com.change_vision.jude.api.inf.presentation.INodePresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;

import java.awt.geom.Point2D;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gera os projetos Astah (.asta) da M1 e da M2 do Sistema de Assistencia Tecnica (G22) e exporta cada diagrama
 * em PNG. Conteudo montado a partir do codigo: M1 = commit 1d88d76 (entrega da M1), M2 = master atual.
 * Uso: java -cp "out;<astah>\astah-uml.jar;<astah>\lib\*" GeradorAstah m1|m2 arquivo.asta
 * As imagens PNG sao exportadas depois pelo gerar-diagramas.bat (linha de comando do Astah).
 */
public class GeradorAstah {

    static ProjectAccessor projeto;
    static BasicModelEditor modelos;
    static UseCaseModelEditor casos;
    static IDiagramEditorFactory diagramas;

    static final Map<String, IClass> C = new HashMap<String, IClass>();
    static final Map<String, INodePresentation> NOS = new HashMap<String, INodePresentation>();
    static final Set<String> INTERFACES = new HashSet<String>();
    static final Map<IDiagram, String> CRIADOS = new LinkedHashMap<IDiagram, String>();
    static ClassDiagramEditor editorDeClasses;
    static UseCaseDiagramEditor editorDeCasos;
    static SequenceDiagramEditor editorDeSequencia;
    static boolean emCasoDeUso;
    static double y;
    static int avisos;
    static int erros;

    interface Passo {
        void executar() throws Exception;
    }

    public static void main(String[] argumentos) throws Exception {
        String versao = argumentos[0];
        String saida = argumentos[1];
        projeto = AstahAPI.getAstahAPI().getProjectAccessor();
        projeto.create(saida);
        IModelEditorFactory fabrica = projeto.getModelEditorFactory();
        modelos = fabrica.getBasicModelEditor();
        casos = fabrica.getUseCaseModelEditor();
        diagramas = projeto.getDiagramEditorFactory();
        IModel raiz = projeto.getProject();
        if ("m1".equals(versao)) {
            M1.gerar(raiz);
        } else {
            M2.gerar(raiz);
        }
        projeto.save();
        escreverNomes(saida + ".nomes");
        projeto.close();
        System.out.println();
        System.out.println("Gerado: " + saida + "  (" + CRIADOS.size() + " diagramas, " + erros + " erro(s), "
                + avisos + " aviso(s))");
        System.exit(erros > 0 ? 1 : 0);
    }

    /** Lista "nome do diagrama|nome do arquivo" para o .bat renomear os PNG exportados. */
    static void escreverNomes(String arquivo) throws Exception {
        try (java.io.PrintWriter saida = new java.io.PrintWriter(arquivo, "UTF-8")) {
            for (Map.Entry<IDiagram, String> item : CRIADOS.entrySet()) {
                saida.println(item.getKey().getName() + "|" + item.getValue());
            }
        }
    }

    static void etapa(String nome, Passo passo) {
        try {
            TransactionManager.beginTransaction();
            passo.executar();
            TransactionManager.endTransaction();
            System.out.println("ok    " + nome);
        } catch (Throwable erro) {
            erros++;
            try { TransactionManager.abortTransaction(); } catch (Throwable ignorado) { }
            System.out.println("ERRO  " + nome + ": " + erro);
            erro.printStackTrace(System.out);
        }
    }

    static void aviso(String texto) {
        avisos++;
        System.out.println("  aviso: " + texto);
    }

    // ================================================================== modelo

    static IPackage pacote(IPackage dono, String nome) throws Exception {
        return modelos.createPackage(dono, nome);
    }

    static IClass c(String nome) {
        IClass classe = C.get(nome);
        if (classe == null) {
            throw new IllegalArgumentException("Elemento ainda nao criado: " + nome);
        }
        return classe;
    }

    static IClass classe(IPackage p, String nome, String... estereotipos) throws Exception {
        if (C.containsKey(nome)) {
            return C.get(nome);
        }
        IClass x = modelos.createClass(p, nome);
        for (String e : estereotipos) {
            x.addStereotype(e);
        }
        C.put(nome, x);
        return x;
    }

    static void classes(IPackage p, String... nomes) throws Exception {
        for (String n : nomes) {
            classe(p, n);
        }
    }

    static IClass abstrata(IPackage p, String nome, String... estereotipos) throws Exception {
        boolean nova = !C.containsKey(nome);
        IClass x = classe(p, nome, estereotipos);
        if (nova && !chamou(x, "setAbstract", Boolean.TRUE)) {
            aviso("abstract " + nome);
        }
        return x;
    }

    static IClass interfaceUml(IPackage p, String nome) throws Exception {
        if (C.containsKey(nome)) {
            return C.get(nome);
        }
        IClass x = modelos.createInterface(p, nome);
        C.put(nome, x);
        INTERFACES.add(nome);
        return x;
    }

    static void interfaces(IPackage p, String... nomes) throws Exception {
        for (String n : nomes) {
            interfaceUml(p, n);
        }
    }

    static IClass enumeracao(IPackage p, String nome, String... literais) throws Exception {
        if (C.containsKey(nome)) {
            return C.get(nome);
        }
        Object criada = chamarOuOk(modelos, "createEnumeration", p, nome);
        if (criada instanceof IClass) {
            IClass e = (IClass) criada;
            C.put(nome, e);
            for (String l : literais) {
                if (!chamou(modelos, "createEnumerationLiteral", e, l)) {
                    modelos.createAttribute(e, l, nome);
                }
            }
            return e;
        }
        IClass e = classe(p, nome, "enumeration");
        for (String l : literais) {
            visibilidade(modelos.createAttribute(e, l, nome), "public");
        }
        return e;
    }

    /** Atributos "-nome:Tipo" (+ publico, - privado, # protegido). */
    static void atributos(String classe, String... itens) throws Exception {
        for (String item : itens) {
            String vis = visibilidadeDe(item.charAt(0));
            String[] partes = item.substring(1).split(":", 2);
            String tipo = partes.length > 1 ? partes[1].trim() : "";
            IAttribute a;
            try {
                a = modelos.createAttribute(c(classe), partes[0].trim(), tipo);
            } catch (Throwable tipoComplexo) {
                aviso("tipo '" + tipo + "' simplificado em " + classe);
                a = modelos.createAttribute(c(classe), partes[0].trim(), tipo.replaceAll("<.*>", ""));
            }
            visibilidade(a, vis);
        }
    }

    /** Operacoes "+nome(p:Tipo, q:Tipo):Retorno"; depois da visibilidade, "$" = static e "*" = abstrata. */
    static void operacoes(String classe, String... itens) throws Exception {
        for (String item : itens) {
            String vis = visibilidadeDe(item.charAt(0));
            String resto = item.substring(1);
            boolean estatica = resto.startsWith("$");
            boolean abstrata = resto.startsWith("*");
            if (estatica || abstrata) {
                resto = resto.substring(1);
            }
            String nome = resto.substring(0, resto.indexOf('('));
            String params = resto.substring(resto.indexOf('(') + 1, resto.lastIndexOf(')'));
            String retorno = resto.substring(resto.lastIndexOf(')') + 1).replace(":", "").trim();
            IOperation o;
            try {
                o = modelos.createOperation(c(classe), nome, retorno.isEmpty() ? "void" : retorno);
            } catch (Throwable tipoComplexo) {
                aviso("retorno '" + retorno + "' simplificado em " + classe + "." + nome);
                o = modelos.createOperation(c(classe), nome, retorno.replaceAll("<.*>", ""));
            }
            visibilidade(o, vis);
            if (estatica && !chamou(o, "setStatic", Boolean.TRUE)) {
                aviso("static " + nome);
            }
            if (abstrata && !chamou(o, "setAbstract", Boolean.TRUE)) {
                aviso("abstract " + nome);
            }
            if (!params.trim().isEmpty()) {
                for (String p : params.split(",")) {
                    String[] np = p.split(":", 2);
                    String tipo = np.length > 1 ? np[1].trim() : "";
                    try {
                        modelos.createParameter(o, np[0].trim(), tipo);
                    } catch (Throwable tipoComplexo) {
                        modelos.createParameter(o, np[0].trim(), tipo.replaceAll("<.*>", ""));
                    }
                }
            }
        }
    }

    static String visibilidadeDe(char simbolo) {
        switch (simbolo) {
            case '+': return "public";
            case '#': return "protected";
            case '~': return "package";
            default: return "private";
        }
    }

    static void visibilidade(INamedElement elemento, String valor) {
        if (!chamou(elemento, "setVisibility", valor)) {
            aviso("visibilidade de " + elemento.getName());
        }
    }

    // ================================================================== relacionamentos

    static void heranca(String filha, String mae) throws Exception {
        desenhar(modelos.createGeneralization(c(filha), c(mae), ""), filha, mae);
    }

    static void realiza(String classe, String inter) throws Exception {
        desenhar(modelos.createRealization(c(classe), c(inter), ""), classe, inter);
    }

    /** Dependencia tracejada: cliente usa fornecedor. */
    static void usa(String cliente, String fornecedor, String rotulo, String... estereotipos) throws Exception {
        IElement d = modelos.createDependency(c(fornecedor), c(cliente), rotulo);
        for (String e : estereotipos) {
            d.addStereotype(e);
        }
        desenhar(d, cliente, fornecedor);
    }

    static void navega(String de, String para, String rotulo) throws Exception {
        associacao(de, para, rotulo, "", "", "navegavel");
    }

    /** multA fica na ponta de a, multB na ponta de b. tipo: navegavel | agregacao | composicao (losango em a) | "". */
    static void associacao(String a, String b, String rotulo, String multA, String multB, String tipo)
            throws Exception {
        IAssociation as = modelos.createAssociation(c(a), c(b), rotulo, "", "");
        IAttribute[] pontas = as.getMemberEnds();
        IAttribute pontaA = pontas[0];
        IAttribute pontaB = pontas[1];
        if (pontas[1].getType() == c(a) && pontas[0].getType() != c(a)) {
            pontaA = pontas[1];
            pontaB = pontas[0];
        }
        multiplicidade(pontaA, multA);
        multiplicidade(pontaB, multB);
        if (!tipo.isEmpty() && !chamou(pontaB, "setNavigability", "Navigable")) {
            aviso("navegabilidade " + a + " -> " + b);
        }
        if ("agregacao".equals(tipo) && !chamou(pontaA, "setAggregation")) {
            aviso("agregacao " + a);
        }
        if ("composicao".equals(tipo) && !chamou(pontaA, "setComposite")) {
            aviso("composicao " + a);
        }
        desenhar(as, a, b);
    }

    static void composicao(String todo, String parte, String rotulo) throws Exception {
        associacao(todo, parte, rotulo, "1", "1", "composicao");
    }

    static void multiplicidade(IAttribute ponta, String texto) {
        if (texto == null || texto.isEmpty()) {
            return;
        }
        int[][] faixa;
        if (texto.contains("..")) {
            String[] l = texto.split("\\.\\.");
            faixa = new int[][] {{limite(l[0]), limite(l[1])}};
        } else {
            faixa = new int[][] {{limite(texto)}};
        }
        if (!chamou(ponta, "setMultiplicity", (Object) faixa)) {
            aviso("multiplicidade " + texto);
        }
    }

    static int limite(String t) {
        return "*".equals(t.trim()) ? IMultiplicityRange.UNLIMITED : Integer.parseInt(t.trim());
    }

    // ================================================================== diagramas de classes e de casos de uso

    static void diagramaDeClasses(INamedElement dono, String nome, String arquivo) throws Exception {
        editorDeClasses = diagramas.getClassDiagramEditor();
        IDiagram d = editorDeClasses.createClassDiagram(dono, nome);
        editorDeClasses.setDiagram(d);
        CRIADOS.put(d, arquivo);
        emCasoDeUso = false;
        NOS.clear();
    }

    static void diagramaDeCasos(INamedElement dono, String nome, String arquivo) throws Exception {
        editorDeCasos = diagramas.getUseCaseDiagramEditor();
        IDiagram d = editorDeCasos.createUseCaseDiagram(dono, nome);
        editorDeCasos.setDiagram(d);
        CRIADOS.put(d, arquivo);
        emCasoDeUso = true;
        NOS.clear();
    }

    static void no(String nome, double x, double yNo) throws Exception {
        Point2D p = new Point2D.Double(x, yNo);
        INodePresentation no = emCasoDeUso
                ? editorDeCasos.createNodePresentation(c(nome), p)
                : editorDeClasses.createNodePresentation(c(nome), p);
        if (!emCasoDeUso && INTERFACES.contains(nome)) {
            try {
                no.setProperty("notation_type", "normal");
            } catch (Throwable erro) {
                aviso("notacao da interface " + nome);
            }
        }
        NOS.put(nome, no);
    }

    static double maisADireita(String... nomes) {
        double x = 0;
        for (String n : nomes) {
            x = Math.max(x, direita(n));
        }
        return x;
    }

    static double maisEmbaixo(String... nomes) {
        double yMax = 0;
        for (String n : nomes) {
            yMax = Math.max(yMax, base(n));
        }
        return yMax;
    }

    static double topo(String nome) {
        return NOS.get(nome).getLocation().getY();
    }

    static double esquerda(String nome) {
        return NOS.get(nome).getLocation().getX();
    }

    /** Varios nos em coluna; cada um logo abaixo do anterior (usa a altura real da caixa). */
    static void coluna(double x, double yInicio, double folga, String... nomes) throws Exception {
        double yAtual = yInicio;
        for (String nome : nomes) {
            no(nome, x, yAtual);
            yAtual += NOS.get(nome).getHeight() + folga;
        }
    }

    /** Varios nos em linha; cada um logo a direita do anterior (usa a largura real da caixa). */
    static void linha(double xInicio, double yLinha, double folga, String... nomes) throws Exception {
        double xAtual = xInicio;
        for (String nome : nomes) {
            no(nome, xAtual, yLinha);
            xAtual += NOS.get(nome).getWidth() + folga;
        }
    }

    static double base(String nome) {
        INodePresentation n = NOS.get(nome);
        return n.getLocation().getY() + n.getHeight();
    }

    static double direita(String nome) {
        INodePresentation n = NOS.get(nome);
        return n.getLocation().getX() + n.getWidth();
    }

    static void desenhar(IElement relacao, String origem, String destino) {
        INodePresentation de = NOS.get(origem);
        INodePresentation para = NOS.get(destino);
        if (de == null || para == null) {
            return;
        }
        try {
            if (emCasoDeUso) {
                editorDeCasos.createLinkPresentation(relacao, de, para);
            } else {
                editorDeClasses.createLinkPresentation(relacao, de, para);
            }
        } catch (Throwable erro) {
            aviso("linha " + origem + " -> " + destino + ": " + erro.getMessage());
        }
    }

    static void nota(String texto, double x, double yNota) {
        Object editor = emCasoDeUso ? editorDeCasos : editorDeClasses;
        if (!chamou(editor, "createNote", texto, new Point2D.Double(x, yNota))) {
            aviso("nota nao criada");
        }
    }

    // ================================================================== sequencia

    static void sequencia(INamedElement dono, String nome, String arquivo) throws Exception {
        editorDeSequencia = diagramas.getSequenceDiagramEditor();
        IDiagram d = editorDeSequencia.createSequenceDiagram(dono, nome);
        editorDeSequencia.setDiagram(d);
        CRIADOS.put(d, arquivo);
        NOS.clear();
        y = 110;
    }

    /** Linhas de vida lado a lado: pares apelido, classe. */
    static void linhasDeVida(double espaco, String... pares) throws Exception {
        double x = 20;
        for (int i = 0; i < pares.length; i += 2) {
            INodePresentation linha;
            try {
                linha = editorDeSequencia.createLifeline("", x);
            } catch (Throwable semNome) {
                linha = editorDeSequencia.createLifeline(pares[i + 1], x);
            }
            if (!chamou(linha.getModel(), "setBase", c(pares[i + 1]))) {
                aviso("base da linha de vida " + pares[i + 1]);
            }
            NOS.put(pares[i], linha);
            x += espaco;
        }
    }

    private static final Pattern CHAMADA = Pattern.compile("^([\\w.]+)\\(([^()]*)\\)$");

    /** "metodo(args)" vira chamada com argumentos; qualquer outro texto aparece sem os parenteses. */
    static ILinkPresentation msg(String de, String para, String texto) {
        y += 34;
        Matcher chamada = CHAMADA.matcher(texto);
        boolean ehChamada = chamada.matches();
        try {
            ILinkPresentation link = editorDeSequencia.createMessage(ehChamada ? chamada.group(1) : texto,
                    NOS.get(de), NOS.get(para), y);
            if (ehChamada) {
                chamou(link.getModel(), "setArgument", chamada.group(2));
            } else {
                link.setProperty("parameter_visibility", "false");
            }
            return link;
        } catch (Throwable erro) {
            aviso("mensagem '" + texto + "': " + erro.getMessage());
            return null;
        }
    }

    /** Resposta enviada ao navegador no fim do fluxo, como nota (o Astah poe a mensagem de retorno no topo). */
    static void fim(String texto) {
        y += 24;
        notaNaSequencia(texto, esquerda("U") + 10, y);
        y += 46;
    }

    static void resposta(ILinkPresentation chamada, String texto) {
        if (chamada != null) {
            try {
                editorDeSequencia.createReturnMessage(texto, chamada).setProperty("parameter_visibility", "false");
            } catch (Throwable erro) {
                aviso("resposta '" + texto + "': " + erro.getMessage());
            }
        }
        y += 34;
    }

    static double inicioDeFragmento() {
        y += 18;
        return y + 4;
    }

    /** Fecha um fragmento (opt, break...) aberto em inicioDeFragmento(), cobrindo de 'primeira' a 'ultima'. */
    static void fragmento(String operador, String guarda, String primeira, String ultima, double yInicio) {
        double yFim = y + 22;
        y += 30;
        try {
            double x0 = NOS.get(primeira).getLocation().getX() - 30;
            double x1 = NOS.get(ultima).getLocation().getX() + NOS.get(ultima).getWidth() + 30;
            Object no = chamarOuOk(editorDeSequencia, "createCombinedFragment", "", operador,
                    new Point2D.Double(x0, yInicio), x1 - x0, yFim - yInicio);
            if (!(no instanceof INodePresentation)) {
                aviso("fragmento " + operador + " nao criado");
                return;
            }
            Object ops = chamarOuOk(((INodePresentation) no).getModel(), "getInteractionOperands");
            if (!(ops instanceof Object[]) || ((Object[]) ops).length == 0
                    || !chamou(((Object[]) ops)[0], "setGuard", guarda)) {
                aviso("condicao do fragmento " + operador);
            }
        } catch (Throwable erro) {
            aviso("fragmento " + operador + ": " + erro.getMessage());
        }
    }

    static void notaNaSequencia(String texto, double x, double yNota) {
        if (!chamou(editorDeSequencia, "createNote", texto, new Point2D.Double(x, yNota))) {
            aviso("nota nao criada");
        }
    }

    // ================================================================== reflexao (metodos que variam entre versoes)

    static final Object OK = new Object();

    static boolean chamou(Object alvo, String metodo, Object... args) {
        return chamarOuOk(alvo, metodo, args) != null;
    }

    static Object chamarOuOk(Object alvo, String metodo, Object... args) {
        if (alvo == null) {
            return null;
        }
        for (Method m : alvo.getClass().getMethods()) {
            if (!m.getName().equals(metodo) || m.getParameterTypes().length != args.length) {
                continue;
            }
            try {
                m.setAccessible(true);
                Object r = m.invoke(alvo, args);
                return r == null ? OK : r;
            } catch (Throwable outraSobrecarga) {
                // tenta a proxima sobrecarga
            }
        }
        return null;
    }
}
