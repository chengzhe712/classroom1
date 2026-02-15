package com.bookingsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvaDTO {
    private Long roomId;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
}
