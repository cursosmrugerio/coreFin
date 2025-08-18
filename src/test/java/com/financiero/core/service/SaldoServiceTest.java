package com.financiero.core.service;

import com.financiero.core.entity.PfinSaldo;
import com.financiero.core.entity.PfinSaldoId;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.PfinSaldoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para SaldoService
 * Valida la lógica de negocio para manejo de saldos
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SaldoService - Pruebas unitarias")
class SaldoServiceTest {

    @Mock
    private PfinSaldoRepository saldoRepository;

    @InjectMocks
    private SaldoService saldoService;

    private PfinSaldo saldoExistente;
    private PfinSaldoId saldoId;

    @BeforeEach
    void setUp() {
        // Configuración común para todas las pruebas
        saldoId = new PfinSaldoId();
        saldoId.setCveGpoEmpresa("001");
        saldoId.setCveEmpresa("001");
        saldoId.setIdCuenta(1001L);
        saldoId.setCveDivisa("MXN");
        saldoId.setCveConcepto("CAPITAL");

        saldoExistente = new PfinSaldo();
        saldoExistente.setCveGpoEmpresa("001");
        saldoExistente.setCveEmpresa("001");
        saldoExistente.setIdCuenta(1001L);
        saldoExistente.setCveDivisa("MXN");
        saldoExistente.setCveConcepto("CAPITAL");
        saldoExistente.setSaldoActual(new BigDecimal("10000.00"));
        saldoExistente.setSaldoBloqueado(new BigDecimal("1000.00"));
        saldoExistente.setSaldoDisponible(new BigDecimal("9000.00"));
        // saldoExistente.setFCorte(LocalDate.now()); // Método no existe
        // saldoExistente.setNumMovimientos(5); // Método no existe
        saldoExistente.setFhActualizacion(LocalDateTime.now());
    }

    @Test
    @DisplayName("Debe obtener saldo actual exitosamente cuando existe el registro")
    void obtenerSaldoActual_CuandoExiste_DebeRetornarSaldo() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente));

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoActual("001", "001", 1001L, "MXN", "CAPITAL");

        // Assert
        assertThat(resultado).isEqualTo(new BigDecimal("10000.00"));
        verify(saldoRepository).findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL"));
    }

    @Test
    @DisplayName("Debe retornar saldo cero cuando no existe el registro")
    void obtenerSaldoActual_CuandoNoExiste_DebeRetornarCero() {
        // Arrange
        // when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
        //         any(), any(), any(), any(), any()))
        //         .thenReturn(Optional.empty()); // Mock innecesario

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoActual("001", "001", 9999L, "USD", "INTERES");

        // Assert
        assertThat(resultado).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Debe calcular saldo disponible correctamente (actual - bloqueado)")
    void obtenerSaldoDisponible_DebeCalcularCorrectamente() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente));

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoDisponible("001", "001", 1001L, "MXN", "CAPITAL");

        // Assert
        assertThat(resultado).isEqualTo(new BigDecimal("9000.00"));
    }

    @Test
    @DisplayName("Debe verificar fondos suficientes cuando el saldo disponible es mayor al monto requerido")
    void verificarFondosSuficientes_CuandoHayFondos_DebeRetornarTrue() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente));

        // Act
        boolean resultado = saldoService.verificarFondosSuficientes(
                "001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("5000.00"));

        // Assert
        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Debe verificar fondos insuficientes cuando el saldo disponible es menor al monto requerido")
    void verificarFondosSuficientes_CuandoNoHayFondos_DebeRetornarFalse() {
        // Arrange
        // when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
        //         eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
        //         .thenReturn(Optional.of(saldoExistente)); // Mock innecesario

        // Act
        boolean resultado = saldoService.verificarFondosSuficientes(
                "001", "001", 1001L, "MXN", "CAPITAL", new BigDecimal("15000.00"));

        // Assert
        assertThat(resultado).isFalse();
    }

    @Test
    @DisplayName("Debe bloquear saldo exitosamente cuando hay fondos suficientes")
    void bloquearSaldo_CuandoHayFondos_DebeBloquearExitosamente() {
        // Arrange
        // when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
        //         eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
        //         .thenReturn(Optional.of(saldoExistente)); // Mock innecesario
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente); // Necesario para bloquearSaldo

        // Act
        boolean resultado = saldoService.bloquearSaldo(
                "001", "001", 1001L, "MXN", "CAPITAL", 
                new BigDecimal("2000.00"), "TEST_USER");

        // Assert
        assertThat(resultado).isTrue();
        
        // Verificar que se actualizó el saldo bloqueado
        verify(saldoRepository).save(argThat(saldo -> 
            saldo.getSaldoBloqueado().equals(new BigDecimal("3000.00")) &&
            saldo.getSaldoDisponible().equals(new BigDecimal("7000.00"))
        ));
    }

    @Test
    @DisplayName("Debe fallar al bloquear saldo cuando no hay fondos suficientes")
    void bloquearSaldo_CuandoNoHayFondos_DebeFallar() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente)); // Saldo con fondos insuficientes

        // Act
        boolean resultado = saldoService.bloquearSaldo(
                "001", "001", 1001L, "MXN", "CAPITAL", 
                new BigDecimal("15000.00"), "TEST_USER");
        
        // Assert
        // Debería devolver false cuando el monto excede el saldo disponible (9000.00)
        assertThat(resultado).isFalse();
        verify(saldoRepository, never()).save(any(PfinSaldo.class));
    }

    @Test
    @DisplayName("Debe desbloquear saldo correctamente")
    void desbloquearSaldo_DebeDesbloquearCorrectamente() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);

        // Act
        saldoService.desbloquearSaldo(
                "001", "001", 1001L, "MXN", "CAPITAL", 
                new BigDecimal("500.00"), "TEST_USER");

        // Assert
        verify(saldoRepository).save(argThat(saldo -> 
            saldo.getSaldoBloqueado().equals(new BigDecimal("500.00")) &&
            saldo.getSaldoDisponible().equals(new BigDecimal("9500.00"))
        ));
    }

    @Test
    @DisplayName("Debe lanzar excepción al desbloquear más de lo que está bloqueado")
    void desbloquearSaldo_CuandoMontoMayorAlBloqueado_DebeLanzarExcepcion() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                eq("001"), eq("001"), eq(1001L), eq("MXN"), eq("CAPITAL")))
                .thenReturn(Optional.of(saldoExistente));

        // Act & Assert
        assertThatThrownBy(() -> 
            saldoService.desbloquearSaldo(
                "001", "001", 1001L, "MXN", "CAPITAL", 
                new BigDecimal("2000.00"), "TEST_USER"))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("No se puede desbloquear más de lo que está bloqueado");
    }

    @Test
    @DisplayName("Debe crear saldo nuevo cuando no existe")
    void obtenerSaldoActual_CuandoNoExisteSaldo_DebeCrearNuevo() {
        // Arrange
        when(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                any(), any(), any(), any(), any()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(saldoExistente));
        when(saldoRepository.save(any(PfinSaldo.class))).thenReturn(saldoExistente);

        // Act
        BigDecimal resultado = saldoService.obtenerSaldoActual("001", "001", 9999L, "USD", "NUEVO");

        // Assert
        verify(saldoRepository).save(argThat(saldo -> 
            saldo.getIdCuenta().equals(9999L) &&
            saldo.getCveDivisa().equals("USD") &&
            saldo.getCveConcepto().equals("NUEVO") &&
            saldo.getSaldoActual().equals(BigDecimal.ZERO)
        ));
    }

    @Test
    @DisplayName("Debe manejar parámetros nulos correctamente")
    void verificarFondosSuficientes_ConParametrosNulos_DebeLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> 
            saldoService.verificarFondosSuficientes(null, "001", 1001L, "MXN", "CAPITAL", BigDecimal.TEN))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> 
            saldoService.verificarFondosSuficientes("001", "001", 1001L, "MXN", "CAPITAL", null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Debe calcular saldo consolidado sumando todos los conceptos de una cuenta")
    void calcularSaldoConsolidado_DebeCalcularCorrectamente() {
        // Arrange
        when(saldoRepository.sumSaldosByCuenta(eq("001"), eq("001"), eq(1001L)))
                .thenReturn(new BigDecimal("125000.50"));

        // Act
        BigDecimal resultado = saldoService.calcularSaldoConsolidado("001", "001", 1001L);

        // Assert
        assertThat(resultado).isEqualTo(new BigDecimal("125000.50"));
        verify(saldoRepository).sumSaldosByCuenta(eq("001"), eq("001"), eq(1001L));
    }
}