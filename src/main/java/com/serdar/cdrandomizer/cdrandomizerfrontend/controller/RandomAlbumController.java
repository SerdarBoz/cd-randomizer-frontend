package com.serdar.cdrandomizer.cdrandomizerfrontend.controller;

import com.serdar.cdrandomizer.cdrandomizerfrontend.model.Album;
import com.serdar.cdrandomizer.cdrandomizerfrontend.service.AlbumApiService;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.awt.*;

public class RandomAlbumController {

    @FXML
    private ImageView coverImageView;
    @FXML
    private Button randomButton;
    @FXML
    private VBox resultCard;
    @FXML
    private Label resultTitle;
    @FXML
    private Label resultArtist;
    @FXML
    private Label resultGenre;
    @FXML
    private Label resultMood;
    @FXML
    private Label resultYear;
    @FXML
    private Label statusLabel;

    private final AlbumApiService apiService = new AlbumApiService();

    @FXML
    private void pickRandomAlbum() {
        randomButton.setDisable(true);
        statusLabel.setText("🎵 Aan het kiezen...");
        resultCard.setVisible(false);

        playShuffleAnimation(() -> {
            try {
                Album album = apiService.getRandomAlbum();
                showResult(album);
                statusLabel.setText("");
            } catch (Exception e) {
                statusLabel.setText("Kon geen album ophalen: " + e.getMessage());
            } finally {
                randomButton.setDisable(false);
            }
        });
    }

    private void showResult(Album album) {
        resultTitle.setText(album.getTitle());
        resultArtist.setText("🎤 " + album.getArtist());
        resultGenre.setText("🎸 " + (album.getGenre() != null ? album.getGenre() : "?"));
        resultMood.setText("😊 " + (album.getMood() != null ? album.getMood() : "?"));
        resultYear.setText("📅 " + (album.getYear() != null ? album.getYear() : "?"));

        if (album.getCoverUrl() != null && !album.getCoverUrl().isEmpty()) {
            try {
                Image image = new Image(album.getCoverUrl(),
                        180, 180, true, true, true);
                coverImageView.setImage(image);
            } catch (Exception e) {
                coverImageView.setImage(null);
            }
        } else {
            coverImageView.setImage(null);
        }

        resultCard.setVisible(true);
        resultCard.setOpacity(0);

        Timeline fadeIn = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(resultCard.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(resultCard.opacityProperty(), 1))
        );
        fadeIn.play();
    }

    private void playShuffleAnimation(Runnable onFinished) {
        RotateTransition rotate = new RotateTransition(
                Duration.millis(600), randomButton);
        rotate.setByAngle(360);
        rotate.setCycleCount(2);

        rotate.setOnFinished(e -> onFinished.run());
        rotate.play();
    }
}