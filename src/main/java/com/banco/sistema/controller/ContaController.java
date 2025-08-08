package com.banco.sistema.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

import com.banco.sistema.model.Conta;
import com.banco.sistema.service.ContaService;

/**
 * Controller responsável por lidar com as requisições relacionadas à Conta bancária.
 * Usa Thymeleaf como engine de templates.
 */
@Controller
@RequestMapping("/contas")
public class ContaController {
	
	@Autowired
	private ContaService contaService;
	
    /**
     * Lista todas as contas cadastradas.
     *
     * @param model Modelo usado para enviar dados à view
     * @return página de listagem (Thymeleaf)
     *@author Lucas Mattos
     */
	@GetMapping
	public String listarContas(Model model) {
		List<Conta> contas = contaService.getAll();
		model.addAttribute("contas",contas);
		return "admin/listar";
	}
	
    /**
     * Exibe o formulário para criar nova conta.
     *
     * @param model Modelo com objeto vazio para binding do formulário
     * @return página de formulário (Thymeleaf)
     * @author Lucas Mattos
     */
	@GetMapping("/nova")
	public String novaContaForm(Model model) {
		model.addAttribute("conta", new Conta());
		return "admin/form";
	}
	
	 /**
     * Processa o envio do formulário de criação de conta.
     *
     * @param conta Objeto preenchido via formulário
     * @param model Para passar mensagens à view
     * @return redireciona para listagem se sucesso, senão volta para formulário
     * @author Lucas Mattos
     */
	@PostMapping("/salvar") 
	public String salvarConta(@ModelAttribute Conta conta, Model model) {
	    try {
	        contaService.salvarConta(conta);
	        return "redirect:/contas";
	    } catch (IllegalArgumentException e) {
	        model.addAttribute("erro", e.getMessage());
	        return "admin/form";
	    }
	}

	/**
	 * Exibe o formulário para edição de uma conta existente.
	 * 
	 * @param id ID da conta a ser editada
	 * @param model Modelo usado para enviar dados à view
	 * @return nome da página do formulário (Thymeleaf)
	 * @author Lucas Mattos
	 */
	@GetMapping("/editar/{id}")
	public String editarConta(@PathVariable Long id, Model model) {
	    Conta conta = contaService.buscarConta(id);
	    model.addAttribute("conta", conta);
	    return "/admin/form";
	}
	
	/**
	 * Exclui uma conta pelo ID.
	 * 
	 * @param id ID da conta a ser excluída
	 * @return redireciona para a listagem de contas
	 * @author Lucas Mattos
	 */
	@PostMapping("/excluir/{id}")
	public String excluirConta(@PathVariable Long id) {
	    contaService.excluirConta(id);
	    return "redirect:/contas";
	}
	
	/**
	 * Página inicial do sistema.
	 * 
	 * @return nome da página index (Thymeleaf)
	 * @author Lucas Mattos
	 */
	@GetMapping("/index")
	public String index() {
	    return "index";
	}

	
}
