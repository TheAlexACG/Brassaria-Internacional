package com.brassaria.internacional.Repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brassaria.internacional.Model.Produto;

//Observe que não precisamos escrever um comando SQL para listar os produtos.
//Isso acontece porque JpaRepository já disponibiliza métodos como findAll(), findById(), save() e deleteById().
public interface ProdutoRepositorio extends JpaRepository<Produto, Long> {

}