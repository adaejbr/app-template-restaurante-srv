package com.app.restaurante.srv.application.infra.repository;

import com.app.restaurante.srv.application.core.entity.Cidade;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CidadeRepository extends JpaRepository<Cidade, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Cidade c where c.id = :id")
    Optional<Cidade> findByIdForUpdate(@Param("id") Integer id);
}
