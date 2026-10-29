package com.tysiac;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Kontekst aplikacji startuje: migracje Liquibase przechodzą, a encje zgadzają się ze schematem.
@SpringBootTest
@ActiveProfiles("test")
class TysiacApplicationTests {

	@Test
	void contextLoads() {
	}

}
