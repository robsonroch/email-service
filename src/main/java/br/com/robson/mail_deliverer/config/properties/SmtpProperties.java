package br.com.robson.mail_deliverer.config.properties;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SmtpProperties {
    private String host;
    private int port;
    private String username;
    private String password;
}
