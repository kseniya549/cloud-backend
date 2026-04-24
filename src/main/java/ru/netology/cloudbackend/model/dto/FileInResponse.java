package ru.netology.cloudbackend.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FileInResponse {
    private String filename;
    private Long size;
}