package com.serdar.cdrandomizer.cdrandomizerfrontend.controller;

import com.serdar.cdrandomizer.cdrandomizerfrontend.model.Album;
import com.serdar.cdrandomizer.cdrandomizerfrontend.service.AlbumApiService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AddAlbumController implements Initializable {

    @FXML
    private TextField titleField;
    @FXML
    private TextField artistField;
    @FXML
    private ComboBox<String> genreComboBox;
    @FXML
    private TextField yearField;
    @FXML
    private ComboBox<String> moodComboBox;
    @FXML
    private TextField coverUrlField;
    @FXML
    private Label errorLabel;

    private final AlbumApiService apiService = new AlbumApiService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genreComboBox.getItems().addAll(
                "Rock", "Pop", "Jazz", "Classical", "Hip-Hop",
                "Electronic", "Metal", "Indie", "R&B", "Musical", "Folk", "Andere"
        );

        moodComboBox.getItems().addAll(
                "Happy", "Sad", "Energetic", "Relaxed",
                "Melancholic", "Angry", "Romantic", "Focused"
        );
    }

    @FXML
    private void saveAlbum() {
        if (!isValid()) return;

        try {
            Album album = new Album();
            album.setTitle(titleField.getText().trim());
            album.setArtist(artistField.getText().trim());
            album.setGenre(genreComboBox.getValue());
            album.setYear(Integer.parseInt(yearField.getText().trim()));
            album.setMood(moodComboBox.getValue());
            album.setCoverUrl(coverUrlField.getText().trim());

            apiService.createAlbum(album);

            closeWindow();

        } catch (Exception e) {
            showError("Opslaan mislukt: " + e.getMessage());
        }
    }

    private boolean isValid() {
        if (titleField.getText().trim().isEmpty()) {
            showError("Titel is verplicht.");
            return false;
        }
        if (artistField.getText().trim().isEmpty()) {
            showError("Artiest is verplicht.");
            return false;
        }

        try {
            int year = Integer.parseInt(yearField.getText().trim());
            if (year < 1900 || year > 2100) {
                showError("Vul een geldig jaar in (1900 - 2100).");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Jaar moet een getal zijn.");
            return false;
        }

        errorLabel.setText("");
        return true;
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    @FXML
    private void cancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }
}