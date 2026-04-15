package com.pablovallejos.hotel.searches.application.port.in.command;

import java.time.LocalDate;
import java.util.List;

public record RegisterSearchCommand(
        String hotelId,
        LocalDate checkIn,
        LocalDate checkOut,
        List<Integer> ages) {
    public RegisterSearchCommand {
        ages = ages != null ? List.copyOf(ages) : List.of();
    }
}
