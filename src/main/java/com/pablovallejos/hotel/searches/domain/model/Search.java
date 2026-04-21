package com.pablovallejos.hotel.searches.domain.model;

import com.pablovallejos.hotel.searches.domain.exception.AdultRequiredException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidAgeException;
import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class Search {

    private final String searchId;
    private final String hotelId;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final List<Integer> ages;

    public Search(String searchId, String hotelId, LocalDate checkIn, LocalDate checkOut, List<Integer> ages) {
        validateDates(checkIn, checkOut);
        validateAges(ages);
        validateAdultPresence(ages);
        this.searchId = searchId;
        this.hotelId = hotelId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.ages = List.copyOf(ages);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn != null && checkOut != null && !checkIn.isBefore(checkOut)) {
            throw new InvalidCheckInDateException();
        }
    }

    private void validateAges(List<Integer> ages) {
        if (ages != null && ages.stream().anyMatch(age -> age < 0)) {
            throw new InvalidAgeException();
        }
    }

    private void validateAdultPresence(List<Integer> ages) {
        if (ages == null || ages.isEmpty() || ages.stream().noneMatch(age -> age >= 18)) {
            throw new AdultRequiredException();
        }
    }
}
