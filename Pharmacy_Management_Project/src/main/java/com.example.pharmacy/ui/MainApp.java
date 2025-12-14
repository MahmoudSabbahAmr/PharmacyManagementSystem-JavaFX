package com.example.pharmacy.ui;

import com.example.pharmacy.dao.MedicineRepositoryDB;
import com.example.pharmacy.model.Medicine;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        System.out.println("=== MainApp STARTED ===");

        TableView<Medicine> table = new TableView<>();
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        TableColumn<Medicine, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Medicine, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Medicine, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Medicine, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Medicine, Integer> colQuantity = new TableColumn<>("Quantity");
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        table.getColumns().addAll(colId, colName, colCategory, colPrice, colQuantity);

        ObservableList<Medicine> data =
                FXCollections.observableArrayList(MedicineRepositoryDB.findAll());

        FilteredList<Medicine> filteredData =
                new FilteredList<>(data, p -> true);

        table.setItems(filteredData);


        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField categoryField = new TextField();
        categoryField.setPromptText("Category");

        TextField priceField = new TextField();
        priceField.setPromptText("Price");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                nameField.setText(newSel.getName());
                categoryField.setText(newSel.getCategory());
                priceField.setText(String.valueOf(newSel.getPrice()));
                quantityField.setText(String.valueOf(newSel.getQuantity()));
            }
        });

        Button addBtn = new Button("Add");

        Button deleteBtn = new Button("Delete");

        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or category");

        Button updateBtn = new Button("Update");


        // ADD
        addBtn.setOnAction(e -> {

            if (nameField.getText().isEmpty()
                    || categoryField.getText().isEmpty()
                    || priceField.getText().isEmpty()
                    || quantityField.getText().isEmpty()) {

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Input");
                alert.setHeaderText(null);
                alert.setContentText("Please fill all fields.");
                alert.showAndWait();
                return;
            }
            double price;
            int quantity;

            try {
                price = Double.parseDouble(priceField.getText());
                quantity = Integer.parseInt(quantityField.getText());
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Number");
                alert.setHeaderText(null);
                alert.setContentText("Price must be a number and Quantity must be an integer.");
                alert.showAndWait();
                return;
            }

            Medicine m = new Medicine(
                    0,
                    nameField.getText(),
                    categoryField.getText(),
                    price,
                    quantity
            );
            MedicineRepositoryDB.add(m);
            data.setAll(MedicineRepositoryDB.findAll());
            nameField.clear();
            categoryField.clear();
            priceField.clear();
            quantityField.clear();
        });


        // DELETE
        deleteBtn.setOnAction(e -> {

            Medicine selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No Selection");
                alert.setHeaderText(null);
                alert.setContentText("Please select a medicine to delete.");
                alert.showAndWait();
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Delete");
            confirm.setHeaderText("Delete Medicine");
            confirm.setContentText(
                    "Are you sure you want to delete:\n\n" +
                            selected.getName() + " (" + selected.getCategory() + ") ?"
            );

            ButtonType yesBtn = new ButtonType("Yes", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            confirm.getButtonTypes().setAll(yesBtn, cancelBtn);

            confirm.showAndWait().ifPresent(response -> {
                if (response == yesBtn) {

                    try {
                        MedicineRepositoryDB.delete(selected.getId());
                        data.setAll(MedicineRepositoryDB.findAll());

                    } catch (Exception ex) {
                        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                        errorAlert.setTitle("Delete Error");
                        errorAlert.setHeaderText("Failed to delete medicine");
                        errorAlert.setContentText(
                                "An error occurred while deleting the medicine.\n\n" +
                                        ex.getMessage()
                        );
                        errorAlert.showAndWait();
                    }
                }
            });
        });

        //search
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            try {
                String search = (newText == null) ? "" : newText.toLowerCase();
                filteredData.setPredicate(medicine -> {
                    if (search.isEmpty()) {
                        return true;
                    }
                    String name = medicine.getName() == null ? "" : medicine.getName().toLowerCase();
                    String category = medicine.getCategory() == null ? "" : medicine.getCategory().toLowerCase();

                    return name.contains(search) || category.contains(search);
                });
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Search Error");
                alert.setHeaderText("Search failed");
                alert.setContentText(
                        "An error occurred while searching.\n\n" +
                                ex.getMessage()
                );
                alert.showAndWait();
            }
        });


    //update
        updateBtn.setOnAction(e -> {

            Medicine selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No Selection");
                alert.setHeaderText(null);
                alert.setContentText("Please select a medicine to update.");
                alert.showAndWait();
                return;
            }

            if (nameField.getText().isEmpty()
                    || categoryField.getText().isEmpty()
                    || priceField.getText().isEmpty()
                    || quantityField.getText().isEmpty()) {

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Input");
                alert.setHeaderText(null);
                alert.setContentText("Please fill all fields.");
                alert.showAndWait();
                return;
            }

            double price;
            int quantity;

            try {
                price = Double.parseDouble(priceField.getText());
                quantity = Integer.parseInt(quantityField.getText());
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Invalid Number");
                alert.setHeaderText(null);
                alert.setContentText("Price must be a number and Quantity must be an integer.");
                alert.showAndWait();
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Update");
            confirm.setHeaderText("Update Medicine");
            confirm.setContentText("Are you sure you want to update this medicine?");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {

                    try {
                        Medicine updated = new Medicine(
                                selected.getId(),
                                nameField.getText(),
                                categoryField.getText(),
                                price,
                                quantity
                        );

                        MedicineRepositoryDB.update(updated);
                        data.setAll(MedicineRepositoryDB.findAll());

                    } catch (Exception ex) {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Update Error");
                        error.setHeaderText("Failed to update medicine");
                        error.setContentText(ex.getMessage());
                        error.showAndWait();
                    }
                }
            });
        });

        /// boxes
        HBox form = new HBox(
                10,
                searchField,
                nameField, categoryField, priceField, quantityField,
                addBtn, updateBtn, deleteBtn
        );


        form.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(form);
        root.setCenter(table);

        Scene scene = new Scene(root, 800, 450);
        stage.setTitle("Pharmacy Management");
        stage.setScene(scene);
        stage.show();
    }




    public static void main(String[] args) {
        launch(args);
    }
}
