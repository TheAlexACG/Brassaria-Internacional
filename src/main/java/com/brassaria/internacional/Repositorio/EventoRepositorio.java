
package com.brassaria.internacional.Repositorio;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brassaria.internacional.Model.Evento;

public interface EventoRepositorio
        extends JpaRepository<Evento, Integer> {

}
