package com.app.restaurante.srv.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
    "spring.datasource.url=${MYSQL_TEST_URL:jdbc:mysql://localhost:3307/infra_test}",
    "spring.datasource.username=${MYSQL_TEST_USER:infra_test}",
    "spring.datasource.password=${MYSQL_TEST_PASSWORD:infra_test}",
    "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.flyway.enabled=true",
    "spring.flyway.locations=classpath:db/migration",
    "jwt.secret=YXBsaWNhY2FvLXRlc3RlLWNoYXZlLWp3dC0zMi1ieXRlcw=="
})
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class AuditContextoMySqlIT {

    private static final String CHAVE = "AUDIT58_TESTE_POST";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @AfterEach
    void limparDados() {
        limpar();
    }

    @Test
    void postEmRecursoProtegidoGeraAuditLogComUsuarioIdEIp() throws Exception {
        limpar();

        String token = autenticarGerente();
        Long gerenteId = jdbc.queryForObject(
                "SELECT id FROM funcionario WHERE login = ?",
                Long.class,
                "gerente@restaurante.com");

        String body = objectMapper.writeValueAsString(Map.of(
                "chave", CHAVE,
                "nome", "Auditoria 58",
                "descricao", "Criada pelo teste de integracao"));

        mockMvc.perform(post("/api/permissoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .header("X-Forwarded-For", "203.0.113.10, 10.0.0.1")
                        .content(body))
                .andExpect(status().isCreated());

        List<Map<String, Object>> linhas = jdbc.queryForList(
                "SELECT acao, entidade, entidade_id, usuario_id, usuario, ip "
                        + "FROM audit_log WHERE acao = ? AND entidade = ? ORDER BY id DESC",
                "PERMISSAO_CRIAR",
                "PERMISSAO");

        assertFalse(linhas.isEmpty(), "esperava linha de auditoria para o POST");
        Map<String, Object> linha = linhas.get(0);

        assertEquals("PERMISSAO_CRIAR", linha.get("acao"));
        assertEquals("PERMISSAO", linha.get("entidade"));
        assertNotNull(linha.get("entidade_id"), "entidade_id deve ser preenchido");
        assertEquals(gerenteId, ((Number) linha.get("usuario_id")).longValue());
        assertEquals("gerente@restaurante.com", linha.get("usuario"));
        assertEquals("203.0.113.10", linha.get("ip"));
    }

    private String autenticarGerente() throws Exception {
        String login = objectMapper.writeValueAsString(Map.of(
                "email", "gerente@restaurante.com",
                "senha", "admin123"));

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk())
                .andReturn();

        Map<?, ?> response = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);
        Object token = response.get("token");
        assertNotNull(token, "token JWT ausente");
        assertTrue(token.toString().length() > 20);
        return token.toString();
    }

    private void limpar() {
        jdbc.update(
                "DELETE FROM audit_log WHERE entidade = ? AND entidade_id IN "
                        + "(SELECT id FROM permissao WHERE chave = ?)",
                "PERMISSAO",
                CHAVE);
        jdbc.update("DELETE FROM permissao_cargo WHERE id_permissao IN "
                + "(SELECT id FROM permissao WHERE chave = ?)", CHAVE);
        jdbc.update("DELETE FROM permissao WHERE chave = ?", CHAVE);
    }
}
