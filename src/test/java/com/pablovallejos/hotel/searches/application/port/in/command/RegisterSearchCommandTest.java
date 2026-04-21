package com.pablovallejos.hotel.searches.application.port.in.command;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegisterSearchCommandTest {

    @Test
    @DisplayName("Debe crear un comando válido y asegurar inmutabilidad de edades")
    void shouldCreateValidCommand() {
        List<Integer> ages = List.of(25, 30);
        RegisterSearchCommand command = new RegisterSearchCommand(
                "hotel-1",
                LocalDate.now(),
                LocalDate.now().plusDays(1),
                ages);

        List<Integer> commandAges = command.ages();
        assertAll("Propiedades del comando",
            () -> assertThat(command.hotelId()).isEqualTo("hotel-1"),
            () -> assertThat(command.ages()).containsExactly(25, 30),
            () -> assertThatThrownBy(() -> commandAges.add(40))
                    .isInstanceOf(UnsupportedOperationException.class)
        );
    }

    @Test
    @DisplayName("Debe inicializar lista vacía si las edades son null")
    void shouldHandleNullAges() {
        RegisterSearchCommand command = new RegisterSearchCommand(
                "hotel-1",
                LocalDate.now(),
                LocalDate.now().plusDays(1),
                null);

        assertThat(command.ages()).isNotNull().isEmpty();
    }
}