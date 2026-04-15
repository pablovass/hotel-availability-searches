package com.pablovallejos.hotel.searches;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;

@EmbeddedKafka(partitions = 1)
@SpringBootTest
class ApplicationTests {

	@Test
	void contextLoads() {
	}

}
