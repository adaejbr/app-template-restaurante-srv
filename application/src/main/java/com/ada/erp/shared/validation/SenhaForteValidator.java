package com.ada.erp.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import tools.jackson.databind.ObjectMapper;

/**
 * Valida {@link SenhaForte}. Cada regra violada gera a sua propria mensagem,
 * para o cliente saber o que corrigir; o valor da senha nunca entra na mensagem.
 */
public class SenhaForteValidator implements ConstraintValidator<SenhaForte, String> {

    private static final String RECURSO_SENHAS_COMUNS = "/validation/senhas-comuns.json";
    private static final Set<String> SENHAS_COMUNS = carregarSenhasComuns();
    private static final Pattern LETRA_MAIUSCULA = Pattern.compile("\\p{Lu}");
    private static final Pattern LETRA_MINUSCULA = Pattern.compile("\\p{Ll}");
    private static final Pattern NUMERO = Pattern.compile("\\p{Nd}");
    private static final Pattern CARACTERE_ESPECIAL = Pattern.compile("[\\p{P}\\p{S}]");

    private int min;
    private int max;
    private int maxBytes;

    @Override
    public void initialize(SenhaForte anotacao) {
        this.min = anotacao.min();
        this.max = anotacao.max();
        this.maxBytes = anotacao.maxBytes();
    }

    @Override
    public boolean isValid(String senha, ConstraintValidatorContext context) {
        if (senha == null) {
            return true;
        }
        int caracteres = senha.codePointCount(0, senha.length());
        if (senha.isBlank()) {
            return violar(context, "{com.ada.erp.shared.validation.SenhaForte.vazia}");
        }
        if (caracteres < min) {
            return violar(context, "{com.ada.erp.shared.validation.SenhaForte.curta}");
        }
        if (caracteres > max || senha.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
            return violar(context, "{com.ada.erp.shared.validation.SenhaForte.longa}");
        }
        if (SENHAS_COMUNS.contains(senha.toLowerCase(Locale.ROOT)) || caracteresRepetidos(senha)) {
            return violar(context, "{com.ada.erp.shared.validation.SenhaForte.comum}");
        }
        if (!LETRA_MAIUSCULA.matcher(senha).find() || !LETRA_MINUSCULA.matcher(senha).find()
                || !NUMERO.matcher(senha).find() || !CARACTERE_ESPECIAL.matcher(senha).find()) {
            return violar(context, "{com.ada.erp.shared.validation.SenhaForte.composicao}");
        }
        return true;
    }

    private static Set<String> carregarSenhasComuns() {
        try (InputStream recurso = SenhaForteValidator.class.getResourceAsStream(RECURSO_SENHAS_COMUNS)) {
            if (recurso == null) {
                throw new IllegalStateException("Lista de senhas comuns ausente: " + RECURSO_SENHAS_COMUNS);
            }
            return Set.of(new ObjectMapper().readValue(recurso, String[].class));
        } catch (IOException exception) {
            throw new IllegalStateException("Nao foi possivel ler " + RECURSO_SENHAS_COMUNS, exception);
        }
    }

    /** Senha formada por um unico caractere repetido, como "aaaaaaaa". */
    private boolean caracteresRepetidos(String senha) {
        int primeiro = senha.codePointAt(0);
        return senha.codePoints().allMatch(codePoint -> codePoint == primeiro);
    }

    private boolean violar(ConstraintValidatorContext context, String template) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(template).addConstraintViolation();
        return false;
    }
}
