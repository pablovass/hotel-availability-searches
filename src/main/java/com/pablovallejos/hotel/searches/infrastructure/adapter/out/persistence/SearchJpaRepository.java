package com.pablovallejos.hotel.searches.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface SearchJpaRepository extends JpaRepository<SearchEntity, String> {

        /**
         * Cuenta búsquedas con el mismo hotelId, checkIn, checkOut y ages (en el mismo
         * orden).
         * La columna {@code ages} almacena el JSON serializado, por lo que la
         * comparación
         */
        @Query("SELECT COUNT(s) FROM SearchEntity s WHERE s.hotelId = :hotelId " +
                        "AND s.checkIn = :checkIn AND s.checkOut = :checkOut AND s.ages = :ages")
        long countByHotelIdAndCheckInAndCheckOutAndAges(
                        @Param("hotelId") String hotelId,
                        @Param("checkIn") LocalDate checkIn,
                        @Param("checkOut") LocalDate checkOut,
                        @Param("ages") String ages);
}
