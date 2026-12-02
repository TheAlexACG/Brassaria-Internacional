
package com.brassaria.internacional.Model;

import java.time.LocalDate;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nome")
    private String nome;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_termino")
    private LocalDate dataTermino;

    @Column(name = "recorrencia_anual")
    private Boolean recorrenciaAnual;
    
    @Column(name = "desconto_percentual")
    private BigDecimal descontoPercentual;

    @Column(name = "promocao_geral")
    private Boolean promocaoGeral;

    public Evento() {
    }

    public void setNome(String nome) { 
    	this.nome = nome; 
    }
    
    public void setDescricao(String descricao) { 
    	this.descricao = descricao; 
    }
    
    public void setDataInicio(java.time.LocalDate data) { 
    	this.dataInicio = data; 
    }
    
    public void setDataTermino(java.time.LocalDate data) { 
    	this.dataTermino = data; 
    }
    
    public void setRecorrenciaAnual(Boolean valor) { 
    	this.recorrenciaAnual = valor; 
    }
    
    public void setDescontoPercentual(BigDecimal descontoPercentual) {
        this.descontoPercentual = descontoPercentual;
    }

    public void setPromocaoGeral(Boolean promocaoGeral) {
        this.promocaoGeral = promocaoGeral;
    }
    
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataTermino() {
        return dataTermino;
    }

    public Boolean getRecorrenciaAnual() {
        return recorrenciaAnual;
    }
    
    // Métodos de acesso
    public java.math.BigDecimal getDescontoPercentual() { 
    	return descontoPercentual; 
    }
    
    public Boolean getPromocaoGeral() { 
    	return promocaoGeral; 
    }
}
