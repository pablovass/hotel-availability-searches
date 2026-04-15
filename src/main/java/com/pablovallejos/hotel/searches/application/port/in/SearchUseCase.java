package com.pablovallejos.hotel.searches.application.port.in;

import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;

public interface SearchUseCase {
    String registerSearch(RegisterSearchCommand command);
}
