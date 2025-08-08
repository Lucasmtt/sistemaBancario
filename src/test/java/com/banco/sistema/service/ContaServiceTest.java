package com.banco.sistema.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import com.banco.sistema.util.StringUtil;
import com.banco.sistema.util.Util;
import com.banco.sistema.model.Conta;
import com.banco.sistema.repository.ContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class ContaServiceTest {

    @Mock
    private ContaRepository contaRepository;

    @InjectMocks
    private ContaService contaService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testSacar_SaldoSuficiente() {
        String cpf = "123.456.789-01";
        BigDecimal valorSaque = new BigDecimal("100");
        Conta contaMock = new Conta("Lucas", cpf);
        contaMock.setSaldo(new BigDecimal("200"));

        when(contaRepository.findByCpf (cpf)).thenReturn(Optional.of(contaMock));

        contaService.sacar(cpf, valorSaque);

        assertEquals(new BigDecimal("100"), contaMock.getSaldo());
        verify(contaRepository).save(contaMock);
    }

    @Test
    public void testSacar_SaldoInsuficiente() {
        String cpf = "123.456.789-01";
        BigDecimal valorSaque = new BigDecimal("300");
        Conta contaMock = new Conta("Lucas", cpf);
        contaMock.setSaldo(new BigDecimal("200"));

        when(contaRepository.findByCpf (cpf)).thenReturn(Optional.of(contaMock));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                contaService.sacar(cpf, valorSaque)
        );

        assertEquals("Saldo insuficiente.", ex.getMessage());
        verify(contaRepository, never()).save(any());
    }

    @Test
    public void testDepositar() {
        String cpf = "123.456.789-01";
        BigDecimal valorDeposito = new BigDecimal("150");
        Conta contaMock = new Conta("Lucas", cpf);
        contaMock.setSaldo(new BigDecimal("200"));

        when(contaRepository.findByCpf (cpf)).thenReturn(Optional.of(contaMock));

        contaService.depositar(cpf, valorDeposito);

        assertEquals(new BigDecimal("350"), contaMock.getSaldo());
        verify(contaRepository).save(contaMock);
    }


    @Test
    public void testTransferir_Sucesso() {
        String cpfOrigem = "123.456.789-01";
        String cpfDestino = "98765432100";
        BigDecimal valorTransferencia = new BigDecimal("50");

        Conta contaOrigem = new Conta("Lucas", cpfOrigem);
        contaOrigem.setSaldo(new BigDecimal("200"));

        Conta contaDestino = new Conta("Maria", cpfDestino);
        contaDestino.setSaldo(new BigDecimal("100"));

        when(contaRepository.findByCpf (cpfOrigem)).thenReturn(Optional.of(contaOrigem));
        when(contaRepository.findByCpf (cpfDestino)).thenReturn(Optional.of(contaDestino));

        contaService.transferir(cpfOrigem, cpfDestino, valorTransferencia);

        assertEquals(new BigDecimal("150"), contaOrigem.getSaldo());
        assertEquals(new BigDecimal("150"), contaDestino.getSaldo());
        verify(contaRepository).save(contaOrigem);
        verify(contaRepository).save(contaDestino);
    }

    @Test
    public void testTransferir_SaldoInsuficiente() {
        String cpfOrigem = "123.456.789-01";
        String cpfDestino = "123.456.789-01";
        BigDecimal valorTransferencia = new BigDecimal("300");

        Conta contaOrigem = new Conta("Lucas", cpfOrigem);
        contaOrigem.setSaldo(new BigDecimal("200"));

        Conta contaDestino = new Conta("Maria", cpfDestino);
        contaDestino.setSaldo(new BigDecimal("100"));

        when(contaRepository.findByCpf (cpfOrigem)).thenReturn(Optional.of(contaOrigem));
        when(contaRepository.findByCpf (cpfDestino)).thenReturn(Optional.of(contaDestino));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                contaService.transferir(cpfOrigem, cpfDestino, valorTransferencia)
        );

        assertEquals("Não é possível transferir para a mesma conta.", ex.getMessage());
        verify(contaRepository, never()).save(contaOrigem);
        verify(contaRepository, never()).save(contaDestino);
    }

    @Test
    public void testCriarConta_Sucesso() {
        String nome = "Lucas";
        String cpf = "123.456.789-01";

        try (MockedStatic<StringUtil> mockStringUtil = Mockito.mockStatic(StringUtil.class);
             MockedStatic<Util> mockUtil = Mockito.mockStatic(Util.class)) {

            mockStringUtil.when(() -> StringUtil.filterOnlyNumber(cpf)).thenReturn("123.456.789-01");
            mockUtil.when(() -> Util.validarCPF("123.456.789-01")).thenReturn(true);

            when(contaRepository.findAll()).thenReturn(Collections.emptyList());

            Conta saved = new Conta(nome, "123.456.789-01");
            saved.setSaldo(BigDecimal.ZERO);
            saved.setId(1L);
            when(contaRepository.save(any(Conta.class))).thenReturn(saved);

            Conta contaCriada = contaService.criarConta(nome, cpf);

            assertNotNull(contaCriada);
            assertEquals(nome, contaCriada.getNome());
            assertEquals(BigDecimal.ZERO, contaCriada.getSaldo());
            verify(contaRepository, times(1)).save(any(Conta.class));
        }
    }
}
