package com.serdar.cdrandomizer.cdrandomizerfrontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Album {
    private Long id;
    private String title;
    private String artist;
    private String genre;
    private Integer year;
    private String mood;
    private String coverUrl;
}