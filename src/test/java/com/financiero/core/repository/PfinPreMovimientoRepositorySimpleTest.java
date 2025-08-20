package com.financiero.core.repository;

import com.financiero.core.entity.PfinPreMovimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("PfinPreMovimiento Repository Simple Tests")
class PfinPreMovimientoRepositorySimpleTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PfinPreMovimientoRepository preMovimientoRepository;

    private PfinPreMovimiento preMovimientoTest;

    @BeforeEach
    void setUp() {
        preMovimientoTest = new PfinPreMovimiento();
        preMovimientoTest.setCveGpoEmpresa("001");
        preMovimientoTest.setCveEmpresa("001");
        preMovimientoTest.setIdCuenta(100001L);
        preMovimientoTest.setCveOperacion("FACTURA_VENTA");
        preMovimientoTest.setImpNeto(new BigDecimal("11600.00"));
        preMovimientoTest.setFOperacion(LocalDate.of(2024, 8, 15));
        preMovimientoTest.setFLiquidacion(LocalDate.of(2024, 8, 20));
        preMovimientoTest.setSitPreMovimiento("NP");
        preMovimientoTest.setCveUsuario("TEST_USER");
        preMovimientoTest.setFhRegistro(LocalDateTime.now());
    }

    @Test
    @DisplayName("Debe guardar pre-movimiento correctamente")
    void save_DebeGuardarPreMovimiento() {
        // Act
        PfinPreMovimiento resultado = preMovimientoRepository.save(preMovimientoTest);

        // Assert
        assertThat(resultado.getIdPreMovimiento()).isNotNull();
        assertThat(resultado.getCveOperacion()).isEqualTo("FACTURA_VENTA");
        assertThat(resultado.getImpNeto()).isEqualTo(new BigDecimal("11600.00"));
        assertThat(resultado.getSitPreMovimiento()).isEqualTo("NP");
    }

    @Test
    @DisplayName("Debe encontrar pre-movimientos por empresa")
    void findByCveGpoEmpresaAndCveEmpresa_DebeEncontrarPreMovimientos() {
        // Arrange
        entityManager.persistAndFlush(preMovimientoTest);

        // Act
        List<PfinPreMovimiento> resultado = preMovimientoRepository
                .findByCveGpoEmpresaAndCveEmpresa("001", "001");

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCveOperacion()).isEqualTo("FACTURA_VENTA");
    }

    @Test
    @DisplayName("Debe encontrar pre-movimiento específico por ID")
    void findByIdSpecific_DebeEncontrarPreMovimientoEspecifico() {
        // Arrange
        PfinPreMovimiento guardado = entityManager.persistAndFlush(preMovimientoTest);
        
        // Act
        Optional<PfinPreMovimiento> resultado = preMovimientoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento("001", "001", guardado.getIdPreMovimiento());

        // Assert
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getCveOperacion()).isEqualTo("FACTURA_VENTA");
        assertThat(resultado.get().getImpNeto()).isEqualTo(new BigDecimal("11600.00"));
    }

    @Test
    @DisplayName("Debe generar siguiente ID correctamente")
    void findNextId_DebeGenerarSiguienteID() {
        // Arrange
        entityManager.persistAndFlush(preMovimientoTest);

        // Act
        Long nextId = preMovimientoRepository.findNextId("001", "001");

        // Assert
        assertThat(nextId).isNotNull();
        assertThat(nextId).isGreaterThan(0L);
    }

    @Test
    @DisplayName("Debe encontrar pre-movimientos no procesados")
    void findNoProcesados_DebeEncontrarNoProcesados() {
        // Arrange
        entityManager.persistAndFlush(preMovimientoTest);

        // Act
        List<PfinPreMovimiento> resultado = preMovimientoRepository
                .findNoProcesados("001", "001");

        // Assert
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getSitPreMovimiento()).isEqualTo("NP");
    }

    @Test
    @DisplayName("Debe contar por estado correctamente")
    void countByEstado_DebeContarPorEstado() {
        // Arrange
        entityManager.persistAndFlush(preMovimientoTest);

        // Act
        Long count = preMovimientoRepository.countByEstado("001", "001", "NP");

        // Assert
        assertThat(count).isEqualTo(1L);
    }

    @Test
    @DisplayName("Debe sumar importes por estado")
    void sumImportesByEstado_DebeSumarImportes() {
        // Arrange
        entityManager.persistAndFlush(preMovimientoTest);

        // Act
        BigDecimal suma = preMovimientoRepository.sumImportesByEstado("001", "001", "NP");

        // Assert
        assertThat(suma).isEqualTo(new BigDecimal("11600.00"));
    }

    @Test
    @DisplayName("Debe manejar consulta de pre-movimiento inexistente")
    void findByIdInexistente_DebeRetornarEmpty() {
        // Act
        Optional<PfinPreMovimiento> resultado = preMovimientoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdPreMovimiento("001", "001", 99999L);

        // Assert
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Debe actualizar estado de pre-movimiento")
    void update_DebeActualizarEstado() {
        // Arrange
        PfinPreMovimiento guardado = preMovimientoRepository.save(preMovimientoTest);
        
        // Act
        guardado.setSitPreMovimiento("PV");
        PfinPreMovimiento actualizado = preMovimientoRepository.save(guardado);

        // Assert
        assertThat(actualizado.getSitPreMovimiento()).isEqualTo("PV");
    }
}