package com.free.lancing.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // 👈 This forces Spring to use application-test.yml
class FreeLancingDemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
