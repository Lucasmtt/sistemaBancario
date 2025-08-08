package com.banco.sistema.util;

public final class Util {

    /**
     * Valida se um CPF é válido usando o cálculo dos dígitos verificadores.
     * @param numero CPF como String (somente números, com ou sem zeros à esquerda)
     * @return true se for válido, false caso contrário
     * @author Lucas Mattos
     */
    public static boolean validarCPF(String numero) {
        try {
            if (numero == null || numero.trim().isEmpty()) {
                return false;
            }

            String cpf = numero.replaceAll("\\D", ""); // Remove qualquer não-dígito

            if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
                return false; // evita CPFs com todos dígitos iguais
            }

            int d1 = 0, d2 = 0;
            for (int i = 0; i < 9; i++) {
                int digito = Character.getNumericValue(cpf.charAt(i));
                d1 += digito * (10 - i);
                d2 += digito * (11 - i);
            }

            int resto = d1 % 11;
            int dig1 = (resto < 2) ? 0 : (11 - resto);

            d2 += dig1 * 2;
            resto = d2 % 11;
            int dig2 = (resto < 2) ? 0 : (11 - resto);

            String verificador = cpf.substring(9, 11);
            String calculado = String.valueOf(dig1) + dig2;

            return verificador.equals(calculado);
        } catch (Exception e) {
            return false;
        }
    }
    
 }
