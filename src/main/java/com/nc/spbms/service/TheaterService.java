package com.nc.spbms.service;

import com.nc.spbms.dto.TheaterDto;
import com.nc.spbms.exception.ResourceNotFoundException;
import com.nc.spbms.model.Theater;
import com.nc.spbms.repository.TheaterRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {

    private  final TheaterRepository theaterRepository;

    public TheaterService(TheaterRepository theaterRepository) {
        this.theaterRepository = theaterRepository;
    }

    public TheaterDto createTheater(TheaterDto theaterDto){
        Theater theater = mapToEntity(theaterDto);
        Theater savedTheater = theaterRepository.save(theater);
        return mapToDto(savedTheater);
    }

    public TheaterDto getTheaterById(Long id){
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));
        return mapToDto(theater);
    }

    public List<TheaterDto> getAllTheaters(){
        List<Theater> theaters = theaterRepository.findAll();
        return theaters.stream().map(this::mapToDto).toList();
    }

    public List<TheaterDto> getTheatersByCity(String city){
        List<Theater> theaters = theaterRepository.findByCity(city);
        return theaters.stream().map(this::mapToDto).toList();
    }

    public TheaterDto updateTheater(Long id, TheaterDto theaterDto){
        Theater existingTheater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));

        existingTheater.setName(theaterDto.getName());
        existingTheater.setCity(theaterDto.getCity());
        existingTheater.setAddress(theaterDto.getAddress());
        existingTheater.setTotalScreen(theaterDto.getTotalScreens());

        Theater updatedTheater = theaterRepository.save(existingTheater);
        return mapToDto(updatedTheater);
    }

    public void deleteTheater(Long id){
        Theater existingTheater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));
        theaterRepository.delete(existingTheater);
    }

    private Theater mapToEntity(TheaterDto theaterDto){
        Theater theater = new Theater();
        theater.setName(theaterDto.getName());
        theater.setCity(theaterDto.getCity());
        theater.setAddress(theaterDto.getAddress());
        return theater;
    }

    private TheaterDto mapToDto(Theater theater){
        TheaterDto theaterDto = new TheaterDto();
        theaterDto.setId(theater.getId());
        theaterDto.setName(theater.getName());
        theaterDto.setCity(theater.getCity());
        theaterDto.setAddress(theater.getAddress());
        theaterDto.setTotalScreens(theater.getTotalScreen());
        return theaterDto;
    }
}
