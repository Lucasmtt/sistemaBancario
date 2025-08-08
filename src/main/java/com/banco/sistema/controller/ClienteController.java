package com.banco.sistema.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

import com.banco.sistema.model.Conta;
import com.banco.sistema.service.ContaService;

/**
 * Controller responsável pelas operações do cliente no sistema bancário,
 * incluindo login, saque, depósito, transferência e logout.
 * Utiliza Thymeleaf para views e mantém a conta na sessão com @SessionAttributes.
 * 
 * @author Lucas Mattos
 */
@Controller
@RequestMapping("/cliente")
@SessionAttributes("conta")
public class ClienteController {

    @Autowired
    ContaService contaService;

    /**
     * Exibe o formulário de login por CPF.
     * 
     * @return nome da view do formulário de login
     * @author Lucas Mattos
     */
    @GetMapping("/login")
    public String loginForm() {
        return "cliente/login";
    }
    
    /**
     * Autentica o cliente pelo CPF.
     * 
     * @param cpf CPF informado pelo usuário
     * @param model modelo para adicionar atributos à view
     * @return página inicial do cliente se sucesso, ou login com erro
     * @author Lucas Mattos
     */
    @PostMapping("/login")
    public String autenticarPorCpf(@RequestParam String cpf, Model model) {
        try {
            Conta conta = contaService.buscarPorCpf(cpf);
            model.addAttribute("conta", conta);
            return "cliente/home";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "cliente/login";
        }
    }

    /**
     * Exibe o formulário de saque.
     * 
     * @param conta Conta autenticada na sessão
     * @return nome da view do formulário de saque
     * @author Lucas Mattos
     */
    @GetMapping("/sacar")
    public String sacarForm(@ModelAttribute("conta") Conta conta) {
        return "cliente/sacar";
    }

    /**
     * Processa o saque solicitado pelo cliente.
     * 
     * @param conta Conta autenticada na sessão
     * @param valor Valor a ser sacado
     * @param model Modelo para adicionar atributos à view
     * @return página inicial com mensagem de sucesso ou formulário com erro
     * @author Lucas Mattos
     */
    @PostMapping("/sacar")
    public String sacarProcessar(
            @ModelAttribute("conta") Conta conta,
            @RequestParam BigDecimal valor,
            Model model) {
        try {
            contaService.sacar(conta.getCpf(), valor);
            Conta contaAtualizada = contaService.buscarPorCpf(conta.getCpf());
            model.addAttribute("conta", contaAtualizada);
            model.addAttribute("sucesso", "Saque realizado com sucesso!");
            return "cliente/home";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "cliente/sacar";
        }
    }

    /**
     * Exibe o formulário para depósito.
     * 
     * @param conta Conta autenticada na sessão
     * @return nome da view do formulário de depósito
     * @author Lucas Mattos
     */
    @GetMapping("/depositar")
    public String depositarForm(@ModelAttribute("conta") Conta conta) {
        return "cliente/depositar";
    }

    /**
     * Processa o depósito solicitado pelo cliente.
     * 
     * @param conta Conta autenticada na sessão
     * @param valor Valor a ser depositado
     * @param model Modelo para adicionar atributos à view
     * @return página inicial com mensagem de sucesso ou formulário com erro
     * @author Lucas Mattos
     */
    @PostMapping("/depositar")
    public String depositarProcessar(
            @ModelAttribute("conta") Conta conta,
            @RequestParam BigDecimal valor,
            Model model) {
        try {
            contaService.depositar(conta.getCpf(), valor);
            Conta contaAtualizada = contaService.buscarPorCpf(conta.getCpf());
            model.addAttribute("conta", contaAtualizada);
            model.addAttribute("sucesso", "Depósito realizado com sucesso!");
            return "cliente/home";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "cliente/depositar";
        }
    }

    /**
     * Exibe o formulário para transferência.
     * 
     * @param conta Conta autenticada na sessão
     * @return nome da view do formulário de transferência
     * @author Lucas Mattos
     */
    @GetMapping("/transferir")
    public String transferirForm(@ModelAttribute("conta") Conta conta) {
        return "cliente/transferir";
    }


    /**
     * Processa a transferência solicitada pelo cliente.
     * 
     * @param conta Conta autenticada na sessão (origem)
     * @param cpfDestino CPF da conta destino da transferência
     * @param valor Valor a ser transferido
     * @param model Modelo para adicionar atributos à view
     * @return página inicial com mensagem de sucesso ou formulário com erro
     * @author Lucas Mattos
     */
    @PostMapping("/transferir")
    public String transferirProcessar(
            @ModelAttribute("conta") Conta conta,
            @RequestParam String cpfDestino,
            @RequestParam BigDecimal valor,
            Model model) {
        try {
            contaService.transferir(conta.getCpf(), cpfDestino, valor);
            Conta contaAtualizada = contaService.buscarPorCpf(conta.getCpf());
            model.addAttribute("conta", contaAtualizada);
            model.addAttribute("sucesso", "Transferência realizada com sucesso!");
            return "cliente/home";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("cpfDestino", cpfDestino);
            return "cliente/transferir";
        }
    }
    
    /**
     * Realiza logout do cliente, removendo a conta da sessão.
     * 
     * @param status Objeto para manipular o status da sessão
     * @return redireciona para página de login
     * @author Lucas Mattos
     */
    @GetMapping("/logout")
    public String logout(SessionStatus status) {
        status.setComplete();
        return "redirect:/cliente/login";
    }
    
    /**
     * Exibe a página inicial do cliente autenticado.
     * Caso não haja cliente autenticado, redireciona para login.
     * 
     * @param conta Conta autenticada na sessão, pode ser null
     * @param model Modelo para adicionar atributos à view
     * @return página inicial do cliente ou redirecionamento para login
     * @author Lucas Mattos
     */
    @GetMapping("/cliente/hrome")
    public String home(@ModelAttribute(name = "conta", binding = false) Conta conta, Model model) {
        if (conta == null || conta.getCpf() == null) {
            return "redirect:/cliente/login";
        }
        model.addAttribute("conta", conta);
        return "cliente/home";
    }


}
