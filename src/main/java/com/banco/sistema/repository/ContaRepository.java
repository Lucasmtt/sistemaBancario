package com.banco.sistema.repository;

import java.util.Optional;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.banco.sistema.model.Conta;

@Repository
public interface ContaRepository extends JpaRepository<Conta, Long> {
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT c FROM Conta c WHERE c.cpf = :cpf")
	Optional<Conta> findByCpf (@Param("cpf") String cpf);

	boolean existsByCpf(String cpf);
}
