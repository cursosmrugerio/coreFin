package com.financiero.core.service;

import com.financiero.core.entity.*;
import com.financiero.core.exception.CoreFinancieroException;
import com.financiero.core.repository.*;
import com.financiero.core.repository.PfinCatOperacionConceptoRepositoryMinimal;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para PreMovimientoService
 * Valida la lógica de negocio para creación y procesamiento de pre-movimientos
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PreMovimientoService - Pruebas unitarias")
class PreMovimientoServiceTest {

    @Mock
    private PfinPreMovimientoRepository preMovimientoRepository;
    
    @Mock
    private PfinPreMovimientoDetRepository preMovimientoDetRepository;
    
    @Mock
    private PfinCatOperacionRepository operacionRepository;
    
    @Mock
    private PfinCatConceptoRepository conceptoRepository;
    
    @Mock
    private PfinCatOperacionConceptoRepositoryMinimal operacionConceptoRepository;
    
    @Mock
    private PfinDiaLiquidacionRepository diaLiquidacionRepository;
    
    @Mock
    private SaldoService saldoService;

    @InjectMocks
    private PreMovimientoService preMovimientoService;

    private PfinPreMovimiento preMovimiento;
    private PfinCatOperacion operacionDeposito;
    private PfinCatConcepto conceptoCapital;
    private PfinDiaLiquidacion diaHabil;

    @BeforeEach
    void setUp() {
        // Pre-movimiento de prueba
        preMovimiento = new PfinPreMovimiento();
        preMovimiento.setCveGpoEmpresa("001");
        preMovimiento.setCveEmpresa("001");
        preMovimiento.setIdPreMovimiento(1L);
        preMovimiento.setIdCuenta(1001L);
        preMovimiento.setCveOperacion("DEPOSITO");
        preMovimiento.setCveDivisa("MXN");
        preMovimiento.setImpNeto(new BigDecimal("5000.00"));
        preMovimiento.setFOperacion(LocalDate.now());
        preMovimiento.setFLiquidacion(LocalDate.now());
        preMovimiento.setSitPreMovimiento("NP");
        preMovimiento.setCveUsuario("TEST_USER");
        preMovimiento.setTxReferencia("REF-001");
        preMovimiento.setFhRegistro(LocalDateTime.now());

        // Operación de depósito
        operacionDeposito = new PfinCatOperacion();
        operacionDeposito.setCveGpoEmpresa("001");
        operacionDeposito.setCveEmpresa("001");
        operacionDeposito.setCveOperacion("DEPOSITO");
        operacionDeposito.setDescOperacion("Depósito de efectivo");
        operacionDeposito.setCveTipOperacion("I"); // Ingreso
        operacionDeposito.setBActivo("S");

        // Concepto capital
        conceptoCapital = new PfinCatConcepto();
        conceptoCapital.setCveGpoEmpresa("001");
        conceptoCapital.setCveEmpresa("001");
        conceptoCapital.setCveConcepto("CAPITAL");
        conceptoCapital.setDescConcepto("Capital principal");
        conceptoCapital.setTipoConcepto("PRINCIPAL");
        conceptoCapital.setBActivo("S");

        // Día hábil
        diaHabil = new PfinDiaLiquidacion();
        diaHabil.setCveGpoEmpresa("001");
        diaHabil.setCveEmpresa("001");
        diaHabil.setFecha(LocalDate.now());
        diaHabil.setEsHabil(true);
        diaHabil.setActivo(true);
    }

    @Test
    @DisplayName("Debe crear pre-movimiento exitosamente con datos válidos")
    void crearPreMovimiento_ConDatosValidos_DebeCrearExitosamente() {
        // Arrange
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(eq("001"), eq("001"), eq("DEPOSITO")))
                .thenReturn(Optional.of(operacionDeposito));
        when(diaLiquidacionRepository.findByCveGpoEmpresaAndCveEmpresaAndFecha(eq("001"), eq("001"), any()))
                .thenReturn(Optional.of(diaHabil));
        when(preMovimientoRepository.findNextId(eq("001"), eq("001"))).thenReturn(2L);
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimiento);

        // Act
        PfinPreMovimiento resultado = preMovimientoService.crearPreMovimiento("001", "001", preMovimiento);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getSitPreMovimiento()).isEqualTo("NP");
        verify(preMovimientoRepository).save(argThat(pm -> 
            pm.getIdPreMovimiento().equals(2L) &&
            pm.getSitPreMovimiento().equals("NP") &&
            pm.getFhRegistro() != null
        ));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la operación no existe")
    void crearPreMovimiento_OperacionInexistente_DebeLanzarExcepcion() {
        // Arrange
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(eq("001"), eq("001"), eq("INEXISTENTE")))
                .thenReturn(Optional.empty());

        preMovimiento.setCveOperacion("INEXISTENTE");

        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento("001", "001", preMovimiento))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("Operación no válida");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando la fecha de liquidación no es día hábil")
    void crearPreMovimiento_FechaNoHabil_DebeLanzarExcepcion() {
        // Arrange
        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(eq("001"), eq("001"), eq("DEPOSITO")))
                .thenReturn(Optional.of(operacionDeposito));
        when(diaLiquidacionRepository.findByCveGpoEmpresaAndCveEmpresaAndFecha(eq("001"), eq("001"), any()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento("001", "001", preMovimiento))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("Fecha de liquidación no es día hábil");
    }

    @Test
    @DisplayName("Debe validar que la fecha de liquidación no sea anterior a la fecha de operación")
    void crearPreMovimiento_FechaLiquidacionAnterior_DebeLanzarExcepcion() {
        // Arrange
        preMovimiento.setFOperacion(LocalDate.now());
        preMovimiento.setFLiquidacion(LocalDate.now().minusDays(1)); // Día anterior

        when(operacionRepository.findByCveGpoEmpresaAndCveEmpresaAndCveOperacion(eq("001"), eq("001"), eq("DEPOSITO")))
                .thenReturn(Optional.of(operacionDeposito));

        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento("001", "001", preMovimiento))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("Fecha de liquidación no puede ser anterior a la fecha de operación");
    }

    @Test
    @DisplayName("Debe cambiar estado de NP a PV exitosamente")
    void cambiarEstado_DeNPaPV_DebeActualizarExitosamente() {
        // Arrange
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimiento);

        // Act
        PfinPreMovimiento resultado = preMovimientoService.cambiarEstado("001", "001", 1L, "PV", "TEST_USER");

        // Assert
        assertThat(resultado.getSitPreMovimiento()).isEqualTo("PV");
        verify(preMovimientoRepository).save(argThat(pm -> 
            pm.getSitPreMovimiento().equals("PV") &&
            pm.getFhActivacion() != null
        ));
    }

    @Test
    @DisplayName("Debe lanzar excepción al intentar transición inválida")
    void cambiarEstado_TransicionInvalida_DebeLanzarExcepcion() {
        // Arrange
        preMovimiento.setSitPreMovimiento("CA"); // Cancelado
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));

        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.cambiarEstado("001", "001", 1L, "PR", "TEST_USER"))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("Transición de estado no válida");
    }

    @Test
    @DisplayName("Debe cancelar pre-movimiento exitosamente")
    void cancelarPreMovimiento_DebeMarcarComoCancelado() {
        // Arrange
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));
        when(preMovimientoRepository.save(any(PfinPreMovimiento.class))).thenReturn(preMovimiento);

        // Act
        PfinPreMovimiento resultado = preMovimientoService.cancelarPreMovimiento(
                "001", "001", 1L, "ADMIN_USER", "Cancelación por solicitud del cliente");

        // Assert
        verify(preMovimientoRepository).save(argThat(pm -> 
            pm.getSitPreMovimiento().equals("CA") &&
            pm.getCveUsuarioCancela().equals("ADMIN_USER")
        ));
    }

    @Test
    @DisplayName("Debe agregar concepto al pre-movimiento")
    void agregarConcepto_DebeAgregarCorrectamente() {
        // Arrange
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));
        when(conceptoRepository.findByCveGpoEmpresaAndCveEmpresaAndCveConcepto(eq("001"), eq("001"), eq("CAPITAL")))
                .thenReturn(Optional.of(conceptoCapital));

        PfinPreMovimientoDet concepto = new PfinPreMovimientoDet();
        concepto.setCveGpoEmpresa("001");
        concepto.setCveEmpresa("001");
        concepto.setIdPreMovimiento(1L);
        concepto.setCveConcepto("CAPITAL");
        concepto.setImpConcepto(new BigDecimal("5000.00"));
        concepto.setCveUsuarioCreacion("TEST_USER");

        when(preMovimientoDetRepository.save(any(PfinPreMovimientoDet.class))).thenReturn(concepto);

        // Act
        PfinPreMovimientoDet resultado = preMovimientoService.agregarConcepto("001", "001", 1L, concepto);

        // Assert
        assertThat(resultado).isNotNull();
        verify(preMovimientoDetRepository).save(argThat(det -> 
            det.getCveConcepto().equals("CAPITAL") &&
            det.getImpConcepto().equals(new BigDecimal("5000.00"))
        ));
    }

    @Test
    @DisplayName("Debe obtener pre-movimientos pendientes correctamente")
    void obtenerPendientesDeProcesamientos_DebeRetornarListaFiltrada() {
        // Arrange
        List<PfinPreMovimiento> pendientes = Arrays.asList(preMovimiento);
        when(preMovimientoRepository.findPendientesDeProcesamientos(eq("001"), eq("001"))).thenReturn(pendientes);

        // Act
        List<PfinPreMovimiento> resultado = preMovimientoService.obtenerPendientesDeProcesamientos("001", "001");

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getSitPreMovimiento()).isEqualTo("NP");
    }

    @Test
    @DisplayName("Debe validar consistencia de conceptos correctamente")
    void validarConsistenciaConceptos_ConceptosConsistentes_DebeRetornarTrue() {
        // Arrange
        PfinPreMovimientoDet detalle = new PfinPreMovimientoDet();
        detalle.setImpConcepto(new BigDecimal("5000.00"));
        detalle.setCveConcepto("CAPITAL");
        
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));
        when(preMovimientoDetRepository.findByPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Arrays.asList(detalle));

        // Act
        boolean resultado = preMovimientoService.validarConsistenciaConceptos("001", "001", 1L);

        // Assert
        assertThat(resultado).isTrue();
    }

    @Test
    @DisplayName("Debe detectar inconsistencia cuando los conceptos no suman el total")
    void validarConsistenciaConceptos_ConceptosInconsistentes_DebeRetornarFalse() {
        // Arrange
        PfinPreMovimientoDet detalle = new PfinPreMovimientoDet();
        detalle.setImpConcepto(new BigDecimal("3000.00")); // No coincide con el total de 5000
        detalle.setCveConcepto("CAPITAL");
        
        when(preMovimientoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Optional.of(preMovimiento));
        when(preMovimientoDetRepository.findByPreMovimiento(eq("001"), eq("001"), eq(1L)))
                .thenReturn(Arrays.asList(detalle));

        // Act
        boolean resultado = preMovimientoService.validarConsistenciaConceptos("001", "001", 1L);

        // Assert
        assertThat(resultado).isFalse();
    }

    @Test
    @DisplayName("Debe lanzar excepción con parámetros nulos")
    void crearPreMovimiento_ParametrosNulos_DebeLanzarExcepcion() {
        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento(null, "001", preMovimiento))
            .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento("001", "001", null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Debe validar que el importe neto sea positivo")
    void crearPreMovimiento_ImporteNegativo_DebeLanzarExcepcion() {
        // Arrange
        preMovimiento.setImpNeto(new BigDecimal("-1000.00"));

        // Act & Assert
        assertThatThrownBy(() -> 
            preMovimientoService.crearPreMovimiento("001", "001", preMovimiento))
            .isInstanceOf(CoreFinancieroException.class)
            .hasMessageContaining("El importe neto debe ser positivo");
    }
}