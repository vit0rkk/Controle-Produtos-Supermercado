package com.equipe.Supermercado.ui;

import com.equipe.Supermercado.exception.RegraDeNegocioException;
import com.equipe.Supermercado.model.Produto;
import com.equipe.Supermercado.service.EstoqueService;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Página "Repor estoque": adiciona unidades a um produto já cadastrado. */
public class PaginaReposicao {

    private final EstoqueService estoqueService;
    private final ObservableList<Produto> produtos;
    private final Runnable aoEntradaRegistrada;

    private final TextField campoCodigo = Ui.campo("Código de barras");
    private final TextField campoQuantidade = Ui.campo("Quantidade a adicionar");
    private final Label previa = Ui.rotulo("", "previa");

    private final Node raiz;

    /**
     * @param produtos            lista compartilhada, usada na prévia da reposição
     * @param aoEntradaRegistrada chamado após uma reposição concluída (para recarregar os dados)
     */
    public PaginaReposicao(EstoqueService estoqueService, ObservableList<Produto> produtos,
            Runnable aoEntradaRegistrada) {
        this.estoqueService = estoqueService;
        this.produtos = produtos;
        this.aoEntradaRegistrada = aoEntradaRegistrada;
        this.raiz = construir();
    }

    public Node getRaiz() {
        return raiz;
    }

    /** Preenche o formulário (usado pelo botão "Repor" da tabela de produtos). */
    public void preencher(String codigoBarras, int quantidade) {
        campoCodigo.setText(codigoBarras);
        campoQuantidade.setText(String.valueOf(quantidade));
    }

    /** Atualiza o resumo (nome, estoque atual e estoque após a entrada) do produto digitado. */
    public void atualizarPrevia() {
        previa.setVisible(!campoCodigo.getText().isBlank());

        String codigo = campoCodigo.getText().trim();
        Produto produto = produtos.stream()
                .filter(p -> p.getCodigoBarras().equals(codigo))
                .findFirst()
                .orElse(null);

        if (produto == null) {
            previa.setText("Produto não encontrado na lista.");
            return;
        }

        String texto = produto.getNome()
                + "\nPreço: " + Ui.formatarMoeda(produto.getPreco())
                + "   |   Estoque atual: " + produto.estoqueOuZero();
        try {
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
            if (quantidade > 0) {
                long novoEstoque = (long) produto.estoqueOuZero() + quantidade;
                texto += "\nEstoque após a entrada: " + novoEstoque;
            }
        } catch (NumberFormatException erro) {
            // quantidade ainda não é um número: mostra a prévia sem o novo estoque
        }
        previa.setText(texto);
    }

    private Node construir() {
        campoQuantidade.setText("1");
        campoCodigo.textProperty().addListener((obs, antigo, novo) -> atualizarPrevia());
        campoQuantidade.textProperty().addListener((obs, antigo, novo) -> atualizarPrevia());
        previa.setVisible(false);

        Label mensagem = Ui.rotulo("", "mensagem");
        mensagem.setVisible(false);

        Button botaoRepor = new Button("Registrar entrada");
        botaoRepor.getStyleClass().add("botao");
        botaoRepor.setOnAction(evento -> {
            try {
                Produto produto = estoqueService.processarEntrada(
                        campoCodigo.getText().trim(),
                        Integer.parseInt(campoQuantidade.getText().trim()));
                Ui.mostrarMensagem(mensagem,
                        "Entrada registrada! Novo estoque de " + produto.getNome() + ": "
                                + produto.getQuantidadeEstoque(),
                        true);
                campoCodigo.clear();
                campoQuantidade.setText("1");
                aoEntradaRegistrada.run();
            } catch (NumberFormatException erro) {
                Ui.mostrarMensagem(mensagem, "Quantidade inválida!", false);
            } catch (RegraDeNegocioException erro) {
                Ui.mostrarMensagem(mensagem, erro.getMessage(), false);
            } catch (Exception erro) {
                Ui.mostrarMensagem(mensagem, "Erro inesperado: " + erro.getMessage(), false);
            }
        });

        VBox formulario = new VBox(12,
                Ui.rotulo("Código de barras", "rotulo"), campoCodigo,
                Ui.rotulo("Quantidade a adicionar", "rotulo"), campoQuantidade,
                previa, botaoRepor, mensagem);
        formulario.getStyleClass().add("cartao");
        formulario.setMaxWidth(520);

        HBox pagina = new HBox(formulario);
        pagina.setAlignment(Pos.TOP_LEFT);
        return pagina;
    }
}
