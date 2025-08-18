package com.financiero.core.repository;

import com.financiero.core.entity.PfinSaldo;
import com.financiero.core.entity.PfinSaldoId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas de integración para PfinSaldoRepository
 * Valida las consultas JPA y la integridad de datos
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@DisplayName("PfinSaldoRepository - Pruebas de integración")
class PfinSaldoRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PfinSaldoRepository saldoRepository;

    private PfinSaldo saldoCapital;
    private PfinSaldo saldoInteres;
    private PfinSaldo saldoOtraCuenta;

    @BeforeEach
    void setUp() {
        // Saldo principal - Cuenta 1001, Concepto CAPITAL
        saldoCapital = new PfinSaldo();
        saldoCapital.setCveGpoEmpresa("001");
        saldoCapital.setCveEmpresa("001");
        saldoCapital.setIdCuenta(1001L);
        saldoCapital.setCveDivisa("MXN");
        saldoCapital.setCveConcepto("CAPITAL");
        saldoCapital.setSaldoActual(new BigDecimal("10000.00"));
        saldoCapital.setSaldoBloqueado(new BigDecimal("1000.00"));
        saldoCapital.setSaldoDisponible(new BigDecimal("9000.00"));
        // saldoCapital.setFCorte(LocalDate.now()); // Método no existe
        // saldoCapital.setNumMovimientos(5); // Método no existe
        saldoCapital.setFhActualizacion(LocalDateTime.now());

        // Saldo interés - Misma cuenta, diferente concepto
        saldoInteres = new PfinSaldo();
        saldoInteres.setCveGpoEmpresa("001");
        saldoInteres.setCveEmpresa("001");
        saldoInteres.setIdCuenta(1001L);
        saldoInteres.setCveDivisa("MXN");
        saldoInteres.setCveConcepto("INTERES");
        saldoInteres.setSaldoActual(new BigDecimal("250.50"));
        saldoInteres.setSaldoBloqueado(BigDecimal.ZERO);
        saldoInteres.setSaldoDisponible(new BigDecimal("250.50"));
        // saldoInteres.setFCorte(LocalDate.now()); // Método no existe
        // saldoInteres.setNumMovimientos(2); // Método no existe
        saldoInteres.setFhActualizacion(LocalDateTime.now());

        // Saldo otra cuenta
        saldoOtraCuenta = new PfinSaldo();
        saldoOtraCuenta.setCveGpoEmpresa("001");
        saldoOtraCuenta.setCveEmpresa("001");
        saldoOtraCuenta.setIdCuenta(1002L);
        saldoOtraCuenta.setCveDivisa("MXN");
        saldoOtraCuenta.setCveConcepto("CAPITAL");
        saldoOtraCuenta.setSaldoActual(new BigDecimal("5000.00"));
        saldoOtraCuenta.setSaldoBloqueado(new BigDecimal("500.00"));
        saldoOtraCuenta.setSaldoDisponible(new BigDecimal("4500.00"));
        // saldoOtraCuenta.setFCorte(LocalDate.now()); // Método no existe
        // saldoOtraCuenta.setNumMovimientos(3); // Método no existe
        saldoOtraCuenta.setFhActualizacion(LocalDateTime.now());

        // Persistir datos de prueba
        entityManager.persistAndFlush(saldoCapital);
        entityManager.persistAndFlush(saldoInteres);
        entityManager.persistAndFlush(saldoOtraCuenta);
    }

    @Test
    @DisplayName("Debe encontrar saldo por clave compuesta")
    void findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto_DebeEncontrarSaldo() {
        // Act
        Optional<PfinSaldo> resultado = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                        "001", "001", 1001L, "MXN", "CAPITAL");

        // Assert
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getSaldoActual()).isEqualTo(new BigDecimal("10000.00"));
        assertThat(resultado.get().getSaldoBloqueado()).isEqualTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Debe retornar vacío cuando no encuentra saldo")
    void findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto_NoExiste_DebeRetornarVacio() {
        // Act
        Optional<PfinSaldo> resultado = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                        "001", "001", 9999L, "USD", "INEXISTENTE");

        // Assert
        assertThat(resultado).isEmpty();
    }

    @Test
    @DisplayName("Debe encontrar todos los saldos de una empresa")
    void findByCveGpoEmpresaAndCveEmpresa_DebeEncontrarTodosSaldos() {
        // Act
        List<PfinSaldo> resultado = saldoRepository.findByCveGpoEmpresaAndCveEmpresa("001", "001");

        // Assert
        assertThat(resultado).hasSize(3);
        assertThat(resultado).extracting(PfinSaldo::getCveConcepto)
                .containsExactlyInAnyOrder("CAPITAL", "INTERES", "CAPITAL");
    }

    @Test
    @DisplayName("Debe calcular suma de saldos por cuenta correctamente")
    void sumSaldosByCuenta_DebeCalcularSumaCorrecta() {
        // Act
        BigDecimal suma = saldoRepository.sumSaldosByCuenta("001", "001", 1001L);

        // Assert - Debe sumar capital (10000) + interés (250.50) = 10250.50
        assertThat(suma).isEqualTo(new BigDecimal("10250.50"));
    }

    @Test
    @DisplayName("Debe actualizar saldo correctamente")
    void save_DebeActualizarSaldoExistente() {
        // Arrange - Modificar saldo existente
        saldoCapital.setSaldoActual(new BigDecimal("12000.00"));
        saldoCapital.setSaldoDisponible(new BigDecimal("11000.00"));
        // saldoCapital.setNumMovimientos(6); // Método no existe

        // Act
        PfinSaldo resultado = saldoRepository.save(saldoCapital);

        // Assert
        assertThat(resultado.getSaldoActual()).isEqualTo(new BigDecimal("12000.00"));
        assertThat(resultado.getSaldoDisponible()).isEqualTo(new BigDecimal("11000.00"));
        // assertThat(resultado.getNumMovimientos()).isEqualTo(6); // Método no existe

        // Verificar que se persistió en la base de datos
        entityManager.flush();
        PfinSaldo saldoPersistido = entityManager.find(PfinSaldo.class, 
                new PfinSaldoId("001", "001", LocalDate.now(), 1001L, "MXN", "CAPITAL"));
        assertThat(saldoPersistido.getSaldoActual()).isEqualTo(new BigDecimal("12000.00"));
    }

    @Test
    @DisplayName("Debe crear nuevo saldo correctamente")
    void save_DebeCrearNuevoSaldo() {
        // Arrange
        PfinSaldo nuevoSaldo = new PfinSaldo();
        nuevoSaldo.setCveGpoEmpresa("001");
        nuevoSaldo.setCveEmpresa("001");
        nuevoSaldo.setIdCuenta(1003L);
        nuevoSaldo.setCveDivisa("USD");
        nuevoSaldo.setCveConcepto("CAPITAL");
        nuevoSaldo.setSaldoActual(new BigDecimal("1000.00"));
        nuevoSaldo.setSaldoBloqueado(BigDecimal.ZERO);
        nuevoSaldo.setSaldoDisponible(new BigDecimal("1000.00"));
        // nuevoSaldo.setFCorte(LocalDate.now()); // Método no existe
        // nuevoSaldo.setNumMovimientos(1); // Método no existe
        nuevoSaldo.setFhActualizacion(LocalDateTime.now());

        // Act
        PfinSaldo resultado = saldoRepository.save(nuevoSaldo);

        // Assert
        assertThat(resultado).isNotNull();
        assertThat(resultado.getIdCuenta()).isEqualTo(1003L);
        assertThat(resultado.getCveDivisa()).isEqualTo("USD");

        // Verificar que existe en la base de datos
        Optional<PfinSaldo> verificacion = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                        "001", "001", 1003L, "USD", "CAPITAL");
        assertThat(verificacion).isPresent();
    }

    @Test
    @DisplayName("Debe eliminar saldo correctamente")
    void delete_DebeEliminarSaldo() {
        // Arrange - Verificar que existe
        assertThat(saldoRepository.findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                "001", "001", 1001L, "MXN", "INTERES")).isPresent();

        // Act
        saldoRepository.delete(saldoInteres);
        entityManager.flush();

        // Assert
        Optional<PfinSaldo> verificacion = saldoRepository
                .findByCveGpoEmpresaAndCveEmpresaAndIdCuentaAndCveDivisaAndCveConcepto(
                        "001", "001", 1001L, "MXN", "INTERES");
        assertThat(verificacion).isEmpty();
    }

    @Test
    @DisplayName("Debe contar registros correctamente")
    void count_DebeContarRegistros() {
        // Act
        long total = saldoRepository.count();

        // Assert
        assertThat(total).isEqualTo(3L);
    }

    @Test
    @DisplayName("Debe validar restricciones de clave primaria")
    void save_ClavesDuplicadas_DebeLanzarExcepcion() {
        // Arrange - Intentar crear saldo con clave duplicada
        PfinSaldo saldoDuplicado = new PfinSaldo();
        saldoDuplicado.setCveGpoEmpresa("001");
        saldoDuplicado.setCveEmpresa("001");
        saldoDuplicado.setIdCuenta(1001L);
        saldoDuplicado.setCveDivisa("MXN");
        saldoDuplicado.setCveConcepto("CAPITAL"); // Misma clave que saldoCapital
        saldoDuplicado.setSaldoActual(new BigDecimal("999.99"));
        saldoDuplicado.setSaldoBloqueado(BigDecimal.ZERO);
        saldoDuplicado.setSaldoDisponible(new BigDecimal("999.99"));
        // saldoDuplicado.setFCorte(LocalDate.now()); // Método no existe
        // saldoDuplicado.setNumMovimientos(0); // Método no existe
        saldoDuplicado.setFhActualizacion(LocalDateTime.now());

        // Act & Assert
        assertThatThrownBy(() -> {
            saldoRepository.save(saldoDuplicado);
            entityManager.flush();
        }).isInstanceOf(Exception.class); // JPA constraint violation exception
    }

    @Test
    @DisplayName("Debe manejar valores nulos en campos opcionales")
    void save_CamposNulosOpcionales_DebeGuardarCorrectamente() {
        // Arrange
        PfinSaldo saldoConNulos = new PfinSaldo();
        saldoConNulos.setCveGpoEmpresa("001");
        saldoConNulos.setCveEmpresa("001");
        saldoConNulos.setIdCuenta(1004L);
        saldoConNulos.setCveDivisa("EUR");
        saldoConNulos.setCveConcepto("CAPITAL");
        saldoConNulos.setSaldoActual(new BigDecimal("500.00"));
        saldoConNulos.setSaldoBloqueado(BigDecimal.ZERO);
        saldoConNulos.setSaldoDisponible(new BigDecimal("500.00"));
        // saldoConNulos.setFCorte(LocalDate.now()); // Método no existe
        // saldoConNulos.setNumMovimientos(0); // Método no existe
        saldoConNulos.setFhActualizacion(LocalDateTime.now());
        // Campos opcionales como null: saldoMinimo, saldoMaximo, etc.

        // Act
        PfinSaldo resultado = saldoRepository.save(saldoConNulos);

        // Assert
        assertThat(resultado).isNotNull();
        // assertThat(resultado.getSaldoMinimo()).isNull(); // Método no existe
        // assertThat(resultado.getSaldoMaximo()).isNull(); // Método no existe
        // assertThat(resultado.getCveUsuarioUltMov()).isNull(); // Método no existe
    }
}