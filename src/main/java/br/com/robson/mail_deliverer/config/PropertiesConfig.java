package br.com.robson.mail_deliverer.config;

import br.com.robson.mail_deliverer.config.properties.SmtpProperties;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@AllArgsConstructor
public class PropertiesConfig {

    private final SecretManagerConfiguration secretManagerConfiguration;

    @Bean
    public SmtpProperties getSmtpProperties() throws IOException {
        return secretManagerConfiguration.getSecretProperties("smtp-secret", SmtpProperties.class);
    }
}
