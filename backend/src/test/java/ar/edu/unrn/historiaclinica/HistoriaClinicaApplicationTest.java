package ar.edu.unrn.historiaclinica;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class HistoriaClinicaApplicationTest {
    @Test
    void mainDelegaEnSpringBoot() {
        String[] args = {};
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            HistoriaClinicaApplication.main(args);
            spring.verify(() -> SpringApplication.run(HistoriaClinicaApplication.class, args));
        }
    }
}
