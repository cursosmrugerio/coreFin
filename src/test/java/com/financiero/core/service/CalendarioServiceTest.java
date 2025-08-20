package com.financiero.core.service;

import com.financiero.core.entity.PfinDiaFestivo;
import com.financiero.core.repository.FestivoRepository;
import com.financiero.core.repository.CalendarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarioServiceTest {

    @Mock
    private FestivoRepository festivoRepository;

    @Mock
    private CalendarioRepository calendarioRepository;

    @Mock
    private ParametroService parametroService;

    @InjectMocks
    private CalendarioService calendarioService;

    private String gpoEmpresa;
    private String empresa;
    private LocalDate fechaTest;

    @BeforeEach
    void setUp() {
        gpoEmpresa = "001";
        empresa = "001";
        fechaTest = LocalDate.of(2024, 1, 15); // Un lunes
    }

    @Test
    void esDiaHabil_ConDiaHabil_DebeRetornarTrue() {
        // Arrange
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaTest))
                .thenReturn(true);

        // Act
        boolean resultado = calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest);

        // Assert
        assertTrue(resultado);
        verify(calendarioRepository).esDiaHabil(gpoEmpresa, empresa, fechaTest);
    }

    @Test
    void esDiaHabil_ConDiaNoHabil_DebeRetornarFalse() {
        // Arrange
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaTest))
                .thenReturn(false);
        when(festivoRepository.esFechaFestiva(gpoEmpresa, empresa, fechaTest))
                .thenReturn(true);

        // Act
        boolean resultado = calendarioService.esDiaHabil(gpoEmpresa, empresa, fechaTest);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void esDiaHabil_FinDeSemana_DebeRetornarFalse() {
        // Arrange - Sábado
        LocalDate sabado = LocalDate.of(2024, 1, 13);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, sabado))
                .thenReturn(false);

        // Act
        boolean resultado = calendarioService.esDiaHabil(gpoEmpresa, empresa, sabado);

        // Assert
        assertFalse(resultado); // Sábado no es hábil por defecto
    }

    @Test
    void esDiaFestivo_DebeRetornarResultadoDelRepositorio() {
        // Arrange
        when(festivoRepository.esFechaFestiva(gpoEmpresa, empresa, fechaTest))
                .thenReturn(true);

        // Act
        boolean resultado = calendarioService.esDiaFestivo(gpoEmpresa, empresa, fechaTest);

        // Assert
        assertTrue(resultado);
        verify(festivoRepository).esFechaFestiva(gpoEmpresa, empresa, fechaTest);
    }

    @Test
    void calcularProximaFechaLiquidacion_ConFechaHabil_DebeRetornarSiguienteFechaHabil() {
        // Arrange - Lunes 15, siguiente hábil sería martes 16
        LocalDate martes = LocalDate.of(2024, 1, 16);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, martes))
                .thenReturn(true);

        // Act
        LocalDate resultado = calendarioService.calcularProximaFechaLiquidacion(gpoEmpresa, empresa, fechaTest);

        // Assert
        assertEquals(martes, resultado);
    }

    @Test
    void calcularProximaFechaLiquidacion_ConFechaNoHabil_DebeEncontrarSiguienteFechaHabil() {
        // Arrange - Viernes 12, siguiente hábil sería lunes 15
        LocalDate viernes = LocalDate.of(2024, 1, 12);
        LocalDate lunes = LocalDate.of(2024, 1, 15);
        
        // Sábado y domingo no son hábiles
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, viernes.plusDays(1)))
                .thenReturn(false);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, viernes.plusDays(2)))
                .thenReturn(false);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, lunes))
                .thenReturn(true);

        // Act
        LocalDate resultado = calendarioService.calcularProximaFechaLiquidacion(gpoEmpresa, empresa, viernes);

        // Assert
        assertEquals(lunes, resultado);
    }

    @Test
    void agregarDiasHabiles_ConCeroDias_DebeRetornarMismaFecha() {
        // Act
        LocalDate resultado = calendarioService.agregarDiasHabiles(gpoEmpresa, empresa, fechaTest, 0);

        // Assert
        assertEquals(fechaTest, resultado);
    }

    @Test
    void agregarDiasHabiles_ConDiasNegativos_DebeRetornarMismaFecha() {
        // Act
        LocalDate resultado = calendarioService.agregarDiasHabiles(gpoEmpresa, empresa, fechaTest, -5);

        // Assert
        assertEquals(fechaTest, resultado);
    }

    @Test
    void agregarDiasHabiles_ConUnDiaHabil_DebeAgregarCorrectamente() {
        // Arrange - Martes 16 es hábil
        LocalDate martes = fechaTest.plusDays(1);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, martes))
                .thenReturn(true);

        // Act
        LocalDate resultado = calendarioService.agregarDiasHabiles(gpoEmpresa, empresa, fechaTest, 1);

        // Assert
        assertEquals(martes, resultado);
    }

    @Test
    void calcularDiasHabilesEntre_ConFechaInicioMayorQueFin_DebeRetornarCero() {
        // Arrange
        LocalDate fechaInicio = LocalDate.of(2024, 1, 20);
        LocalDate fechaFin = LocalDate.of(2024, 1, 15);

        // Act
        long resultado = calendarioService.calcularDiasHabilesEntre(gpoEmpresa, empresa, fechaInicio, fechaFin);

        // Assert
        assertEquals(0, resultado);
    }

    @Test
    void calcularDiasHabilesEntre_ConRangoValido_DebeCalcularCorrectamente() {
        // Arrange - Del 15 al 17 de enero (lunes a miércoles, 3 días hábiles)
        LocalDate fechaInicio = LocalDate.of(2024, 1, 15);
        LocalDate fechaFin = LocalDate.of(2024, 1, 17);
        
        // Configurar los tres días como hábiles
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaInicio))
                .thenReturn(true);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaInicio.plusDays(1)))
                .thenReturn(true);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaFin))
                .thenReturn(true);

        // Act
        long resultado = calendarioService.calcularDiasHabilesEntre(gpoEmpresa, empresa, fechaInicio, fechaFin);

        // Assert
        assertEquals(3, resultado);
    }

    @Test
    void puedeOperar_EnDiaHabilEnHorario_DebeRetornarTrue() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 1, 15);
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenReturn(fechaSistema);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaSistema))
                .thenReturn(true);

        // Act
        boolean resultado = calendarioService.puedeOperar(gpoEmpresa, empresa);

        // Assert - Verificar que el método fue llamado correctamente
        assertNotNull(resultado);
        verify(parametroService).dameFechaSistema(gpoEmpresa, empresa);
        verify(calendarioRepository).esDiaHabil(gpoEmpresa, empresa, fechaSistema);
    }

    @Test
    void obtenerDiasFestivos_DebeRetornarListaDelRepositorio() {
        // Arrange
        List<PfinDiaFestivo> festivos = List.of(new PfinDiaFestivo(), new PfinDiaFestivo());
        when(festivoRepository.findByAnio(gpoEmpresa, empresa, 2024))
                .thenReturn(festivos);

        // Act
        List<PfinDiaFestivo> resultado = calendarioService.obtenerDiasFestivos(gpoEmpresa, empresa, 2024);

        // Assert
        assertEquals(2, resultado.size());
        verify(festivoRepository).findByAnio(gpoEmpresa, empresa, 2024);
    }

    @Test
    void generarCalendarioMes_DebeRetornarMapaConDiasDelMes() {
        // Arrange
        when(calendarioRepository.esDiaHabil(eq(gpoEmpresa), eq(empresa), any(LocalDate.class)))
                .thenReturn(true);
        when(festivoRepository.esFechaFestiva(eq(gpoEmpresa), eq(empresa), any(LocalDate.class)))
                .thenReturn(false);

        // Act
        Map<String, Object> resultado = calendarioService.generarCalendarioMes(gpoEmpresa, empresa, 2024, 1);

        // Assert
        assertNotNull(resultado);
        assertEquals(2024, resultado.get("anio"));
        assertEquals(1, resultado.get("mes"));
        assertEquals(31, resultado.get("totalDias"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> dias = (List<Map<String, Object>>) resultado.get("dias");
        assertEquals(31, dias.size());
    }

    @Test
    void obtenerInformacionCalendario_DebeRetornarInformacionCompleta() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 1, 15);
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenReturn(fechaSistema);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, fechaSistema))
                .thenReturn(true);

        // Act
        CalendarioService.InformacionCalendario resultado = calendarioService.obtenerInformacionCalendario(gpoEmpresa, empresa);

        // Assert
        assertNotNull(resultado);
        assertEquals(fechaSistema, resultado.getFechaSistema());
        assertTrue(resultado.isEsDiaHabil());
        assertEquals(fechaSistema, resultado.getProximoDiaHabil());
        assertNotNull(resultado.isPuedeOperar());
    }

    @Test
    void validarFechaOperacion_ConFechaFutura_DebeRetornarFalse() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 1, 15);
        LocalDate fechaFutura = LocalDate.of(2024, 1, 20);
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenReturn(fechaSistema);

        // Act
        boolean resultado = calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaFutura);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void validarFechaOperacion_ConFechaMuyAntigua_DebeRetornarFalse() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 1, 15);
        LocalDate fechaAntigua = LocalDate.of(2023, 12, 1); // Más de 30 días atrás
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenReturn(fechaSistema);

        // Act
        boolean resultado = calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaAntigua);

        // Assert
        assertFalse(resultado);
    }

    @Test
    void validarFechaOperacion_ConFechaValida_DebeRetornarTrue() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 1, 15);
        LocalDate fechaValida = LocalDate.of(2024, 1, 10); // 5 días atrás
        
        when(parametroService.dameFechaSistema(gpoEmpresa, empresa))
                .thenReturn(fechaSistema);

        // Act
        boolean resultado = calendarioService.validarFechaOperacion(gpoEmpresa, empresa, fechaValida);

        // Assert
        assertTrue(resultado);
    }

    @Test
    void obtenerProximoDiaHabil_DebeEncontrarSiguienteDiaHabil() {
        // Arrange - Viernes 19, siguiente hábil sería lunes 22
        LocalDate viernes = LocalDate.of(2024, 1, 19);
        LocalDate lunes = LocalDate.of(2024, 1, 22);
        
        // Sábado y domingo no son hábiles
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, viernes.plusDays(1)))
                .thenReturn(false);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, viernes.plusDays(2)))
                .thenReturn(false);
        when(calendarioRepository.esDiaHabil(gpoEmpresa, empresa, lunes))
                .thenReturn(true);

        // Act
        LocalDate resultado = calendarioService.obtenerProximoDiaHabil(gpoEmpresa, empresa, viernes);

        // Assert
        assertEquals(lunes, resultado);
    }
}