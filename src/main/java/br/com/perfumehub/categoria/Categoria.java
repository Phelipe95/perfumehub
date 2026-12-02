package br.com.perfumehub.categoria;

import jakarta.persistence.*;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Único sem diferenciar maiúsculas e minúsculas
     * (índice {@code uk_categoria_nome} sobre {@code lower(nome)}).
     */
    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "descricao", length = 255)
    private String descricao;

    protected Categoria() {}

    public Categoria(String nome, String descricao) {
        definirDados(nome, descricao);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void atualizar(String nome, String descricao) {
        definirDados(nome, descricao);
    }

    /**
     * Remove espaços nas extremidades do nome. Usado também pelo serviço
     * para checar duplicidade com o mesmo critério da entidade.
     */
    static String normalizarNome(String nome) {
        return nome == null ? null : nome.strip();
    }

    private void definirDados(String nome, String descricao) {
        String nomeNormalizado = normalizarNome(nome);
        String descricaoNormalizada = descricao == null || descricao.isBlank()
                ? null
                : descricao.strip();

        if (nomeNormalizado == null || nomeNormalizado.isEmpty()) {
            throw new IllegalArgumentException(
                    "O nome da categoria é obrigatório."
            );
        }

        if (nomeNormalizado.length() > 100) {
            throw new IllegalArgumentException(
                    "O nome da categoria deve ter no máximo 100 caracteres."
            );
        }

        if (descricaoNormalizada != null && descricaoNormalizada.length() > 255) {
            throw new IllegalArgumentException(
                    "A descrição da categoria deve ter no máximo 255 caracteres."
            );
        }

        this.nome = nomeNormalizado;
        this.descricao = descricaoNormalizada;
    }
}
