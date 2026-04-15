package com.pablovallejos.hotel.searches.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Configuración de Hilos Virtuales (Java 21).
 * Provee un executor nombrado respaldado por Hilos Virtuales para operaciones {@code @Async}.
 *
 */
@Configuration
@EnableAsync
public class VirtualThreadConfig {

    /**
     * Executor de Hilos Virtuales utilizado por el consumidor Kafka para persistir búsquedas
     * sin bloquear hilos de plataforma.
     *
     * @return executor respaldado por hilos virtuales de Java 21
     */
    @Bean("virtualThreadExecutor")
    public Executor virtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
