package com.wanderson.financas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FluxoMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bloqueiaSemToken() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isUnauthorized())
                .andExpect(result ->
                        org.junit.jupiter.api.Assertions.assertEquals(
                                "/acesso-negado",
                                result.getResponse().getForwardedUrl()
                        )
                );
    }

    @Test
    void healthPublicoSemToken() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("UP")));
    }

    @Test
    void liberaComQueryEGravaCookie() throws Exception {
        mockMvc.perform(get("/").param("k", "test-token"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("financas_acesso"))
                .andExpect(content().string(containsString("Registrar gasto")));
    }

    @Test
    void registraPorFormularioEMostraNoMes() throws Exception {
        MvcResult auth = mockMvc.perform(get("/").param("k", "test-token"))
                .andExpect(status().isOk())
                .andReturn();

        var cookie = auth.getResponse().getCookie("financas_acesso");

        mockMvc.perform(post("/")
                        .cookie(cookie)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("entrada", "45,90 mercado"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/mes").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mercado")))
                .andExpect(content().string(containsString("45,90")));
    }

    @Test
    void registraPorQueryShortcut() throws Exception {
        MvcResult auth = mockMvc.perform(get("/").param("k", "test-token"))
                .andExpect(status().isOk())
                .andReturn();
        var cookie = auth.getResponse().getCookie("financas_acesso");

        mockMvc.perform(get("/")
                        .cookie(cookie)
                        .param("v", "12.50")
                        .param("d", "uber"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/mes").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("uber")));
    }
}
