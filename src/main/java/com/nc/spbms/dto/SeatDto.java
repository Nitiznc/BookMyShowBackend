package com.nc.spbms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatDto {

    private Long id;
    private String seatNumber; // e.g., A1, B2
    private String seatType; // e.g., REGULAR, VIP
    private Double basePrice;
}
