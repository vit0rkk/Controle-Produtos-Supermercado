package br.com.estoque.storage;

import br.com.estoque.model.Produto;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Persistencia local em CSV UTF-8. Grava primeiro um arquivo temporario. */
public final class ProdutoRepository {
    private static final String CABECALHO = "codigo;nome;categoria;preco;quantidade;estoque_minimo";
    private final Path arquivo;

    public ProdutoRepository(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath().normalize();
    }

    public Path getArquivo() { return arquivo; }

    public List<Produto> carregar() throws IOException {
        List<Produto> resultado = new ArrayList<>();
        if (!Files.exists(arquivo)) return resultado;
        Set<String> codigos = new HashSet<>();
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = leitor.readLine();
            if (linha == null || !CABECALHO.equals(linha)) {
                throw new IOException("Cabeçalho do arquivo de produtos inválido.");
            }
            int numeroLinha = 1;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.isEmpty()) continue;
                try {
                    List<String> colunas = lerLinhaCsv(linha);
                    if (colunas.size() != 6) throw new IllegalArgumentException("Número de colunas incorreto");
                    Produto p = new Produto(colunas.get(0), colunas.get(1), colunas.get(2),
                            new BigDecimal(colunas.get(3)), Integer.parseInt(colunas.get(4)),
                            Integer.parseInt(colunas.get(5)));
                    if (!codigos.add(p.getCodigo())) throw new IllegalArgumentException("Código repetido: " + p.getCodigo());
                    resultado.add(p);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Erro na linha " + numeroLinha + " do arquivo: " + ex.getMessage(), ex);
                }
            }
        }
        return resultado;
    }

    public void salvar(List<Produto> produtos) throws IOException {
        Path pasta = arquivo.getParent();
        Files.createDirectories(pasta);
        Path temporario = Files.createTempFile(pasta, "produtos-", ".tmp");
        try {
            try (BufferedWriter escritor = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                escritor.write(CABECALHO);
                escritor.newLine();
                for (Produto p : produtos) {
                    escritor.write(csv(p.getCodigo()) + ";" + csv(p.getNome()) + ";" +
                            csv(p.getCategoria()) + ";" + p.getPreco().toPlainString() + ";" +
                            p.getQuantidade() + ";" + p.getEstoqueMinimo());
                    escritor.newLine();
                }
            }
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    private static String csv(String valor) {
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    /** CSV de linha unica com delimitador ponto-e-virgula e aspas duplicadas. */
    private static List<String> lerLinhaCsv(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '"') {
                if (entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    atual.append('"');
                    i++;
                } else {
                    entreAspas = !entreAspas;
                }
            } else if (c == ';' && !entreAspas) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        if (entreAspas) throw new IllegalArgumentException("Aspas não fechadas");
        campos.add(atual.toString());
        return campos;
    }
}
