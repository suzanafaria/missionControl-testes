package br.com.infnet.missioncontrol.service;

import br.com.infnet.missioncontrol.model.AvaliacaoMissaoResponse;
import br.com.infnet.missioncontrol.model.Missao;
import br.com.infnet.missioncontrol.model.StatusMissao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AvaliacaoMissaoServiceTest {
    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;
    @Mock
    private MissaoService missaoService;

    @Test
    @DisplayName("Deve aprovar missão que tenha todos os critérios válidos")
    public void deveAprovarMissaoValida(){
        Long id=1L;
        Missao missao = new Missao(
                id,
                "Apollo 11",
                "Lua",
                Year.now().getValue(),
                StatusMissao.PLANEJADA,
                new ArrayList<>(List.of("Neil Armstrong")),
                "nasa@missao.com"
                );
        when(missaoService.buscarPeloId(id))
                .thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        verify(missaoService, times(1))
                .buscarPeloId(id);

        assertTrue(resultado.prontaParaLancamento());
    }

    @Test
    @DisplayName("Não deve aprovar missão que tenha status inválido (diferente de 'PLANEJADA')")
    public void naoDeveAprovarMissaoComStatusInvalido(){
        Long id=1L;
        Missao missao = new Missao(
                id,
                "Apollo 11",
                "Lua",
                Year.now().getValue(),
                StatusMissao.CONCLUIDA,
                new ArrayList<>(List.of("Neil Armstrong")),
                "nasa@missao.com"
        );
        when(missaoService.buscarPeloId(id))
                .thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        verify(missaoService, times(1))
                .buscarPeloId(id);

        assertFalse(resultado.prontaParaLancamento());
    }

    @Test
    @DisplayName("Não deve aprovar missão que não tenha tripulantes")
    public void naoDeveAprovarMissaoSemTripulantes(){
        Long id=1L;
        Missao missao = new Missao(
                id,
                "Apollo 11",
                "Lua",
                Year.now().getValue(),
                StatusMissao.PLANEJADA,
                new ArrayList<>(),
                "nasa@missao.com"
        );
        when(missaoService.buscarPeloId(id))
                .thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        verify(missaoService, times(1))
                .buscarPeloId(id);

        assertFalse(resultado.prontaParaLancamento());
    }

    @Test
    @DisplayName("Não deve aprovar missão que tenha Ano de Lançamento no passado")
    public void naoDeveAprovarMissaoComAnoLancamentoInvalido(){
        Long id=1L;
        Missao missao = new Missao(
                id,
                "Apollo 11",
                "Lua",
                Year.now().getValue() -3,
                StatusMissao.PLANEJADA,
                new ArrayList<>(List.of("Neil Armstrong")),
                "nasa@missao.com"
        );
        when(missaoService.buscarPeloId(id))
                .thenReturn(missao);

        AvaliacaoMissaoResponse resultado = avaliacaoMissaoService.avaliar(id);

        verify(missaoService, times(1))
                .buscarPeloId(id);

        assertFalse(resultado.prontaParaLancamento());
    }

    @Test
    @DisplayName("Deve lançar exceção para missão inexistente")
    public void deveLancarExcecaoParaMissaoInexistete(){
        Long id = 1L;

        when(missaoService.buscarPeloId(id))
                .thenReturn(null);

        assertThrows(NoSuchElementException.class,
                () -> avaliacaoMissaoService.avaliar(id));

        verify(missaoService, times(1)).buscarPeloId(id);
    }

    @Test
    @DisplayName("Deve lançar exceção para ID nulo")
    public void deveLancarExcecaoParaIDNulo(){
        Long id = null;

        assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(id));

        verify(missaoService, never()).buscarPeloId(id);
    }

    @Test
    @DisplayName("Deve lançar exceção para ID negativo")
    public void deveLancarExcecaoParaIDNegativo(){
        Long id = -10L;

        assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(id));

        verify(missaoService, never()).buscarPeloId(id);
    }

    @Test
    @DisplayName("Deve lançar exceção para ID zero")
    public void deveLancarExcecaoParaIDZero(){
        Long id = 0L;

        assertThrows(IllegalArgumentException.class,
                () -> avaliacaoMissaoService.avaliar(id));

        verify(missaoService, never()).buscarPeloId(id);
    }
}
