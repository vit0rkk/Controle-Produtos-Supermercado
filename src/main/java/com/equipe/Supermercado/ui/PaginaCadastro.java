package com.equipe.Supermercado.ui;

import com.equipe.Supermercado.exception.RegraDeNegocioException;
import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.service.ProdutoService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Página "Cadastrar produto": formulário e pré-visualização da etiqueta. */
public class PaginaCadastro {

    private static final String NOME_PADRAO = "Nome do produto";
    private static final String PRECO_PADRAO = "R$ 0,00";
    private static final String CODIGO_PADRAO = "0000000000000";

    private final ProdutoService produtoService;
    private final Node raiz;

    public PaginaCadastro(ProdutoService produtoService) {
        this.produtoService = produtoService;
        this.raiz = construir();
    }

    public Node getRaiz() {
        return raiz;
    }

    private Node construir() {
        TextField campoCodigo = Ui.campo("Código de barras");
        TextField campoNome = Ui.campo("Nome do produto");
        TextField campoPreco = Ui.campo("Preço (ex.: 12,50)");
        TextField campoEstoque = Ui.campo("Estoque inicial");

        Label mensagem = Ui.rotulo("", "mensagem");
        mensagem.setVisible(false);

        Button botaoSalvar = new Button("Cadastrar produto");
        botaoSalvar.getStyleClass().add("botao");

        // Etiqueta que mostra, em tempo real, como o produto ficará
        Label etiquetaNome = Ui.rotulo(NOME_PADRAO, "et-nome");
        Label etiquetaPreco = Ui.rotulo(PRECO_PADRAO, "et-preco");
        Label etiquetaCodigo = Ui.rotulo(CODIGO_PADRAO, "suave");

        Runnable atualizarEtiqueta = () -> {
            etiquetaNome.setText(campoNome.getText().isBlank() ? NOME_PADRAO : campoNome.getText());
            etiquetaCodigo.setText(campoCodigo.getText().isBlank() ? CODIGO_PADRAO : campoCodigo.getText());
            try {
                etiquetaPreco.setText(Ui.formatarMoeda(Ui.lerPreco(campoPreco.getText())));
            } catch (NumberFormatException erro) {
                etiquetaPreco.setText(PRECO_PADRAO);
            }
        };
        for (TextField campo : new TextField[] { campoCodigo, campoNome, campoPreco }) {
            campo.textProperty().addListener((obs, antigo, novo) -> atualizarEtiqueta.run());
        }

        botaoSalvar.setOnAction(evento -> {
            Produto produto = new Produto();
            produto.setCodigoBarras(campoCodigo.getText().trim());
            produto.setNome(campoNome.getText().trim());
            try {
                if (!campoPreco.getText().isBlank()) {
                    produto.setPreco(Ui.lerPreco(campoPreco.getText()));
                }
                if (!campoEstoque.getText().isBlank()) {
                    produto.setQuantidadeEstoque(Integer.parseInt(campoEstoque.getText().trim()));
                }
                Produto salvo = produtoService.cadastrarProduto(produto);
                Ui.mostrarMensagem(mensagem, "Produto cadastrado: " + salvo.getNome(), true);
                campoCodigo.clear();
                campoNome.clear();
                campoPreco.clear();
                campoEstoque.clear();
            } catch (NumberFormatException erro) {
                Ui.mostrarMensagem(mensagem, "Preço ou estoque inválido!", false);
            } catch (RegraDeNegocioException erro) {
                Ui.mostrarMensagem(mensagem, erro.getMessage(), false);
            } catch (Exception erro) {
                Ui.mostrarMensagem(mensagem, "Erro inesperado: " + erro.getMessage(), false);
            }
        });

        VBox formulario = new VBox(12,
                Ui.rotulo("Código de barras", "rotulo"), campoCodigo,
                Ui.rotulo("Nome do produto", "rotulo"), campoNome,
                Ui.rotulo("Preço (R$)", "rotulo"), campoPreco,
                Ui.rotulo("Estoque inicial", "rotulo"), campoEstoque,
                botaoSalvar, mensagem);
        formulario.getStyleClass().add("cartao");
        formulario.setPrefWidth(480);

        VBox etiqueta = new VBox(8, etiquetaNome, etiquetaPreco, etiquetaCodigo);
        etiqueta.getStyleClass().add("etiqueta");
        etiqueta.setRotate(-1.5);

        VBox painelEtiqueta = new VBox(18, Ui.rotulo("Etiqueta do produto", "nome"), etiqueta);
        painelEtiqueta.getStyleClass().add("cartao");
        painelEtiqueta.setPrefWidth(320);

        HBox pagina = new HBox(24, formulario, painelEtiqueta);
        pagina.setAlignment(Pos.TOP_LEFT);
        return pagina;
    }
}
