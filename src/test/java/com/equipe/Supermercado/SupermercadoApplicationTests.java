package com.equipe.Supermercado;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Usa um banco H2 em memória, para não mexer nos dados reais do arquivo dados_supermercado
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:teste_supermercado;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SupermercadoApplicationTests {

	@Test
	void contextLoads() {
	}

}
