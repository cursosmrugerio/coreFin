package com.financiero.core.service;

import com.financiero.core.entity.PfinParametro;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.PfinParametroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para ParametroService
 * Valida las funciones equivalentes a PKG_PROCESOS (dameFechaSistema, RecorreFecha)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ParametroService - Pruebas unitarias")
class ParametroServiceTest {

    @Mock
    private PfinParametroRepository parametroRepository;

    @InjectMocks
    private ParametroService parametroService;

    private PfinParametro parametroFechaSistema;
    private static final String CVE_GPO_EMPRESA = "001";
    private static final String CVE_EMPRESA = "001";
    private static final String USUARIO_PRUEBA = "TEST_USER";

    @BeforeEach
    void setUp() {
        parametroFechaSistema = new PfinParametro();
        parametroFechaSistema.setCveGpoEmpresa(CVE_GPO_EMPRESA);
        parametroFechaSistema.setCveEmpresa(CVE_EMPRESA);
        parametroFechaSistema.setCveMedio("SYSTEM");
        parametroFechaSistema.setFMedio(LocalDate.of(2024, 3, 15));
        parametroFechaSistema.setBActivo("S");
    }

    @Test
    @DisplayName("dameFechaSistema - Debe obtener fecha del sistema cuando existe el parámetro")
    void dameFechaSistema_ParametroExiste_DebeRetornarFecha() {
        // Arrange
        LocalDate fechaEsperada = LocalDate.of(2024, 3, 15);
        when(parametroRepository.findFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(fechaEsperada));

        // Act
        LocalDate fechaSistema = parametroService.dameFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);

        // Assert
        assertThat(fechaSistema).isEqualTo(fechaEsperada);
        verify(parametroRepository).findFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);
    }

    @Test
    @DisplayName("dameFechaSistema - Debe crear parámetro con fecha actual cuando no existe")
    void dameFechaSistema_ParametroNoExiste_DebeCrearConFechaActual() {
        // Arrange
        when(parametroRepository.findFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.empty());
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate fechaSistema = parametroService.dameFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);

        // Assert
        assertThat(fechaSistema).isEqualTo(LocalDate.now());
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getCveMedio().equals("SYSTEM") &&
            parametro.getFMedio().equals(LocalDate.now()) &&
            parametro.getBActivo().equals("S")
        ));
    }

    @Test
    @DisplayName("recorreFecha - Debe avanzar fecha del sistema un día")
    void recorreFecha_UnDia_DebeAvanzarFecha() {
        // Arrange
        LocalDate fechaOriginal = LocalDate.of(2024, 3, 15);
        LocalDate fechaEsperada = LocalDate.of(2024, 3, 16);
        
        parametroFechaSistema.setFMedio(fechaOriginal);
        
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(parametroFechaSistema));
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate nuevaFecha = parametroService.recorreFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, USUARIO_PRUEBA);

        // Assert
        assertThat(nuevaFecha).isEqualTo(fechaEsperada);
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getFMedio().equals(fechaEsperada) &&
            parametro.getCveUsuarioActualizacion().equals(USUARIO_PRUEBA)
        ));
    }

    @Test
    @DisplayName("recorreFecha - Debe avanzar fecha del sistema múltiples días")
    void recorreFecha_MultipleDias_DebeAvanzarFechaCorrectamente() {
        // Arrange
        LocalDate fechaOriginal = LocalDate.of(2024, 3, 15);
        LocalDate fechaEsperada = LocalDate.of(2024, 3, 20); // +5 días
        int diasAvanzar = 5;
        
        parametroFechaSistema.setFMedio(fechaOriginal);
        
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(parametroFechaSistema));
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate nuevaFecha = parametroService.recorreFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, diasAvanzar, USUARIO_PRUEBA);

        // Assert
        assertThat(nuevaFecha).isEqualTo(fechaEsperada);
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getFMedio().equals(fechaEsperada)
        ));
    }

    @Test
    @DisplayName("recorreFecha - Debe lanzar excepción cuando no existe parámetro de fecha")
    void recorreFecha_ParametroNoExiste_DebeLanzarExcepcion() {
        // Arrange
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> 
            parametroService.recorreFecha(CVE_GPO_EMPRESA, CVE_EMPRESA, USUARIO_PRUEBA))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("No existe el parámetro de fecha del sistema");
    }

    @Test
    @DisplayName("establecerFechaSistema - Debe crear nuevo parámetro cuando no existe")
    void establecerFechaSistema_ParametroNoExiste_DebeCrearNuevo() {
        // Arrange
        LocalDate nuevaFecha = LocalDate.of(2024, 4, 1);
        
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.empty());
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate fechaEstablecida = parametroService.establecerFechaSistema(
                CVE_GPO_EMPRESA, CVE_EMPRESA, nuevaFecha, USUARIO_PRUEBA);

        // Assert
        assertThat(fechaEstablecida).isEqualTo(nuevaFecha);
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getCveMedio().equals("SYSTEM") &&
            parametro.getFMedio().equals(nuevaFecha) &&
            parametro.getCveUsuarioActualizacion().equals(USUARIO_PRUEBA)
        ));
    }

    @Test
    @DisplayName("establecerFechaSistema - Debe actualizar parámetro existente")
    void establecerFechaSistema_ParametroExiste_DebeActualizar() {
        // Arrange
        LocalDate nuevaFecha = LocalDate.of(2024, 4, 1);
        
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(parametroFechaSistema));
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate fechaEstablecida = parametroService.establecerFechaSistema(
                CVE_GPO_EMPRESA, CVE_EMPRESA, nuevaFecha, USUARIO_PRUEBA);

        // Assert
        assertThat(fechaEstablecida).isEqualTo(nuevaFecha);
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getFMedio().equals(nuevaFecha) &&
            parametro.getCveUsuarioActualizacion().equals(USUARIO_PRUEBA)
        ));
    }

    @Test
    @DisplayName("reiniciarFechaSistema - Debe establecer fecha actual")
    void reiniciarFechaSistema_DebeEstablecerFechaActual() {
        // Arrange
        when(parametroRepository.findParametroFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(parametroFechaSistema));
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        LocalDate fechaReiniciada = parametroService.reiniciarFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA, USUARIO_PRUEBA);

        // Assert
        assertThat(fechaReiniciada).isEqualTo(LocalDate.now());
        verify(parametroRepository).save(any(PfinParametro.class));
    }

    @Test
    @DisplayName("obtenerParametroTexto - Debe obtener valor de texto correctamente")
    void obtenerParametroTexto_ParametroExiste_DebeRetornarValor() {
        // Arrange
        String valorEsperado = "CONFIGURACION_ESPECIAL";
        PfinParametro parametroTexto = new PfinParametro();
        parametroTexto.setTxMedio(valorEsperado);
        
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG"))
                .thenReturn(Optional.of(parametroTexto));

        // Act
        Optional<String> valor = parametroService.obtenerParametroTexto(CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG");

        // Assert
        assertThat(valor).isPresent();
        assertThat(valor.get()).isEqualTo(valorEsperado);
    }

    @Test
    @DisplayName("obtenerParametroNumerico - Debe obtener valor numérico correctamente")
    void obtenerParametroNumerico_ParametroExiste_DebeRetornarValor() {
        // Arrange
        BigDecimal valorEsperado = new BigDecimal("1000.50");
        PfinParametro parametroNumerico = new PfinParametro();
        parametroNumerico.setNumMedio(valorEsperado);
        
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "LIMITE"))
                .thenReturn(Optional.of(parametroNumerico));

        // Act
        Optional<BigDecimal> valor = parametroService.obtenerParametroNumerico(CVE_GPO_EMPRESA, CVE_EMPRESA, "LIMITE");

        // Assert
        assertThat(valor).isPresent();
        assertThat(valor.get()).isEqualTo(valorEsperado);
    }

    @Test
    @DisplayName("establecerParametroTexto - Debe crear o actualizar parámetro de texto")
    void establecerParametroTexto_DebeGuardarCorrectamente() {
        // Arrange
        String valor = "NUEVO_VALOR";
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG"))
                .thenReturn(Optional.empty());
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        PfinParametro resultado = parametroService.establecerParametroTexto(
                CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG", valor, USUARIO_PRUEBA);

        // Assert
        assertThat(resultado).isNotNull();
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getCveMedio().equals("CONFIG") &&
            parametro.getTxMedio().equals(valor) &&
            parametro.getCveUsuarioActualizacion().equals(USUARIO_PRUEBA)
        ));
    }

    @Test
    @DisplayName("puedeOperar - Debe retornar true cuando modo es NORMAL")
    void puedeOperar_ModoNormal_DebeRetornarTrue() {
        // Arrange
        PfinParametro parametroModo = new PfinParametro();
        parametroModo.setTxMedio("NORMAL");
        
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "MODO_FECHA"))
                .thenReturn(Optional.of(parametroModo));

        // Act
        boolean puedeOperar = parametroService.puedeOperar(CVE_GPO_EMPRESA, CVE_EMPRESA);

        // Assert
        assertThat(puedeOperar).isTrue();
    }

    @Test
    @DisplayName("puedeOperar - Debe retornar false cuando modo es MANTENIMIENTO")
    void puedeOperar_ModoMantenimiento_DebeRetornarFalse() {
        // Arrange
        PfinParametro parametroModo = new PfinParametro();
        parametroModo.setTxMedio("MANTENIMIENTO");
        
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "MODO_FECHA"))
                .thenReturn(Optional.of(parametroModo));

        // Act
        boolean puedeOperar = parametroService.puedeOperar(CVE_GPO_EMPRESA, CVE_EMPRESA);

        // Assert
        assertThat(puedeOperar).isFalse();
    }

    @Test
    @DisplayName("obtenerEstadoSistema - Debe retornar información completa del estado")
    void obtenerEstadoSistema_DebeRetornarInformacionCompleta() {
        // Arrange
        LocalDate fechaSistema = LocalDate.of(2024, 3, 15);
        when(parametroRepository.findFechaSistema(CVE_GPO_EMPRESA, CVE_EMPRESA))
                .thenReturn(Optional.of(fechaSistema));
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "MODO_FECHA"))
                .thenReturn(Optional.empty());

        // Act
        ParametroService.EstadoSistema estado = parametroService.obtenerEstadoSistema(CVE_GPO_EMPRESA, CVE_EMPRESA);

        // Assert
        assertThat(estado).isNotNull();
        assertThat(estado.getFechaSistema()).isEqualTo(fechaSistema);
        assertThat(estado.getFechaReal()).isEqualTo(LocalDate.now());
        assertThat(estado.isPuedeOperar()).isTrue();
        assertThat(estado.getModoOperacion()).isEqualTo("NORMAL");
    }

    @Test
    @DisplayName("desactivarParametro - Debe marcar parámetro como inactivo")
    void desactivarParametro_ParametroExiste_DebeDesactivar() {
        // Arrange
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG"))
                .thenReturn(Optional.of(parametroFechaSistema));
        when(parametroRepository.save(any(PfinParametro.class)))
                .thenReturn(parametroFechaSistema);

        // Act
        parametroService.desactivarParametro(CVE_GPO_EMPRESA, CVE_EMPRESA, "CONFIG", USUARIO_PRUEBA);

        // Assert
        verify(parametroRepository).save(argThat(parametro -> 
            parametro.getBActivo().equals("N") &&
            parametro.getCveUsuarioActualizacion().equals(USUARIO_PRUEBA)
        ));
    }

    @Test
    @DisplayName("desactivarParametro - Debe lanzar excepción cuando parámetro no existe")
    void desactivarParametro_ParametroNoExiste_DebeLanzarExcepcion() {
        // Arrange
        when(parametroRepository.findByCveGpoEmpresaAndCveEmpresaAndCveMedio(CVE_GPO_EMPRESA, CVE_EMPRESA, "INEXISTENTE"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> 
            parametroService.desactivarParametro(CVE_GPO_EMPRESA, CVE_EMPRESA, "INEXISTENTE", USUARIO_PRUEBA))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("Parámetro no encontrado");
    }
}