package capgemini.hackerrank.EurekaClientMovieCatalogService.clients;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import capgemini.hackerrank.EurekaClientMovieCatalogService.models.Movie;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class MovieClient {

	private final RestTemplate restTemplate;
//	private final WebClient.Builder webClientBuilder;

	public MovieClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

//	public MovieClient(WebClient.Builder webClientBuilder) {
//		this.webClientBuilder = webClientBuilder;
//	}

	@CircuitBreaker(name = "movie-info-service", fallbackMethod = "getMovieFallback")
	public Movie getMovie(String movieId) {
		return restTemplate.getForObject("http://movie-info-service/movies/" + movieId, Movie.class);
	}

//	@CircuitBreaker(name = "movie-info-service", fallbackMethod = "getMovieFallback")
//	public Movie getMovie(String movieId) {
//		Movie bodyToMono = webClientBuilder.build().get().uri("http://movie-info-service/movies/{movieId}", movieId).retrieve()
//				.bodyToMono(Movie.class).block();
//		Mono<Movie> asyncBodyToMono = webClientBuilder.build().get().uri("http://movie-info-service/movies/" + movieId)
//				.retrieve().bodyToMono(Movie.class);
//		return bodyToMono;
//	}
//	@CircuitBreaker(name = "movie-info-service", fallbackMethod = "getMovieFallback")
//	public Mono<Movie> getMovie(String movieId) {
//		Mono<Movie> asyncBodyToMono = webClientBuilder.build().get().uri("http://movie-info-service/movies/" + movieId)
//				.retrieve().bodyToMono(Movie.class);
//		return asyncBodyToMono;
//	}

	// Signature must match + Throwable at the end
	public Movie getMovieFallback(String movieId, Throwable t) {
		return new Movie(movieId, "Unknown Movie");
	}
}
