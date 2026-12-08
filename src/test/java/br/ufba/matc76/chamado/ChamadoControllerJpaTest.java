package br.ufba.matc76.chamado;

import br.ufba.matc76.chamado.model.Chamado;
import br.ufba.matc76.chamado.model.Prioridade;
import br.ufba.matc76.chamado.model.Status;
import br.ufba.matc76.chamado.repository.ChamadoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChamadoControllerJpaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ChamadoRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM chamados");
        jdbcTemplate.execute("ALTER TABLE chamados ALTER COLUMN id RESTART WITH 1");

        repository.save(new Chamado("Impressora não imprime", "Rafael Rocha", "Financeiro", Prioridade.ALTA, Status.ABERTO));
        repository.save(new Chamado("Erro no sistema de ponto", "Micael Macedo", "RH", Prioridade.MEDIA, Status.RESOLVIDO));
        repository.save(new Chamado("Rede fora do ar no setor", "Micael Macedo", "Gerencia", Prioridade.ALTA, Status.EM_ANDAMENTO));
    }

    @Test
    void rotasSaoAtendidasPeloRepository() throws Exception {
        mockMvc.perform(get("/chamados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].titulo").value("Impressora não imprime"));

        mockMvc.perform(get("/chamados/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ABERTO"));

        mockMvc.perform(get("/chamados/99"))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/chamados/setor").param("nome", "FINANCEIRO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/chamados/prioridade").param("nivel", "alta"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/chamados/prioridade").param("nivel", "urgente"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/chamados/busca").param("texto", "impressora"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/chamados/criticos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/chamados/resumo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.abertos").value(1))
            .andExpect(jsonPath("$.emAndamento").value(1))
            .andExpect(jsonPath("$.resolvidos").value(1))
            .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    void cadastroPersisteNoBancoEFicaDisponivelPorId() throws Exception {
        String corpo = """
            {
              "titulo": "Servidor de arquivos fora do ar",
              "solicitante": "Jaiana Santana",
              "setor": "TI",
              "prioridade": "ALTA"
            }
            """;

        mockMvc.perform(post("/chamados")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(4))
            .andExpect(jsonPath("$.status").value("ABERTO"));

        mockMvc.perform(get("/chamados/4"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Servidor de arquivos fora do ar"));

        mockMvc.perform(get("/chamados/resumo"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(4));
    }

    @Test
    void atualizacaoModificaRegistroExistenteSemCriarOutro() throws Exception {
        String corpo = """
            {
              "titulo": "Impressora trocada",
              "solicitante": "Rafael Rocha",
              "setor": "RH",
              "prioridade": "BAIXA",
              "status": "RESOLVIDO"
            }
            """;

        mockMvc.perform(put("/chamados/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.titulo").value("Impressora trocada"))
            .andExpect(jsonPath("$.status").value("RESOLVIDO"));

        mockMvc.perform(get("/chamados/1"))
            .andExpect(jsonPath("$.setor").value("RH"));

        mockMvc.perform(get("/chamados/resumo"))
            .andExpect(jsonPath("$.total").value(3));

        mockMvc.perform(get("/chamados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].titulo").value("Impressora trocada"));

        mockMvc.perform(put("/chamados/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo))
            .andExpect(status().isNotFound());
    }

    @Test
    void exclusaoRemoveDoBancoEIdInexistenteRetorna404() throws Exception {
        mockMvc.perform(delete("/chamados/1"))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/chamados/1"))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/chamados/resumo"))
            .andExpect(jsonPath("$.total").value(2));

        mockMvc.perform(delete("/chamados/99"))
            .andExpect(status().isNotFound());
    }
}
