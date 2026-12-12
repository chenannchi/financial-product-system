package com.esun.backend;

import com.esun.financial.BackendApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
		classes = BackendApplication.class,
		properties = {
				"spring.datasource.password=test",
				"spring.datasource.hikari.initialization-fail-timeout=-1"
		}
)
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
