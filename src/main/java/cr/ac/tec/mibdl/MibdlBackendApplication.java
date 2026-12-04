package cr.ac.tec.mibdl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
<<<<<<< HEAD

@SpringBootApplication
public class MibdlBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MibdlBackendApplication.class, args);
    }
}
=======
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class MibdlBackendApplication implements WebMvcConfigurer {
	
	public static void main(String[] args) {
		SpringApplication.run(MibdlBackendApplication.class, args);
	}

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
				.allowedOrigins("*")
				.allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
				.allowedHeaders("*");
	}

}
>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
