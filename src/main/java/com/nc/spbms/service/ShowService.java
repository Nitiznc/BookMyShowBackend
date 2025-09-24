package com.nc.spbms.service;

import com.nc.spbms.dto.*;
import com.nc.spbms.exception.ResourceNotFoundException;
import com.nc.spbms.model.Movie;
import com.nc.spbms.model.Screen;
import com.nc.spbms.model.Show;
import com.nc.spbms.model.ShowSeat;
import com.nc.spbms.repository.MovieRepository;
import com.nc.spbms.repository.ScreenRepository;
import com.nc.spbms.repository.ShowRepository;
import com.nc.spbms.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowService(ShowRepository showRepository,
                       MovieRepository movieRepository,
                       ScreenRepository screenRepository,
                       ShowSeatRepository showSeatRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.screenRepository = screenRepository;
        this.showSeatRepository = showSeatRepository;
    }

    public ShowDto createShow(ShowDto showDto){
        Show show = new Show();
        Movie movie = movieRepository.findById(showDto.getMovie().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + showDto.getMovie().getId()));

        Screen screen = screenRepository.findById(showDto.getScreen().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found with id: " + showDto.getScreen().getId()));

        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(showDto.getStartTime());
        show.setEndTime(showDto.getEndTime());

        Show savedShow = showRepository.save(show);

        List<ShowSeat> availableSeats =
                showSeatRepository.findByShowIdAndStatus(savedShow.getId(), "AVAILABLE");

        return mapToDto(savedShow, availableSeats);

    }

    public ShowDto getShowById(Long id){
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + id));

        List<ShowSeat> availableSeats =
                showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");

        return mapToDto(show, availableSeats);
    }

    public List<ShowDto> getAllShows(){
        List<Show> shows = showRepository.findAll();
        return shows.stream().map(show -> {
            List<ShowSeat> availableSeats =
                    showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
            return mapToDto(show, availableSeats);
        }).toList();
    }

    public List<ShowDto> getShowsByMovie(Long movieId){
        List<Show> shows = showRepository.findByMovieId(movieId);
        return shows.stream().map(show -> {
            List<ShowSeat> availableSeats =
                    showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
            return mapToDto(show, availableSeats);
        }).toList();
    }

    public List<ShowDto> getShowsByMovieAndCity(Long movieId, String city){
        List<Show> shows = showRepository.findByMovie_IdAndScreen_Theater_City(movieId, city);
        return shows.stream().map(show -> {
            List<ShowSeat> availableSeats =
                    showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
            return mapToDto(show, availableSeats);
        }).toList();
    }

    public List<ShowDto> getShowsByDateRange(LocalDateTime start, LocalDateTime end){
        List<Show> shows = showRepository.findByStartTimeBetween(
                start,
                end
        );
        return shows.stream().map(show -> {
            List<ShowSeat> availableSeats =
                    showSeatRepository.findByShowIdAndStatus(show.getId(), "AVAILABLE");
            return mapToDto(show, availableSeats);
        }).toList();
    }



    private ShowDto mapToDto(Show show, List<ShowSeat> availableSeats){
        ShowDto showDto = new ShowDto();
        showDto.setId(show.getId());
        showDto.setStartTime(show.getStartTime());
        showDto.setEndTime(show.getEndTime());
        showDto.setMovie(new MovieDto(
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getMovie().getDescription(),
                show.getMovie().getDurationMins(),
                show.getMovie().getGenre(),
                show.getMovie().getLanguage(),
                show.getMovie().getReleaseDate(),
                show.getMovie().getPosterUrl()
        ));

        TheaterDto theaterDto = new TheaterDto(
                show.getScreen().getTheater().getId(),
                show.getScreen().getTheater().getName(),
                show.getScreen().getTheater().getAddress(),
                show.getScreen().getTheater().getCity(),
                show.getScreen().getTheater().getTotalScreen()
        );

        showDto.setScreen(new ScreenDto(
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getScreen().getTotalSeats(),
                theaterDto
        ));

        List<ShowSeatDto> seatDtos = availableSeats.stream()
                .map(seat -> {
                    ShowSeatDto showSeat = new ShowSeatDto();
                    showSeat.setId(seat.getId());
                    showSeat.setStatus(seat.getStatus());
                    showSeat.setPrice(seat.getPrice());

                    SeatDto baseSeat = new SeatDto();
                    baseSeat.setId(seat.getSeat().getId());
                    baseSeat.setSeatNumber(seat.getSeat().getSeatNumber());
                    baseSeat.setSeatType(seat.getSeat().getSeatType());
                    baseSeat.setBasePrice(seat.getSeat().getBasePrice());
                    showSeat.setSeat(baseSeat);
                    return showSeat;
                })
                .toList();

        showDto.setAvailableSeats(seatDtos);
        return showDto;
    }
}
