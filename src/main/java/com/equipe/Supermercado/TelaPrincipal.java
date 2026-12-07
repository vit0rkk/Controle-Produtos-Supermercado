package com.equipe.Supermercado;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.service.EstoqueService;
import com.equipe.Supermercado.service.ProdutoService;
import com.equipe.Supermercado.ui.PaginaCadastro;
import com.equipe.Supermercado.ui.PaginaCaixa;
import com.equipe.Supermercado.ui.PaginaProdutos;
import com.equipe.Supermercado.ui.PaginaReposicao;
import com.equipe.Supermercado.ui.Ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Janela principal (JavaFX): menu lateral e as páginas Produtos, Cadastrar, Repor estoque e Frente de caixa.
 * Usa os services do Spring, iniciado sem servidor web.
 */
public class TelaPrincipal extends Application {

    private static final int PAGINA_PRODUTOS = 0;
    private static final int PAGINA_CADASTRO = 1;
    private static final int PAGINA_REPOSICAO = 2;
    private static final int PAGINA_CAIXA = 3;

    private static final String[] NOMES_MENU = { "Produtos", "Cadastrar", "Repor estoque", "Frente de caixa" };
    private static final String[] TITULOS = { "Produtos em estoque", "Cadastrar produto", "Repor estoque",
            "Frente de caixa" };

    private ConfigurableApplicationContext contexto;
    private ProdutoService produtoService;
    private EstoqueService estoqueService;

    /** Produtos carregados do banco, compartilhados entre as páginas. */
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();

    private final Label titulo = Ui.rotulo("", "titulo");
    private final StackPane paginas = new StackPane();
    private final ToggleGroup menu = new ToggleGroup();

    private PaginaProdutos paginaProdutos;
    private PaginaCadastro paginaCadastro;
    private PaginaReposicao paginaReposicao;
    private PaginaCaixa paginaCaixa;

    @Override
    public void init() {
        contexto = new SpringApplicationBuilder(SupermercadoApplication.class)
                .web(WebApplicationType.NONE)
                .headless(false)
                .run();
        produtoService = contexto.getBean(ProdutoService.class);
        estoqueService = contexto.getBean(EstoqueService.class);
    }

    @Override
    public void stop() {
        if (contexto != null) {
            contexto.close();
        }
    }

    @Override
    public void start(Stage palco) {
        paginaProdutos = new PaginaProdutos(produtos,
                produto -> {
                    paginaCaixa.preencher(produto.getCodigoBarras(), 1);
                    mostrarPagina(PAGINA_CAIXA);
                },
                produto -> {
                    paginaReposicao.preencher(produto.getCodigoBarras(), 1);
                    mostrarPagina(PAGINA_REPOSICAO);
                });
        paginaCadastro = new PaginaCadastro(produtoService);
        paginaReposicao = new PaginaReposicao(estoqueService, produtos, this::recarregar);
        paginaCaixa = new PaginaCaixa(estoqueService, produtos, this::recarregar);

        paginas.getChildren().addAll(
                paginaProdutos.getRaiz(), paginaCadastro.getRaiz(),
                paginaReposicao.getRaiz(), paginaCaixa.getRaiz());

        VBox lateral = new VBox(6, Ui.rotulo("Supermercado", "marca"));
        lateral.getStyleClass().add("lateral");
        for (int i = 0; i < NOMES_MENU.length; i++) {
            int indicePagina = i;
            ToggleButton botao = new ToggleButton(NOMES_MENU[i]);
            botao.getStyleClass().add("menu-item");
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setToggleGroup(menu);
            botao.setOnAction(evento -> mostrarPagina(indicePagina));
            lateral.getChildren().add(botao);
        }

        BorderPane raiz = new BorderPane(paginas);
        raiz.setLeft(lateral);
        raiz.setTop(titulo);
        raiz.getStyleClass().add("app");
        paginas.setPadding(new Insets(10, 28, 28, 28));
        BorderPane.setMargin(titulo, new Insets(26, 28, 6, 28));

        Scene cena = new Scene(raiz, 1100, 700);
        cena.getStylesheets().add(getClass().getResource("/estilo.css").toExternalForm());
        palco.setTitle("Controle de produtos | Supermercado");
        palco.setMinWidth(900);
        palco.setMinHeight(600);
        palco.setScene(cena);
        palco.show();
        mostrarPagina(PAGINA_PRODUTOS);
    }

    /** Exibe apenas a página escolhida e recarrega os dados (exceto no cadastro). */
    private void mostrarPagina(int indice) {
        titulo.setText(TITULOS[indice]);
        for (int i = 0; i < paginas.getChildren().size(); i++) {
            paginas.getChildren().get(i).setVisible(i == indice);
            paginas.getChildren().get(i).setManaged(i == indice);
        }
        menu.getToggles().get(indice).setSelected(true);
        if (indice != PAGINA_CADASTRO) {
            recarregar();
        }
    }

    /** Busca os produtos no banco e atualiza indicadores e prévia da venda. */
    private void recarregar() {
        produtos.setAll(produtoService.listarProdutos());
        paginaProdutos.atualizarIndicadores();
        paginaReposicao.atualizarPrevia();
        paginaCaixa.atualizarPrevia();
    }
}
