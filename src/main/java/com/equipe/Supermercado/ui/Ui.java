package com.equipe.Supermercado.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Métodos utilitários compartilhados pelas telas JavaFX. */
public final class Ui {

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private Ui() {
    }

    /** Cria um rótulo com quebra de linha e as classes de estilo (CSS) informadas. */
    public static Label rotulo(String texto, String... classesCss) {
        Label rotulo = new Label(texto);
        for (String classe : classesCss) {
            if (!classe.isEmpty()) {
                rotulo.getStyleClass().add(classe);
            }
        }
        rotulo.setWrapText(true);
        return rotulo;
    }

    public static TextField campo(String dica) {
        TextField campo = new TextField();
        campo.setPromptText(dica);
        return campo;
    }

    /** Exibe uma mensagem de sucesso (verde) ou de erro (vermelha) em um rótulo. */
    public static void mostrarMensagem(Label rotulo, String texto, boolean sucesso) {
        rotulo.setText(texto);
        rotulo.getStyleClass().removeAll("sucesso", "erro");
        rotulo.getStyleClass().add(sucesso ? "sucesso" : "erro");
        rotulo.setVisible(true);
    }

    public static String formatarMoeda(BigDecimal valor) {
        return MOEDA.format(valor);
    }

    /**
     * Converte um texto digitado em BigDecimal, aceitando o formato brasileiro.
     * Exemplos: "12,50" -> 12.50 e "1.234,50" -> 1234.50.
     *
     * @throws NumberFormatException se o texto não for um número válido
     */
    public static BigDecimal lerPreco(String texto) {
        String numero = texto.trim();
        if (numero.contains(",")) {
            numero = numero.replace(".", "").replace(',', '.');
        }
        return new BigDecimal(numero);
    }
}
