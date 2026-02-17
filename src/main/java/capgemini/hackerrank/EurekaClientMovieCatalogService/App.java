package capgemini.hackerrank.EurekaClientMovieCatalogService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class App {
	public static void main(String[] args) {
		SpringApplication.run(App.class, args);
		System.out.println("Eureka Client Movie Catalog Service started");
	}

	@Bean
	@LoadBalanced
	public RestTemplate getRestTemplate(RestTemplateBuilder builder) {
		var factory = new HttpComponentsClientHttpRequestFactory();
		// “low‑level guards” that prevent a thread from hanging forever when the remote
		// side is slow or unreachable.
		factory.setConnectTimeout(2000); // TCP Connect
		factory.setConnectionRequestTimeout(2000);
		factory.setReadTimeout(2000);
		return builder.requestFactory(() -> factory).build();// new RequestFactor(factory)
	}

}