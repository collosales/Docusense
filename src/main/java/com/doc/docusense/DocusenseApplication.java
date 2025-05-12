package com.doc.docusense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.doc.docusense.commons")
@EnableJpaRepositories("com.doc.docusense.repos")


public class DocusenseApplication {

	public static void main(String[] args) {
		SpringApplication.run(DocusenseApplication.class, args);
	}

}
