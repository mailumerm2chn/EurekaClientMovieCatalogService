package capgemini.hackerrank.EurekaClientMovieCatalogService.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import capgemini.hackerrank.EurekaClientMovieCatalogService.clients.MovieClient;
import capgemini.hackerrank.EurekaClientMovieCatalogService.clients.RatingClient;
import capgemini.hackerrank.EurekaClientMovieCatalogService.models.CatalogItem;
import capgemini.hackerrank.EurekaClientMovieCatalogService.models.Movie;
import capgemini.hackerrank.EurekaClientMovieCatalogService.models.UserRating;

@RestController
@RequestMapping("/catalog")
public class MovieCatalogResource {

	public MovieCatalogResource(MovieClient movieClient, RatingClient ratingClient) {
		this.movieClient = movieClient;
		this.ratingClient = ratingClient;
	}

	private final MovieClient movieClient;
	private final RatingClient ratingClient;

	@RequestMapping("/{userId}")
	public List<CatalogItem> getCatalog(@PathVariable("userId") String userId) {
		UserRating ratings = ratingClient.getUserRatings(userId); // protected by "rating-data-service" CB

		return ratings.getUserRating().stream().map(r -> {
			Movie m = movieClient.getMovie(r.getMovieId()); // protected by "movie-info-service" CB
			return new CatalogItem(m.getName(), "Desc", r.getRating());
		}).collect(Collectors.toList());
	}

	@Autowired
	RestTemplate restTemplate;

	@GetMapping("/header/{movieId}")
	public UserRating getUserRatingsByMovieIdByPassingHeaders(@PathVariable("movieId") String movieId,
			@RequestHeader Map<String, String> requestHeaders) {
		System.out.println("Catalog: Headers received from Rating Service Request" + requestHeaders);
		org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
		headers.set("postman-token", requestHeaders.get("postman-token"));
		HttpEntity<String> entity = new HttpEntity<>(headers);
		ResponseEntity<UserRating> userRatingResponse = restTemplate.exchange(
				"http://movie-rating-service/ratingData/" + movieId, HttpMethod.GET, entity, UserRating.class);
		return userRatingResponse.getBody();
	}

	@GetMapping("/header/user/{userId}")
	public UserRating getUserRatingsByPassingHeaders(@PathVariable("userId") String userId,
			@RequestHeader Map<String, String> requestHeaders) {
		System.out.println("Catalog: Headers received from Rating Service Request" + requestHeaders);

		org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
		headers.set("postman-token", requestHeaders.get("postman-token"));
		HttpEntity<String> entity = new HttpEntity<>(headers);
		ResponseEntity<UserRating> userRatingResponse = restTemplate.exchange(
				"http://movie-rating-service/ratingData/users/{userId}", HttpMethod.GET, entity, UserRating.class,
				userId);
		return userRatingResponse.getBody();
	}

	@GetMapping("/header/movie/{movieId}")
	public Movie getMovieDetailsByPassingHeaders(@PathVariable("movieId") String movieId,
			@RequestHeader Map<String, String> requestHeaders) {
		System.out.println("Catalog: Headers received from Rating Service Request" + requestHeaders);

		org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
		headers.set("postman-token", requestHeaders.get("postman-token"));
		HttpEntity<String> entity = new HttpEntity<>(headers);
		ResponseEntity<Movie> userRatingResponse = restTemplate.exchange("http://movie-info-service/movies/" + movieId,
				HttpMethod.GET, entity, Movie.class);
		return userRatingResponse.getBody();
	}

}
