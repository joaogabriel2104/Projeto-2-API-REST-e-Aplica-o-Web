package com.projeto2.api_ataques;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AtaqueApiIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void protegeRotasEAplicaOsPerfisDeLeitorEAdministrador() throws Exception {
        mockMvc.perform(get("/api/ataques/admin/acesso"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/ataques/admin/acesso")
                        .with(httpBasic("leitor", "leitura123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/api/ataques/admin/acesso")
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void executaCrudComExclusaoLogica() throws Exception {
        String tipoCriado = tipoUnico();
        MvcResult resultadoCriacao = mockMvc.perform(post("/api/ataques")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonAtaque(tipoCriado)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attackType").value(tipoCriado))
                .andReturn();

        String id = objectMapper.readTree(resultadoCriacao.getResponse().getContentAsString())
                .get("id")
                .asString();

        mockMvc.perform(get("/api/ataques/{id}", id)
                        .with(httpBasic("leitor", "leitura123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attackType").value(tipoCriado));

        String tipoAtualizado = tipoUnico();
        mockMvc.perform(put("/api/ataques/{id}", id)
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonAtaque(tipoAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attackType").value(tipoAtualizado));

        mockMvc.perform(delete("/api/ataques/{id}", id)
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/ataques/{id}", id)
                        .with(httpBasic("leitor", "leitura123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void combinaFiltrosEPaginaOsResultados() throws Exception {
        String tipo = tipoUnico();
        mockMvc.perform(post("/api/ataques")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonAtaque(tipo)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/ataques")
                        .with(httpBasic("leitor", "leitura123"))
                        .param("attackType", tipo)
                        .param("protocol", "TCP")
                        .param("severityLevel", "High")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.content[0].attackType").value(tipo));
    }

    @Test
    void publicaEstatisticasEOpenApi() throws Exception {
        mockMvc.perform(get("/api/ataques/estatisticas/tipos")
                        .with(httpBasic("leitor", "leitura123")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/ataques")));
    }

    @Test
    void geraRelatorioCsvAssincrono() throws Exception {
        MvcResult requisicao = mockMvc.perform(get("/api/ataques/relatorios/por-tipo")
                        .with(httpBasic("leitor", "leitura123")))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(requisicao))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("text/csv")))
                .andExpect(content().string(containsString("attackType,total")));
    }

    private String tipoUnico() {
        return "Teste" + java.util.UUID.randomUUID().toString().substring(0, 8);
    }

    private String jsonAtaque(String tipo) {
        return """
                {
                  "timestamp": "2026-12-06T10:00:00",
                  "sourceIpAddress": "192.168.1.10",
                  "destinationIpAddress": "10.0.0.5",
                  "sourcePort": 12345,
                  "destinationPort": 443,
                  "protocol": "TCP",
                  "packetLength": 512,
                  "packetType": "Data",
                  "trafficType": "Normal",
                  "payloadData": "registro automatizado",
                  "malwareIndicators": "Nenhum",
                  "anomalyScores": 12.5,
                  "alertsWarnings": "Teste",
                  "attackType": "%s",
                  "attackSignature": "Teste",
                  "actionTaken": "Logged",
                  "severityLevel": "High",
                  "userInformation": "usuario-teste",
                  "deviceInformation": "dispositivo-teste",
                  "networkSegment": "rede-teste",
                  "geoLocationData": "local-teste",
                  "proxyInformation": "Nenhum",
                  "firewallLogs": "Teste",
                  "idsIpsAlerts": "Nenhum",
                  "logSource": "JUnit"
                }
                """.formatted(tipo);
    }
}