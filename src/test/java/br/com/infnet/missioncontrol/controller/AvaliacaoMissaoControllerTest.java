package br.com.infnet.missioncontrol.controller;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.service.AvaliacaoMissaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AvaliacaoMissaoController.class)
public class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    void deveRetornarAvaliacaoAprovada() throws Exception {
        Long id=1L;

        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(
                id,
                true,
                "Missão pronta para lançamento"
        );

        when(avaliacaoMissaoService.avaliar(id))
                .thenReturn(resposta);

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(id.intValue()))
                .andExpect(jsonPath("$.prontaParaLancamento").value(true))
                .andExpect(jsonPath("$.mensagem").value("Missão pronta para lançamento"));

        verify(avaliacaoMissaoService).avaliar(id);
    }

    @Test
    void deveRetornarAvaliacaoReprovada() throws Exception{
        Long id = 2L;

        AvaliacaoMissaoResponse resposta = new AvaliacaoMissaoResponse(
                id,
                false,
                "A missão foi avaliada, mas não está pronta para lançamento."
        );

        when(avaliacaoMissaoService.avaliar(id))
                .thenReturn(resposta);

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.missaoId").value(id.intValue()))
                .andExpect(jsonPath("$.prontaParaLancamento").value(false))
                .andExpect(jsonPath("$.mensagem").value("A missão foi avaliada, mas não está pronta para lançamento."));

        verify(avaliacaoMissaoService).avaliar(id);
    }

    @Test
    void deveRetornarErroParaIDInvalido() throws Exception{
        Long id = -10L;

        when(avaliacaoMissaoService.avaliar(id))
                .thenThrow(new IllegalArgumentException(
                        "O ID da missão deve ser positivo."));

        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O ID da missão deve ser positivo."));

        verify(avaliacaoMissaoService).avaliar(id);
    }

    @Test
    void deveRetornarNotFoundParaMissaoInexistente() throws Exception {

        //Arrange
        Long id = 999L;

        when(avaliacaoMissaoService.avaliar(id))
                .thenThrow(new NoSuchElementException(
                        "Missão não encontrada."));

        //Act e Assert
        mockMvc.perform(get("/avaliacoes/missoes/{id}", id))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Missão não encontrada."));

        verify(avaliacaoMissaoService).avaliar(id);
    }

}
