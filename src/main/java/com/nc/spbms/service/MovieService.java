package com.nc.spbms.service;

import com.nc.spbms.dto.MovieDto;
import com.nc.spbms.exception.ResourceNotFoundException;
import com.nc.spbms.model.Movie;
import com.nc.spbms.repository.MovieRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public MovieDto createMovie(MovieDto movieDto){
        Movie movie = mapToEntity(movieDto);
        Movie savedMovie = movieRepository.save(movie);
        return mapToDto(savedMovie);

    }

    public MovieDto getMovieById(Long id){
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return mapToDto(movie);
    }

    public List<MovieDto> getAllMovies(){
        List<Movie> movies = movieRepository.findAll();
        return movies.stream().map(this::mapToDto).toList();
    }

    public List<MovieDto> getMoviesByGenre(String genre){
        List<Movie> movies = movieRepository.findByGenre(genre);
        return movies.stream().map(this::mapToDto).toList();
    }

    public List<MovieDto> getMoviesByLanguage(String language){
        List<Movie> movies = movieRepository.findByLanguage(language);
        return movies.stream().map(this::mapToDto).toList();
    }

    public List<MovieDto> searchMovies(String keyword){
        List<Movie> movies = movieRepository.findByTitleContaining(keyword);
        return movies.stream().map(this::mapToDto).toList();
    }

    public MovieDto updateMovie(Long id, MovieDto movieDto){
        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));

        existingMovie.setTitle(movieDto.getTitle());
        existingMovie.setGenre(movieDto.getGenre());
        existingMovie.setDurationMins(movieDto.getDurationMins());
        existingMovie.setDescription(movieDto.getDescription());
        existingMovie.setLanguage(movieDto.getLanguage());
        existingMovie.setReleaseDate(movieDto.getReleaseDate());
        existingMovie.setPosterUrl(movieDto.getPosterUrl());

        Movie updatedMovie = movieRepository.save(existingMovie);
        return mapToDto(updatedMovie);
    }


    public void deleteMovie(Long id){
        Movie existingMovie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        movieRepository.delete(existingMovie);
    }

    public Movie mapToEntity(MovieDto movieDto){
        Movie movie = new Movie();
        movie.setTitle(movieDto.getTitle());
        movie.setGenre(movieDto.getGenre());
        movie.setDurationMins(movieDto.getDurationMins());
        movie.setDescription(movieDto.getDescription());
        movie.setLanguage(movieDto.getLanguage());
        movie.setReleaseDate(movieDto.getReleaseDate());
        movie.setPosterUrl(movieDto.getPosterUrl());
        return movie;
    }

    public MovieDto mapToDto(Movie movie){
        MovieDto movieDto = new MovieDto();
        movieDto.setId(movie.getId());
        movieDto.setTitle(movie.getTitle());
        movieDto.setGenre(movie.getGenre());
        movieDto.setDurationMins(movie.getDurationMins());
        movieDto.setDescription(movie.getDescription());
        movieDto.setLanguage(movie.getLanguage());
        movieDto.setReleaseDate(movie.getReleaseDate());
        movieDto.setPosterUrl(movie.getPosterUrl());
        return movieDto;
    }
}
