package com.example.rs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HelloController {

    @FXML private CheckBox riceBeef;
    @FXML private CheckBox riceChicken;
    @FXML private CheckBox marcaronBeef;
    // New Extra Bites items
    @FXML private CheckBox fries;
    @FXML private CheckBox onionRings;
    @FXML private CheckBox chickenWings;
    @FXML private CheckBox garlicBread;
    @FXML private CheckBox mozzarellaSticks;

    @FXML private RadioButton custardJelly;
    @FXML private RadioButton cakeSlice;
    @FXML private RadioButton cupcakes;
    @FXML private ComboBox<String> drinks;
    @FXML private TextField totalAmountField;
    @FXML private TextField cashPaidField;
    @FXML private TextField changeField;
    @FXML private Label timeLabel;
    @FXML private Label itemCountLabel;
    @FXML private VBox receiptArea;
    @FXML private Label welcomeLabel;

    private ToggleGroup dessertGroup;
    private static final String TRANSACTION_FILE = "transactions.txt";
    private double totalAmount = 0.0;
    private ArrayList<String> selectedItems = new ArrayList<>();

    @FXML
    public void initialize() {
        // Setup drinks combo box with stylish formatting
        drinks.getItems().addAll(
                "🍷 Wine - M 10.00",
                "🥤 Coke - M 5.00",
                "🧃 Juice - M 8.00"
        );
        drinks.setValue("🍷 Wine - M 10.00");

        // Style the combo box
        drinks.setStyle(
                "-fx-background-color: #D4AF37;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 8 15;" +
                        "-fx-background-radius: 8;"
        );

        // Group radio buttons for dessert
        dessertGroup = new ToggleGroup();
        custardJelly.setToggleGroup(dessertGroup);
        cakeSlice.setToggleGroup(dessertGroup);
        cupcakes.setToggleGroup(dessertGroup);

        // Add hover animations to checkboxes
        addHoverAnimation(riceBeef);
        addHoverAnimation(riceChicken);
        addHoverAnimation(marcaronBeef);
        // New Extra Bites animations
        addHoverAnimation(fries);
        addHoverAnimation(onionRings);
        addHoverAnimation(chickenWings);
        addHoverAnimation(garlicBread);
        addHoverAnimation(mozzarellaSticks);

        // Add hover animations to radio buttons
        addHoverAnimation(custardJelly);
        addHoverAnimation(cakeSlice);
        addHoverAnimation(cupcakes);

        // Update time
        startTimeUpdates();

        // Initial receipt display
        refreshReceipt();
        updateItemCount();

        // Add glow effect to welcome label
        if (welcomeLabel != null) {
            DropShadow glow = new DropShadow();
            glow.setColor(Color.web("#D4AF37"));
            glow.setRadius(15);
            welcomeLabel.setEffect(glow);
        }

        // Show Hot Deals popup after a short delay
        PauseTransition delay = new PauseTransition(Duration.seconds(1));
        delay.setOnFinished(e -> showHotDealsPopup());
        delay.play();
    }

    private void addHoverAnimation(Control control) {
        control.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), control);
            st.setToX(1.02);
            st.setToY(1.02);
            st.play();
        });

        control.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), control);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void startTimeUpdates() {
        Thread timer = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    javafx.application.Platform.runLater(() -> {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                        timeLabel.setText(LocalDateTime.now().format(formatter));
                    });
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        timer.setDaemon(true);
        timer.start();
    }

    private void showHotDealsPopup() {
        // Create new stage for popup
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("🔥 HOT DEALS 🔥");

        // Create main container with gradient background
        VBox popupLayout = new VBox(20);
        popupLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #E67E22, #D4AF37); -fx-padding: 30;");
        popupLayout.setAlignment(Pos.CENTER);

        // Create deals card
        VBox dealsCard = new VBox(15);
        dealsCard.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-padding: 30; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 25, 0, 0, 10);");
        dealsCard.setMaxWidth(450);
        dealsCard.setAlignment(Pos.CENTER);

        // Header with fire emoji
        Label hotDealsLabel = new Label("🔥 HOT DEALS 🔥");
        hotDealsLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #E67E22;");

        Label todayOnlyLabel = new Label("TODAY ONLY!");
        todayOnlyLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #D4AF37;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-background-color: #E67E22; -fx-padding: 2;");

        // Dinner Deals Section
        Label dinnerDeals = new Label("🍖 DINNER SPECIALS");
        dinnerDeals.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

        VBox dinnerList = new VBox(10);
        dinnerList.setAlignment(Pos.CENTER_LEFT);

        Label deal1 = new Label("• Rice & Beef - 20% OFF (Was M15.00, Now M12.00)");
        deal1.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");

        Label deal2 = new Label("• Rice & Chicken - 15% OFF (Was M12.00, Now M10.20)");
        deal2.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");

        Label deal3 = new Label("• Macaron & Beef - Buy 1 Get 1 FREE!");
        deal3.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50; -fx-font-weight: bold;");

        dinnerList.getChildren().addAll(deal1, deal2, deal3);

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-background-color: #E67E22; -fx-padding: 2;");

        // Drink Deals Section
        Label drinkDeals = new Label("🥤 BEVERAGE SPECIALS");
        drinkDeals.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

        VBox drinkList = new VBox(10);
        drinkList.setAlignment(Pos.CENTER_LEFT);

        Label deal4 = new Label("• Wine - 10% OFF (Was M10.00, Now M9.00)");
        deal4.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");

        Label deal5 = new Label("• Coke - Buy 2 Get 1 FREE!");
        deal5.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50; -fx-font-weight: bold;");

        Label deal6 = new Label("• Juice - 15% OFF (Was M8.00, Now M6.80)");
        deal6.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");

        drinkList.getChildren().addAll(deal4, deal5, deal6);

        Separator sep3 = new Separator();
        sep3.setStyle("-fx-background-color: #E67E22; -fx-padding: 2;");

        // Limited time offer
        Label limitedOffer = new Label("⏰ Limited Time Offer - Today Only!");
        limitedOffer.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #DC3545;");

        // Close button
        Button gotItButton = new Button("✔ GOT IT!");
        gotItButton.setStyle("-fx-background-color: #E67E22; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px; -fx-padding: 12 50; -fx-background-radius: 30; -fx-cursor: hand;");
        gotItButton.setOnAction(e -> popupStage.close());

        // Add hover animation to button
        gotItButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), gotItButton);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        gotItButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), gotItButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        // Add all components to deals card
        dealsCard.getChildren().addAll(
                hotDealsLabel,
                todayOnlyLabel,
                sep1,
                dinnerDeals,
                dinnerList,
                sep2,
                drinkDeals,
                drinkList,
                sep3,
                limitedOffer,
                gotItButton
        );

        // Add deals card to popup layout
        popupLayout.getChildren().add(dealsCard);

        // Create scene and show popup
        Scene popupScene = new Scene(popupLayout, 500, 650);
        popupStage.setScene(popupScene);

        // Center the popup on screen
        popupStage.setOnShown(e -> {
            popupStage.centerOnScreen();
        });

        // Add fade-in animation
        FadeTransition ft = new FadeTransition(Duration.millis(500), popupLayout);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        // Add scale animation for the card
        ScaleTransition st = new ScaleTransition(Duration.millis(500), dealsCard);
        st.setFromX(0.8);
        st.setFromY(0.8);
        st.setToX(1);
        st.setToY(1);
        st.play();

        popupStage.show();
    }

    @FXML
    private void calculateTotal() {
        totalAmount = 0.0;
        selectedItems.clear();

        // Dinner items
        if (riceBeef.isSelected()) {
            totalAmount += 15.0;
            selectedItems.add("Rice & Beef");
        }
        if (riceChicken.isSelected()) {
            totalAmount += 12.0;
            selectedItems.add("Rice & Chicken");
        }
        if (marcaronBeef.isSelected()) {
            totalAmount += 18.0;
            selectedItems.add("Macaron & Beef");
        }

        // Extra Bites items
        if (fries.isSelected()) {
            totalAmount += 8.0;
            selectedItems.add("French Fries");
        }
        if (onionRings.isSelected()) {
            totalAmount += 7.0;
            selectedItems.add("Onion Rings");
        }
        if (chickenWings.isSelected()) {
            totalAmount += 15.0;
            selectedItems.add("Chicken Wings");
        }
        if (garlicBread.isSelected()) {
            totalAmount += 5.0;
            selectedItems.add("Garlic Bread");
        }
        if (mozzarellaSticks.isSelected()) {
            totalAmount += 9.0;
            selectedItems.add("Mozzarella Sticks");
        }

        // Dessert items
        RadioButton selectedDessert = (RadioButton) dessertGroup.getSelectedToggle();
        if (selectedDessert != null) {
            if (selectedDessert == custardJelly) {
                totalAmount += 5.0;
                selectedItems.add("Custard & Jelly");
            } else if (selectedDessert == cakeSlice) {
                totalAmount += 6.0;
                selectedItems.add("Chocolate Cake");
            } else if (selectedDessert == cupcakes) {
                totalAmount += 4.0;
                selectedItems.add("Cupcakes");
            }
        }

        // Drinks
        String selectedDrink = drinks.getValue();
        if (selectedDrink != null) {
            if (selectedDrink.contains("Wine")) {
                totalAmount += 10.0;
                selectedItems.add("Wine");
            } else if (selectedDrink.contains("Coke")) {
                totalAmount += 5.0;
                selectedItems.add("Coke");
            } else if (selectedDrink.contains("Juice")) {
                totalAmount += 8.0;
                selectedItems.add("Juice");
            }
        }

        totalAmountField.setText(String.format("%.2f", totalAmount));
        refreshReceipt();
        updateItemCount();

        // Animate total field
        animateField(totalAmountField);
    }

    @FXML
    private void calculateChange() {
        try {
            String totalText = totalAmountField.getText();
            if (totalText == null || totalText.isEmpty() || totalText.equals("0.00")) {
                showAlert("Error", "Please select items first!");
                return;
            }

            double total = Double.parseDouble(totalText);

            String cashText = cashPaidField.getText();
            if (cashText == null || cashText.isEmpty()) {
                showAlert("Error", "Please enter amount tendered!");
                return;
            }

            double cashPaid = Double.parseDouble(cashText);

            if (cashPaid < total) {
                changeField.setText("INSUFFICIENT");
                changeField.setStyle("-fx-text-fill: #DC3545; -fx-font-weight: bold;");
                showAlert("Error", "Amount tendered is less than total amount!");
            } else {
                double change = cashPaid - total;
                changeField.setText(String.format("%.2f", change));
                changeField.setStyle("-fx-text-fill: #28A745; -fx-font-weight: bold;");
                animateField(changeField);
            }
        } catch (NumberFormatException e) {
            changeField.setText("ERROR");
            showAlert("Error", "Please enter valid numbers!");
        }
    }

    private void animateField(TextField field) {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), field);
        st.setToX(1.05);
        st.setToY(1.05);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }

    @FXML
    private void saveTransaction() {
        String totalText = totalAmountField.getText();
        if (totalText == null || totalText.isEmpty()) {
            showAlert("Error", "No items selected!");
            return;
        }

        try {
            if (Double.parseDouble(totalText) == 0) {
                showAlert("Error", "No items selected!");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid total amount!");
            return;
        }

        String cashText = cashPaidField.getText();
        if (cashText == null || cashText.isEmpty()) {
            showAlert("Error", "Please enter amount tendered!");
            return;
        }

        // Show receipt popup first
        showReceiptPopup();

        try (PrintWriter writer = new PrintWriter(new FileWriter(TRANSACTION_FILE, true))) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = LocalDateTime.now().format(formatter);

            writer.println("╔════════════════════════════════╗");
            writer.println("║   misskay's foodie             ║");
            writer.println("╠════════════════════════════════╣");
            writer.println("║ Cashier: Ausi Poppy khampepe            ║");
            writer.println("║ Date: " + timestamp);
            writer.println("╠════════════════════════════════╣");
            writer.println("║ ITEMS:                         ║");

            Map<String, Integer> counts = new HashMap<>();
            for (String item : selectedItems) {
                counts.put(item, counts.getOrDefault(item, 0) + 1);
            }

            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                if (entry.getValue() > 1) {
                    writer.println("║   • " + entry.getKey() + " x" + entry.getValue());
                } else {
                    writer.println("║   • " + entry.getKey());
                }
            }

            writer.println("╠════════════════════════════════╣");
            writer.println("║ TOTAL:       M " + totalAmountField.getText());
            writer.println("║ TENDERED:    M " + cashPaidField.getText());
            writer.println("║ CHANGE:      M " + changeField.getText());
            writer.println("╚════════════════════════════════╝\n");
            writer.println("         Thank You!            \n");

            showAlert("✅ Success", "Transaction saved to " + TRANSACTION_FILE);

        } catch (IOException e) {
            showAlert("❌ Error", "Could not save transaction: " + e.getMessage());
        }
    }

    private void showReceiptPopup() {
        // Create new stage for popup
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("🧾 Transaction Receipt");

        // Create main container
        VBox popupLayout = new VBox(15);
        popupLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #2C3E50, #D4AF37); -fx-padding: 25;");
        popupLayout.setAlignment(Pos.CENTER);

        // Create receipt card
        VBox receiptCard = new VBox(12);
        receiptCard.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);");
        receiptCard.setMaxWidth(400);
        receiptCard.setAlignment(Pos.CENTER);

        // Header with Cashier info
        Label cashierLabel = new Label("👩‍🍳 Cashier: Ausi poppy khampepe");
        cashierLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #D4AF37;");

        Label thankYouLabel = new Label("THANK YOU!");
        thankYouLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

        // Add glow effect to thank you
        DropShadow goldGlow = new DropShadow();
        goldGlow.setColor(Color.web("#D4AF37"));
        goldGlow.setRadius(15);
        thankYouLabel.setEffect(goldGlow);

        // Time
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        Label timeLabelPopup = new Label(LocalDateTime.now().format(timeFormatter));
        timeLabelPopup.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-background-color: #D4AF37; -fx-padding: 2;");

        // Items header
        Label itemsHeader = new Label("ORDER DETAILS");
        itemsHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

        // Items list
        VBox itemsList = new VBox(8);
        itemsList.setAlignment(Pos.CENTER_LEFT);

        Map<String, Integer> counts = new HashMap<>();
        for (String item : selectedItems) {
            counts.put(item, counts.getOrDefault(item, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String item = entry.getKey();
            int qty = entry.getValue();
            double price = getItemPrice(item) * qty;

            HBox itemRow = new HBox(10);
            itemRow.setAlignment(Pos.CENTER_LEFT);

            String displayText = (qty > 1 ? qty + "x " : "") + item;
            Label itemName = new Label(displayText);
            itemName.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label itemPrice = new Label(String.format("M %.2f", price));
            itemPrice.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #28A745;");

            itemRow.getChildren().addAll(itemName, spacer, itemPrice);
            itemsList.getChildren().add(itemRow);
        }

        Separator sep2 = new Separator();
        sep2.setStyle("-fx-background-color: #D4AF37; -fx-padding: 2;");

        // Totals
        GridPane totalsGrid = new GridPane();
        totalsGrid.setHgap(20);
        totalsGrid.setVgap(8);
        totalsGrid.setAlignment(Pos.CENTER);

        Label totalLabel = new Label("TOTAL:");
        totalLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");
        Label totalValue = new Label("M " + totalAmountField.getText());
        totalValue.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D4AF37;");

        Label cashLabel = new Label("CASH:");
        cashLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
        Label cashValue = new Label("M " + cashPaidField.getText());
        cashValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #28A745;");

        Label changeLabel = new Label("CHANGE:");
        changeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
        Label changeValue = new Label("M " + changeField.getText());
        changeValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #28A745;");

        totalsGrid.add(totalLabel, 0, 0);
        totalsGrid.add(totalValue, 1, 0);
        totalsGrid.add(cashLabel, 0, 1);
        totalsGrid.add(cashValue, 1, 1);
        totalsGrid.add(changeLabel, 0, 2);
        totalsGrid.add(changeValue, 1, 2);

        // Footer message
        Label footerLabel = new Label("✨ Enjoy Your Meal! ✨");
        footerLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic; -fx-text-fill: #D4AF37;");

        // Close button
        Button closeButton = new Button("✔ CLOSE");
        closeButton.setStyle("-fx-background-color: #D4AF37; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 30; -fx-background-radius: 25; -fx-cursor: hand;");
        closeButton.setOnAction(e -> popupStage.close());

        // Add hover animation to close button
        closeButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), closeButton);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        closeButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), closeButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        // Add all components to receipt card
        receiptCard.getChildren().addAll(
                cashierLabel,
                thankYouLabel,
                timeLabelPopup,
                sep1,
                itemsHeader,
                itemsList,
                sep2,
                totalsGrid,
                footerLabel,
                closeButton
        );

        // Add receipt card to popup layout
        popupLayout.getChildren().add(receiptCard);

        // Create scene and show popup
        Scene popupScene = new Scene(popupLayout, 500, 700);
        popupStage.setScene(popupScene);

        // Add fade-in animation
        FadeTransition ft = new FadeTransition(Duration.millis(500), popupLayout);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        popupStage.show();
    }

    @FXML
    private void resetFields() {
        // Create fade out transition
        FadeTransition ft = new FadeTransition(Duration.millis(300), totalAmountField);
        ft.setFromValue(1.0);
        ft.setToValue(0.3);
        ft.play();

        ft.setOnFinished(e -> {
            riceBeef.setSelected(false);
            riceChicken.setSelected(false);
            marcaronBeef.setSelected(false);
            // Reset Extra Bites checkboxes
            fries.setSelected(false);
            onionRings.setSelected(false);
            chickenWings.setSelected(false);
            garlicBread.setSelected(false);
            mozzarellaSticks.setSelected(false);

            dessertGroup.selectToggle(null);
            drinks.setValue("🍷 Wine - M 10.00");
            totalAmountField.clear();
            cashPaidField.clear();
            changeField.clear();
            changeField.setStyle("");
            totalAmount = 0.0;
            selectedItems.clear();
            refreshReceipt();
            updateItemCount();

            FadeTransition ft2 = new FadeTransition(Duration.millis(300), totalAmountField);
            ft2.setFromValue(0.3);
            ft2.setToValue(1.0);
            ft2.play();
        });
    }

    @FXML
    private void exitApplication() {
        System.exit(0);
    }

    private void refreshReceipt() {
        if (receiptArea != null) {
            receiptArea.getChildren().clear();

            VBox receipt = new VBox(5);
            receipt.setStyle(
                    "-fx-background-color: #F8F9FA;" +
                            "-fx-padding: 15;" +
                            "-fx-background-radius: 10;" +
                            "-fx-border-color: #D4AF37;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-width: 1;"
            );

            Label title = new Label("🧾 ORDER SUMMARY");
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");
            receipt.getChildren().add(title);

            Separator sep = new Separator();
            sep.setStyle("-fx-background-color: #D4AF37;");
            receipt.getChildren().add(sep);

            if (selectedItems.isEmpty()) {
                Label empty = new Label("   No items selected   \n   Select items from menu");
                empty.setStyle("-fx-text-fill: #ADB5BD; -fx-font-size: 12px;");
                receipt.getChildren().add(empty);
            } else {
                Map<String, Integer> counts = new HashMap<>();
                for (String item : selectedItems) {
                    counts.put(item, counts.getOrDefault(item, 0) + 1);
                }

                for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                    String item = entry.getKey();
                    int qty = entry.getValue();
                    double price = getItemPrice(item) * qty;

                    HBox itemRow = new HBox(10);
                    itemRow.setAlignment(Pos.CENTER_LEFT);

                    Label nameLabel = new Label((qty > 1 ? qty + "x " : "") + item);
                    nameLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2C3E50;");

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Label priceLabel = new Label(String.format("M %.2f", price));
                    priceLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #28A745;");

                    itemRow.getChildren().addAll(nameLabel, spacer, priceLabel);
                    receipt.getChildren().add(itemRow);
                }

                Separator sep2 = new Separator();
                sep2.setStyle("-fx-background-color: #D4AF37;");
                receipt.getChildren().add(sep2);

                HBox totalRow = new HBox(10);
                totalRow.setAlignment(Pos.CENTER_LEFT);
                Label totalText = new Label("TOTAL:");
                totalText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2C3E50;");
                Region spacer2 = new Region();
                HBox.setHgrow(spacer2, Priority.ALWAYS);
                Label totalValue = new Label(String.format("M %.2f", totalAmount));
                totalValue.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #D4AF37;");
                totalRow.getChildren().addAll(totalText, spacer2, totalValue);
                receipt.getChildren().add(totalRow);
            }

            receiptArea.getChildren().add(receipt);
        }
    }

    private double getItemPrice(String item) {
        switch(item) {
            // Dinner items
            case "Rice & Beef": return 15.0;
            case "Rice & Chicken": return 12.0;
            case "Macaron & Beef": return 18.0;

            // Extra Bites items
            case "French Fries": return 8.0;
            case "Onion Rings": return 7.0;
            case "Chicken Wings": return 15.0;
            case "Garlic Bread": return 5.0;
            case "Mozzarella Sticks": return 9.0;

            // Dessert items
            case "Custard & Jelly": return 5.0;
            case "Chocolate Cake": return 6.0;
            case "Cupcakes": return 4.0;

            // Drink items
            case "Wine": return 10.0;
            case "Coke": return 5.0;
            case "Juice": return 8.0;

            default: return 0.0;
        }
    }

    private void updateItemCount() {
        if (itemCountLabel != null) {
            int count = selectedItems.size();
            if (count == 0) {
                itemCountLabel.setText("✨ No items");
            } else if (count == 1) {
                itemCountLabel.setText("✨ 1 item");
            } else {
                itemCountLabel.setText("✨ " + count + " items");
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}