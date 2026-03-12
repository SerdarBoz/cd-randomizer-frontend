package com.serdar.cdrandomizer.cdrandomizerfrontend.controller;

import com.serdar.cdrandomizer.cdrandomizerfrontend.CdRandomizerApp;
import com.serdar.cdrandomizer.cdrandomizerfrontend.model.Album;
import com.serdar.cdrandomizer.cdrandomizerfrontend.service.AlbumApiService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javafx.scene.image.ImageView;
import javafx.scene.image.Image;

import java.awt.*;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AlbumOverviewController implements Initializable {

    @FXML
    private TableColumn<Album, Void> coverColumn;
    @FXML
    private TableView<Album> albumTable;
    @FXML
    private TableColumn<Album, String> titleColumn;
    @FXML
    private TableColumn<Album, String> artistColumn;
    @FXML
    private TableColumn<Album, String> genreColumn;
    @FXML
    private
    TableColumn<Album, Integer> yearColumn;
    @FXML
    private TableColumn<Album, String> moodColumn;
    @FXML
    private TableColumn<Album, Void> actionsColumn;
    @FXML
    private Label statusLabel;

    private final AlbumApiService apiService = new AlbumApiService();
    private final ObservableList<Album> albumList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupColumns();
        loadAlbums();
    }

    private void setupColumns() {
        setupCoverColumn();
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        artistColumn.setCellValueFactory(new PropertyValueFactory<>("artist"));
        genreColumn.setCellValueFactory(new PropertyValueFactory<>("genre"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("year"));
        moodColumn.setCellValueFactory(new PropertyValueFactory<>("mood"));
        setupActionsColumn();

        albumTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        coverColumn.setMaxWidth(1f * Integer.MAX_VALUE * 7);
        titleColumn.setMaxWidth(1f * Integer.MAX_VALUE * 25);
        artistColumn.setMaxWidth(1f * Integer.MAX_VALUE * 20);
        genreColumn.setMaxWidth(1f * Integer.MAX_VALUE * 13);
        yearColumn.setMaxWidth(1f * Integer.MAX_VALUE * 8);
        moodColumn.setMaxWidth(1f * Integer.MAX_VALUE * 15);
        actionsColumn.setMaxWidth(1f * Integer.MAX_VALUE * 12);
    }

    private void setupCoverColumn() {
        coverColumn.setCellFactory(col -> new TableCell<>() {
            private final ImageView imageView = new ImageView();

            {
                imageView.setFitWidth(45);
                imageView.setFitHeight(45);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                Album album = getTableView().getItems().get(getIndex());

                if (album.getCoverUrl() != null && !album.getCoverUrl().isEmpty()) {
                    try {
                        ImageView imageView = new ImageView();
                        imageView.setFitWidth(45);
                        imageView.setFitHeight(45);
                        imageView.setPreserveRatio(true);

                        Image image = new Image(album.getCoverUrl(),
                                45, 45, true, true, true);

                        image.progressProperty().addListener((obs, old, progress) -> {
                            if (image.isError()) {
                                System.out.println("Fout bij laden: " + image.getException());
                            }
                        });

                        imageView.setImage(image);
                        setGraphic(imageView);
                    } catch (Exception e) {
                        System.out.println("Exception: " + e.getMessage());
                        setGraphic(new Label("🎵"));
                    }
                } else {
                    System.out.println("Geen cover URL gevonden!");
                    setGraphic(new Label("🎵"));
                }
            }
        });
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(col -> new TableCell<>() {
            private final Button deleteBtn = new Button("🗑 Verwijder");

            {
                deleteBtn.setOnAction(e -> {
                    Album album = getTableView().getItems().get(getIndex());
                    deleteAlbum(album);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    private void loadAlbums() {
        try {
            List<Album> albums = apiService.getAllAlbums();
            albumList.setAll(albums);
            albumTable.setItems(albumList);
            statusLabel.setText(albums.size() + " albums gevonden");
        } catch (Exception e) {
            statusLabel.setText("Kon albums niet laden: " + e.getMessage());
        }
    }

    private void deleteAlbum(Album album) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Wil je '" + album.getTitle() + "' verwijderen?",
                ButtonType.YES, ButtonType.NO);

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    apiService.deleteAlbum(album.getId());
                    loadAlbums();
                } catch (Exception e) {
                    statusLabel.setText("Verwijderen mislukt: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void openAddAlbum() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/AddAlbum.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Album toevoegen");

            Scene scene = new Scene(loader.load(), 500, 500);

            scene.getStylesheets().add(
                    CdRandomizerApp.class
                            .getResource("/css/style.css")
                            .toExternalForm());

            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setOnHidden(e -> loadAlbums());
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Scherm openen mislukt: " + e.getMessage());
        }
    }

    @FXML
    private void openRandomAlbum() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/RandomAlbum.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Random Album");

            Scene scene = new Scene(loader.load(), 500, 600);

            scene.getStylesheets().add(
                    CdRandomizerApp.class
                            .getResource("/css/style.css")
                            .toExternalForm());

            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Scherm openen mislukt: " + e.getMessage());
        }
    }
}