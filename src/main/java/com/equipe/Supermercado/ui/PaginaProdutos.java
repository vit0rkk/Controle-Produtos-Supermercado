package com.equipe.Supermercado.ui;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Function;

import com.equipe.Supermercado.model.Produto;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Página "Produtos em estoque": indicadores, busca e tabela ordenável. */
public class PaginaProdutos {

    /** Até esta quantidade o estoque é considerado "baixo". */
    private static final int ESTOQUE_BAIXO = 5;

    private final ObservableList<Produto> produtos;
    private final Consumer<Produto> aoVender;
    private final Consumer<Produto> aoRepor;

    private final Label indicadorValor = Ui.rotulo("–", "ind-num");
    private final Label indicadorTotal = Ui.rotulo("–", "ind-num");
    private final Label indicadorBaixo = Ui.rotulo("–", "ind-num");
    private final Label indicadorZerado = Ui.rotulo("–", "ind-num");

    private final Node raiz;

    /**
     * @param produtos lista compartilhada com as outras páginas
     * @param aoVender chamado quando o usuário clica em "Vender" na linha de um produto
     * @param aoRepor  chamado quando o usuário clica em "Repor" na linha de um produto
     */
    public PaginaProdutos(ObservableList<Produto> produtos, Consumer<Produto> aoVender,
            Consumer<Produto> aoRepor) {
        this.produtos = produtos;
        this.aoVender = aoVender;
        this.aoRepor = aoRepor;
        this.raiz = construir();
    }

    public Node getRaiz() {
        return raiz;
    }

    /** Recalcula os quatro indicadores a partir da lista atual de produtos. */
    public void atualizarIndicadores() {
        long zerados = produtos.stream().filter(p -> p.estoqueOuZero() <= 0).count();
        long baixos = produtos.stream()
                .filter(p -> p.estoqueOuZero() > 0 && p.estoqueOuZero() <= ESTOQUE_BAIXO).count();
        BigDecimal valorTotal = produtos.stream()
                .map(Produto::valorEmEstoque)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        indicadorTotal.setText(String.valueOf(produtos.size()));
        indicadorZerado.setText(String.valueOf(zerados));
        indicadorBaixo.setText(String.valueOf(baixos));
        indicadorValor.setText(Ui.formatarMoeda(valorTotal));
    }

    private Node construir() {
        FlowPane indicadores = new FlowPane(14, 14,
                criarCartaoIndicador("Valor em estoque", indicadorValor, "ind-valor"),
                criarCartaoIndicador("Produtos", indicadorTotal, ""),
                criarCartaoIndicador("Estoque baixo", indicadorBaixo, "ind-baixo"),
                criarCartaoIndicador("Zerados", indicadorZerado, "ind-zero"));

        TextField campoBusca = Ui.campo("Buscar por nome ou código");
        campoBusca.setPrefWidth(300);

        FilteredList<Produto> filtrada = new FilteredList<>(produtos);
        campoBusca.textProperty().addListener((obs, antigo, novo) -> filtrada.setPredicate(
                produto -> (produto.getNome() + " " + produto.getCodigoBarras())
                        .toLowerCase().contains(novo.toLowerCase())));

        SortedList<Produto> ordenada = new SortedList<>(filtrada);
        TableView<Produto> tabela = new TableView<>(ordenada);
        ordenada.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(Ui.rotulo("Nenhum produto encontrado.", "suave"));
        tabela.getColumns().add(criarColunaProduto());
        tabela.getColumns().add(criarColunaPreco());
        tabela.getColumns().add(criarColunaEstoque());
        tabela.getColumns().add(criarColunaValorEmEstoque());
        tabela.getColumns().add(criarColunaAcoes());
        VBox.setVgrow(tabela, Priority.ALWAYS);

        VBox painel = new VBox(12, campoBusca, tabela);
        painel.getStyleClass().add("cartao");
        VBox.setVgrow(painel, Priority.ALWAYS);

        return new VBox(18, indicadores, painel);
    }

    private Node criarCartaoIndicador(String titulo, Label numero, String classeCss) {
        VBox cartao = new VBox(6, Ui.rotulo(titulo, "ind-rot"), numero);
        cartao.getStyleClass().add("ind");
        if (!classeCss.isEmpty()) {
            cartao.getStyleClass().add(classeCss);
        }
        cartao.setPrefWidth(classeCss.equals("ind-valor") ? 280 : 170);
        return cartao;
    }

    // ---------- colunas da tabela ----------

    private TableColumn<Produto, Produto> criarColunaProduto() {
        return criarColuna("Produto",
                produto -> new VBox(1,
                        Ui.rotulo(produto.getNome(), "nome"),
                        Ui.rotulo(produto.getCodigoBarras(), "suave")),
                Comparator.comparing((Produto produto) -> produto.getNome().toLowerCase()));
    }

    private TableColumn<Produto, Produto> criarColunaPreco() {
        return criarColuna("Preço",
                produto -> Ui.rotulo(Ui.formatarMoeda(produto.getPreco()), "preco"),
                Comparator.comparing(Produto::getPreco));
    }

    private TableColumn<Produto, Produto> criarColunaEstoque() {
        return criarColuna("Estoque", produto -> {
            int quantidade = produto.estoqueOuZero();
            String situacao = quantidade <= 0 ? "zero" : quantidade <= ESTOQUE_BAIXO ? "baixo" : "ok";
            String texto = quantidade <= 0 ? "Zerado" : quantidade <= ESTOQUE_BAIXO ? "Baixo" : "Em estoque";
            HBox linha = new HBox(8,
                    Ui.rotulo(String.valueOf(quantidade), "nome"),
                    Ui.rotulo(texto, "selo", situacao));
            linha.setAlignment(Pos.CENTER_LEFT);
            return linha;
        }, Comparator.comparingInt(Produto::estoqueOuZero));
    }

    private TableColumn<Produto, Produto> criarColunaValorEmEstoque() {
        return criarColuna("Valor em estoque",
                produto -> Ui.rotulo(Ui.formatarMoeda(produto.valorEmEstoque()), ""),
                Comparator.comparing(Produto::valorEmEstoque));
    }

    private TableColumn<Produto, Produto> criarColunaAcoes() {
        return criarColuna("", produto -> {
            Button botaoRepor = new Button("Repor");
            botaoRepor.getStyleClass().addAll("botao", "secundario");
            botaoRepor.setOnAction(evento -> aoRepor.accept(produto));

            Button botaoVender = new Button("Vender");
            botaoVender.getStyleClass().addAll("botao", "secundario");
            botaoVender.setDisable(produto.estoqueOuZero() <= 0);
            botaoVender.setOnAction(evento -> aoVender.accept(produto));

            return new HBox(8, botaoRepor, botaoVender);
        }, null);
    }

    /** Cria uma coluna cuja célula é um componente gráfico montado a partir do produto da linha. */
    private TableColumn<Produto, Produto> criarColuna(String titulo, Function<Produto, Node> montarCelula,
            Comparator<Produto> ordem) {
        TableColumn<Produto, Produto> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(dados -> new ReadOnlyObjectWrapper<>(dados.getValue()));
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Produto produto, boolean vazio) {
                super.updateItem(produto, vazio);
                setGraphic(vazio || produto == null ? null : montarCelula.apply(produto));
            }
        });
        if (ordem == null) {
            coluna.setSortable(false);
        } else {
            coluna.setComparator(ordem);
        }
        return coluna;
    }
}
