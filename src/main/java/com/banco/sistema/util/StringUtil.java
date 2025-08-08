package com.banco.sistema.util;

public final class StringUtil {
	
	private static final String EMPTY_STRING = "";
	
	/**
	 * Remove todos os caracteres que não são números de uma String.
	 * @param value String de entrada que pode conter números e outros caracteres.
	 * @return Uma nova String contendo apenas os dígitos numéricos da entrada,
	 *         ou null se a String de entrada for nula, vazia ou composta só por espaços.
	 * @author Lucas Mattos
	 */
	public static String filterOnlyNumber(String value) {
		if (isBlank(value)) {
			return null;
		}
		return value.replaceAll("\\D", "");
	}
	
	/**
	 * Verifica se uma String está vazia, nula ou contém apenas espaços em branco.
	 * @param value String a ser verificada.
	 * @return true se a String for null, vazia ou somente espaços em branco; false caso contrário.
	 * @author Lucas Mattos
	 */
	public static final boolean isBlank(String value) {
		return ((value == null) || EMPTY_STRING.equals(value.trim()));
	}
	
	  /**
     * Aplica máscara de CPF no formato ###.###.###-##
     * @param cpf String contendo apenas números do CPF (11 dígitos)
     * @return CPF formatado, ou a string original se inválida
     * @author Lucas Mattos
     */
	public static String aplicarMascaraCpf(String cpf) {
	    if (cpf == null || cpf.trim().isEmpty() || cpf.length() != 11) {
	        return cpf;
	    }
	    return cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
	}

	
}
