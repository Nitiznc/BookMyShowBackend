package com.nc.spbms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovieDto {
    private Long id;
    private String title;
    private String genre;
    private Integer durationMins; // duration in minutes
    private String description;
    private String language;
    private String releaseDate; // in format YYYY-MM-DD
    private String posterUrl;
}
