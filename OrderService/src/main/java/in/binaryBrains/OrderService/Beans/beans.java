package in.binaryBrains.OrderService.Beans;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class beans {
    @Bean
    RestTemplate getRest(){
        return new RestTemplate();
    }
}
