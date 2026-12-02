package com.app.restaurante.srv.application.infra.repository;

import com.app.restaurante.srv.application.core.entity.Endereco;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnderecoRepository extends JpaRepository<Endereco, Integer> {

    Optional<Endereco> findFirstByCidadeIdAndLogradouroIgnoreCaseAndNumeroIgnoreCaseOrderByIdAsc(
            Integer idCidade, String logradouro, String numero);
}
