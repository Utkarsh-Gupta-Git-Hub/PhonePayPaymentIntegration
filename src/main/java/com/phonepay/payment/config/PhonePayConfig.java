package com.phonepay.payment.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.phonepe.sdk.pg.Env;
import com.phonepe.sdk.pg.payments.v2.StandardCheckoutClient;




@Configuration
public class PhonePayConfig {
   
   
 @Value("${phonepe.clientId}")
private String clientId;

@Value("${phonepe.clientSecret}")
private String secretKey;

@Value("${phonepe.clientVersion}")
private Integer clientVersion;

@Value("${phonepe.env}")
private Env env;
    @Bean
    public StandardCheckoutClient standardCheckoutClient() {
        return StandardCheckoutClient.getInstance(clientId,secretKey,clientVersion,env);
}
}
