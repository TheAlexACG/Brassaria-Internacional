package com.brassaria.internacional.Model;

import java.math.BigDecimal;
import jakarta.persistence.*;

//@Entity indica que essa classe representa uma entidade persistente no banco de dados.
@Entity
//@Table(name = "produtos") determina o nome da tabela correspondente no MySQL.
@Table(name = "produtos")
public class Produto {

	//@Id identifica o atributo que será a chave primária.
    @Id
    //@GeneratedValue permite que o banco gere automaticamente o identificador.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //@Column = Essa anotação realiza o mapeamento entre o atributo Java e o nome real da coluna no banco de dados.
    @Column(name = "cod")
    private Long id;

    //Os atributos private são um exemplo de encapsulamento, um dos fundamentos da POO.
    private String nome;
    private String categoria;
    private BigDecimal preco;
    private Integer estoque;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id")
    private Evento evento;
    
    public Produto() {
    }

    //Os métodos get e set permitem acessar ou modificar esses atributos de maneira controlada.
    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    //Utilizamos BigDecimal no preço porque ele é mais adequado para valores monetários do que float ou double.
    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }
    
    public void setEvento(Evento evento) {
    	this.evento = evento;
	}

    public Evento getEvento() {
        return evento;
    }
}