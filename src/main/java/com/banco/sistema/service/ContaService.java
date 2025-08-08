package com.banco.sistema.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banco.sistema.model.Conta;
import com.banco.sistema.repository.ContaRepository;
import com.banco.sistema.util.StringUtil;
import com.banco.sistema.util.Util;

/**
 * Serviço responsável por regras de negócio relacionadas à Conta bancária.
 * 
 * Essa classe contém métodos para criar contas, realizar transferências,
 * operações de crédito e débito, com controle transacional e validações.
 * 
 * Todas as operações são protegidas por controle transacional (@Transactional),
 * e utilizam concorrência otimista via campo @Version na entidade.
 * @author Lucas Mattos
 */
@Service
public class ContaService {
	
	@Autowired
	private ContaRepository contaRepository;
	
    /**
     * Busca uma conta pelo CPF com bloqueio pessimista para atualização.
     * 
     * @param cpf CPF do titular da conta
     * @return Optional contendo a conta, se encontrada
     */
    @Transactional
    public Optional<Conta> findByCpfForUpdate(String cpf) {
        return contaRepository.findByCpf  (cpf);
    }
    
	/**
	 * Cria uma nova conta no sistema após validar CPF.
	 * 
	 * @param nome Nome do titular da conta
	 * @param cpf CPF do titular (pode conter máscara)
	 * @return Conta criada e persistida no banco
	 * @throws IllegalArgumentException se o CPF for inválido ou já cadastrado
	 * @author Lucas Mattos
	 */
	@Transactional
	public Conta criarConta(String nome,String cpf ) {
		String cpfNumerico = StringUtil.filterOnlyNumber(cpf);
		
        if (!Util.validarCPF(cpfNumerico)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        
        boolean cpfJaExiste = contaRepository.existsByCpf(cpfNumerico);
        
        if(cpfJaExiste) {
        	throw new IllegalArgumentException("CPF Inválido");
        }
		
		Conta conta = new Conta(nome,cpf);
		return contaRepository.save(conta);	
	}
	
    /**
     * Busca uma conta por ID ou lança exceção se não for encontrada.
     *
     * @param id ID da conta
     * @return Conta encontrada
     * @throws IllegalArgumentException se conta não existir
     * @author Lucas Mattos
     */
	public Conta buscarConta (Long id) {
		
		return contaRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("Conta não encotrada!"));
	}
	
	/**
	 * Retorna todas as contas cadastradas no sistema.
	 * @return lista de todas as contas registradas
	 * @author Lucas Mattos
	 */
	public List<Conta> getAll() {
	    return contaRepository.findAll();
	}
	
	/**
	 * Salva ou atualiza uma conta, validando o CPF e evitando duplicidade.
	 * 
	 * @param conta Objeto Conta a ser salvo ou atualizado
	 * @return Conta salva ou atualizada
	 * @throws IllegalArgumentException se o CPF for inválido ou já cadastrado em outra conta
	 * @author Lucas Mattos
	 */
	@Transactional
	public Conta salvarConta(Conta conta) {
	    String cpfNumerico = StringUtil.filterOnlyNumber(conta.getCpf());
	    
	    if (!Util.validarCPF(cpfNumerico)) {
	        throw new IllegalArgumentException("CPF inválido.");
	    }
	    
	    boolean cpfDuplicado = contaRepository.findAll().stream()
	        .anyMatch(c -> c.getCpf().equals(cpfNumerico) && !c.getId().equals(conta.getId()));
	    
	    if (cpfDuplicado) {
	        throw new IllegalArgumentException("CPF já cadastrado para outra conta.");
	    }
	    
	    conta.setCpf(cpfNumerico);
	    
	    if (conta.getId() == null) {
	        return contaRepository.save(conta);
	    } else {
	        Conta existente = buscarConta(conta.getId());
	        existente.setNome(conta.getNome());
	        existente.setCpf(conta.getCpf());
	        existente.setSaldo(conta.getSaldo());
	        return contaRepository.save(existente);
	    }
	}

	/**
	 * Remove uma conta do sistema pelo seu ID.
	 * 
	 * @param id ID da conta a ser excluída
	 * @throws IllegalArgumentException se a conta não existir
	 * @author Lucas Mattos
	 */
	@Transactional
	public void excluirConta(Long id) {
	    Conta conta = buscarConta(id);
	    contaRepository.delete(conta);
	}
	
	/**
	 * Busca uma conta pelo CPF.
	 * 
	 * @param cpf CPF do titular da conta
	 * @return Conta encontrada
	 * @throws IllegalArgumentException se o CPF não for encontrado
	 * @author Lucas Mattos
	 */
	@Transactional
	public Conta buscarPorCpf(String cpf) {
	    return contaRepository.findByCpf  (cpf)
	        .orElseThrow(() -> new IllegalArgumentException("CPF não encontrado"));
	}
	
	/**
	 * Realiza saque de um valor na conta associada ao CPF.
	 * 
	 * @param cpf CPF do titular da conta
	 * @param valor Valor a ser sacado (deve ser positivo)
	 * @throws IllegalArgumentException se o valor for inválido, conta não encontrada ou saldo insuficiente
	 * @author Lucas Mattos
	 */
	@Transactional
	public void sacar(String cpf, BigDecimal valor) {
	    if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new IllegalArgumentException("Valor inválido.");
	    }

	    Conta conta = contaRepository.findByCpf  (cpf)
	                  .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada para saque"));

	    if (conta.getSaldo().compareTo(valor) < 0) {
	        throw new IllegalArgumentException("Saldo insuficiente.");
	    }

	    conta.setSaldo(conta.getSaldo().subtract(valor));
	    contaRepository.save(conta);
	}

	/**
	 * Realiza depósito de um valor na conta associada ao CPF.
	 * 
	 * @param cpf CPF do titular da conta
	 * @param valor Valor a ser depositado (deve ser positivo)
	 * @throws IllegalArgumentException se o valor for inválido ou conta não encontrada
	 * @author Lucas Mattos
	 */
	@Transactional
	public void depositar(String cpf, BigDecimal valor) {
	    if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new IllegalArgumentException("Valor inválido.");
	    }

	    Conta conta = contaRepository.findByCpf  (cpf)
	                  .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada para depósito"));

	    conta.setSaldo(conta.getSaldo().add(valor));
	    contaRepository.save(conta);
	}

	/**
	 * Realiza transferência de valor entre duas contas.
	 * 
	 * @param cpfOrigem CPF da conta de origem
	 * @param cpfDestino CPF da conta destino
	 * @param valor Valor a ser transferido (deve ser positivo)
	 * @throws IllegalArgumentException se valores forem inválidos, contas não encontradas ou saldo insuficiente na conta origem
	 * @author Lucas Mattos
	 */
	@Transactional
	public void transferir(String cpfOrigem, String cpfDestino, BigDecimal valor) {
	    if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
	        throw new IllegalArgumentException("Valor inválido.");
	    }

	    if (cpfOrigem.equals(cpfDestino)) {
	        throw new IllegalArgumentException("Não é possível transferir para a mesma conta.");
	    }

	    String primeiroCpf = cpfOrigem.compareTo(cpfDestino) < 0 ? cpfOrigem : cpfDestino;
	    String segundoCpf = cpfOrigem.compareTo(cpfDestino) < 0 ? cpfDestino : cpfOrigem;

	    Conta conta1 = contaRepository.findByCpf(primeiroCpf)
	        .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada: " + primeiroCpf));

	    Conta conta2 = contaRepository.findByCpf(segundoCpf)
	        .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada: " + segundoCpf));

	    Conta contaOrigem = cpfOrigem.equals(primeiroCpf) ? conta1 : conta2;
	    Conta contaDestino = cpfDestino.equals(primeiroCpf) ? conta1 : conta2;

	    if (contaOrigem.getSaldo().compareTo(valor) < 0) {
	        throw new IllegalArgumentException("Saldo insuficiente.");
	    }

	    contaOrigem.setSaldo(contaOrigem.getSaldo().subtract(valor));
	    contaDestino.setSaldo(contaDestino.getSaldo().add(valor));

	    contaRepository.save(contaOrigem);
	    contaRepository.save(contaDestino);
	}



}
