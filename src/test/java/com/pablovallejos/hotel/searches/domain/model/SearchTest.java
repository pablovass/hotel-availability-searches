package com.pablovallejos.hotel.searches.domain.model;

import com.pablovallejos.hotel.searches.domain.exception.AdultRequiredException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidAgeException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;

class SearchTest {

    @Test
    @DisplayName("Debe crear una Search válida con al menos un adulto")
    void shouldCreateValidSearchWithAdult() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(5);
        List<Integer> ages = List.of(30, 5); // Adulto y niño

        Search search = new Search("id-123", "hotel-abc", checkIn, checkOut, ages);

        assertThat(search.getSearchId()).isEqualTo("id-123");
        assertThat(search.getAges()).containsExactly(30, 5);
    }

    @Test
    @DisplayName("Debe lanzar AdultRequiredException si no hay mayores de 18")
    void shouldThrowExceptionWhenNoAdultIsPresent() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(5);
        List<Integer> onlyChildren = List.of(5, 12, 17);

        assertThatThrownBy(() -> new Search("id", "hotel", checkIn, checkOut, onlyChildren))
                .isInstanceOf(AdultRequiredException.class);
    }

    @Test
    @DisplayName("Debe lanzar InvalidCheckInDateException si checkIn es igual a checkOut")
    void shouldThrowExceptionWhenDatesAreSame() {
        LocalDate date = LocalDate.now().plusDays(1);
        List<Integer> ages = List.of(30);
        assertThatThrownBy(() -> new Search("id", "hotel", date, date, ages))
                .isInstanceOf(InvalidCheckInDateException.class);
    }

    @Test
    @DisplayName("Debe crear lista vacía pero fallar por falta de adultos si se pasa lista vacía o null")
    void shouldFailWhenAgesAreEmptyOrNull() {
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(1);
        assertThatThrownBy(() -> new Search("id", "h", checkIn, checkOut, null))
                .isInstanceOf(AdultRequiredException.class);

        List<Integer> emptyAges = List.of();
        assertThatThrownBy(() -> new Search("id", "h", checkIn, checkOut, emptyAges))
                .isInstanceOf(AdultRequiredException.class);
    }

    @Test
    @DisplayName("No debe fallar la validación de fechas si alguna es null")
    void shouldNotFailDateValidationWhenOneIsMissing() {
        assertThatCode(() -> new Search("id", "h", null, LocalDate.now(), List.of(30)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Debe asegurar inmutabilidad de la lista de edades")
    void shouldEnsureAgesImmutability() {
        List<Integer> originalAges = new java.util.ArrayList<>();
        originalAges.add(25);
        Search search = new Search("id", "h", LocalDate.now(), LocalDate.now().plusDays(1), originalAges);

        List<Integer> searchAges = search.getAges();
        assertThatThrownBy(() -> searchAges.add(30))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Debe lanzar InvalidAgeException si alguna edad es negativa")
    void shouldThrowExceptionWhenAgeIsNegative() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(5);
        List<Integer> invalidAges = List.of(30, -1);

        assertThatThrownBy(() -> new Search("id", "hotel", checkIn, checkOut, invalidAges))
                .isInstanceOf(InvalidAgeException.class)
                .hasMessage("La edad de los viajeros no puede ser negativa.");
    }
}