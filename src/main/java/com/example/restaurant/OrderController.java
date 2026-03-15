package com.example.restaurant;

import javafx.animation.*;
import javafx.fxml.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.URL;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class OrderController implements Initializable {

    private static final String[][] DINNER_ITEMS = {
            {"Pap, Moroho & Grilled Chicken",  "29.99"},
            {"Pap, Moroho & BBQ Ribs",         "79.99"},
            {"Pasta Primavera",                "79.99"},
            {"Fish & Chips",                   "49.99"},
            {"Pap & Beef Steak",               "59.99"},
            {"Veggie Burger",                  "49.99"}
    };
    private static final String[][] DESSERT_ITEMS = {
            {"None",             "0.00"},
            {"Chocolate Cake",   "54.99"},
            {"Ice Cream Sundae", "23.99"},
            {"Cheesecake",       "55.99"},
            {"Apple Pie",        "35.49"}
    };
    private static final String[][] DRINK_ITEMS = {
            {"Water",        "5.00"},
            {"Soda",         "9.99"},
            {"Lemonade",     "15.49"},
            {"Iced Tea",     "20.00"},
            {"Motoho",       "15.00"},
            {"Orange Juice", "12.99"},
            {"Coffee",       "25.00"}
    };
    private static final double TAX_RATE = 0.10;

    public Circle headerLogoCircle;
    public VBox   summaryPanel;

    @FXML
    private Label     greetingLabel;
    @FXML
    private Label     clockLabel;
    @FXML
    private VBox      menuPanel;
    @FXML
    private VBox      orderItemsBox;
    @FXML
    private Label     subtotalLabel;
    @FXML
    private Label     taxLabel;
    @FXML
    private Label     totalLabel;
    @FXML
    private TextField cashField;
    @FXML
    private Label     changeLabel;
    @FXML
    private VBox      receiptBox;
    @FXML
    private Label     receiptPathLabel;

    private String      customerName       = "";
    private CheckBox[]  dinnerCheckboxes;
    private ToggleGroup dessertGroup;
    private MenuButton  drinkMenuBtn;
    private String      selectedDrink      = "Water";
    private double      selectedDrinkPrice = 5.00;
    private Timeline    clockTimeline;

    public void initData(String name) {
        this.customerName = name;
        greetingLabel.setText("Welcome, " + name + "!");
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        buildMenuPanel();
        recalculate();
        startClock();
        cashField.textProperty().addListener((obs, o, n) -> recalculate());
    }


    private void buildMenuPanel() {
        menuPanel.getChildren().addAll(
                buildDinnerSection(),
                buildDessertSection(),
                buildDrinkSection()
        );
    }

    private VBox buildDinnerSection() {
        VBox section = sectionBox("🍖  Dinner");
        dinnerCheckboxes = new CheckBox[DINNER_ITEMS.length];
        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(9);
        grid.setPadding(new Insets(8, 0, 0, 4));
        for (int i = 0; i < DINNER_ITEMS.length; i++) {
            CheckBox cb = new CheckBox(DINNER_ITEMS[i][0] + "   M" + DINNER_ITEMS[i][1]);
            cb.setStyle("-fx-font-size: 13px; -fx-text-fill: #3d1a00;");
            cb.selectedProperty().addListener((obs, o, n) -> recalculate());
            dinnerCheckboxes[i] = cb;
            grid.add(cb, i % 2, i / 2);
        }
        section.getChildren().add(grid);
        return section;
    }

    private VBox buildDessertSection() {
        VBox section = sectionBox("🍰  Dessert");
        dessertGroup = new ToggleGroup();
        FlowPane flow = new FlowPane(10, 8);
        flow.setPadding(new Insets(8, 0, 0, 4));
        for (String[] item : DESSERT_ITEMS) {
            String label = item[0].equals("None") ? "None" : item[0] + "  M" + item[1];
            RadioButton rb = new RadioButton(label);
            rb.setToggleGroup(dessertGroup);
            rb.setStyle("-fx-font-size: 13px; -fx-text-fill: #3d1a00;");
            rb.setUserData(item[1]);
            if (item[0].equals("None")) rb.setSelected(true);
            rb.selectedProperty().addListener((obs, o, n) -> recalculate());
            flow.getChildren().add(rb);
        }
        section.getChildren().add(flow);
        return section;
    }

    private VBox buildDrinkSection() {
        VBox section = sectionBox("🥤  Drinks");
        drinkMenuBtn = new MenuButton("Water  (M5.00)");
        drinkMenuBtn.setStyle(
                "-fx-background-color: #7a1f1f; -fx-text-fill: white;" +
                        "-fx-font-size: 13px; -fx-background-radius: 8;" +
                        "-fx-cursor: hand; -fx-padding: 8 20;"
        );
        drinkMenuBtn.setMinWidth(200);
        for (String[] item : DRINK_ITEMS) {
            String label = item[0] + "  (M" + item[1] + ")";
            MenuItem mi = new MenuItem(label);
            mi.setOnAction(e -> {
                selectedDrink      = item[0];
                selectedDrinkPrice = Double.parseDouble(item[1]);
                drinkMenuBtn.setText(label);
                recalculate();
            });
            drinkMenuBtn.getItems().add(mi);
        }
        HBox wrap = new HBox(drinkMenuBtn);
        wrap.setPadding(new Insets(8, 0, 0, 4));
        section.getChildren().add(wrap);
        return section;
    }

    private VBox sectionBox(String title) {
        VBox box = new VBox(6);
        box.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #e8d5b0; -fx-border-width: 1;" +
                        "-fx-border-radius: 12; -fx-padding: 14 18;"
        );
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.06));
        shadow.setRadius(8);
        box.setEffect(shadow);
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #7a1f1f;");
        Rectangle sep = new Rectangle(320, 1.5);
        sep.setFill(Color.web("#e8d5b0"));
        box.getChildren().addAll(heading, sep);
        return box;
    }

    private void recalculate() {
        if (dinnerCheckboxes == null) return;
        orderItemsBox.getChildren().clear();
        double sub = 0;

        for (int i = 0; i < DINNER_ITEMS.length; i++) {
            if (dinnerCheckboxes[i].isSelected()) {
                double p = Double.parseDouble(DINNER_ITEMS[i][1]);
                sub += p;
                addSummaryRow(DINNER_ITEMS[i][0], p);
            }
        }

        if (dessertGroup != null && dessertGroup.getSelectedToggle() != null) {
            double p = Double.parseDouble((String) dessertGroup.getSelectedToggle().getUserData());
            if (p > 0) {
                RadioButton rb = (RadioButton) dessertGroup.getSelectedToggle();
                String name = rb.getText().replaceAll("\\s+M[\\d.]+$", "");
                sub += p;
                addSummaryRow(name, p);
            }
        }

        if (selectedDrinkPrice > 0) {
            sub += selectedDrinkPrice;
            addSummaryRow(selectedDrink, selectedDrinkPrice);
        }

        double tax   = sub * TAX_RATE;
        double total = sub + tax;

        subtotalLabel.setText(String.format("Subtotal:   M%.2f", sub));
        taxLabel.setText(String.format("Tax (10%%):  M%.2f", tax));
        totalLabel.setText(String.format("TOTAL:   M%.2f", total));

        String cashText = cashField.getText().trim();
        if (!cashText.isEmpty()) {
            try {
                double cash   = Double.parseDouble(cashText);
                double change = cash - total;
                if (change < 0) {
                    changeLabel.setText(String.format("Change:  -M%.2f  ⚠ Insufficient", Math.abs(change)));
                    changeLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #cc0000;");
                } else {
                    changeLabel.setText(String.format("Change:   M%.2f", change));
                    changeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1a7a1a;");
                }
            } catch (NumberFormatException ex) {
                changeLabel.setText("Change:   (invalid amount)");
                changeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #cc0000;");
            }
        } else {
            changeLabel.setText("Change:   M0.00");
            changeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1a7a1a;");
        }
    }

    private void addSummaryRow(String name, double price) {
        HBox row = new HBox();
        Label n = new Label("• " + name);
        n.setStyle("-fx-font-size: 12px; -fx-text-fill: #3d1a00;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label p = new Label(String.format("M%.2f", price));
        p.setStyle("-fx-font-size: 12px; -fx-text-fill: #7a1f1f; -fx-font-weight: bold;");
        row.getChildren().addAll(n, spacer, p);
        orderItemsBox.getChildren().add(row);
    }

    private double calcSubtotal() {
        double sub = 0;
        for (int i = 0; i < DINNER_ITEMS.length; i++)
            if (dinnerCheckboxes[i].isSelected())
                sub += Double.parseDouble(DINNER_ITEMS[i][1]);
        if (dessertGroup.getSelectedToggle() != null)
            sub += Double.parseDouble((String) dessertGroup.getSelectedToggle().getUserData());
        sub += selectedDrinkPrice;
        return sub;
    }

    @FXML
    private void onPlaceOrderClicked() {
        List<String> errors = new ArrayList<>();

        boolean anyDinner = false;
        for (CheckBox cb : dinnerCheckboxes) if (cb.isSelected()) { anyDinner = true; break; }
        if (!anyDinner) errors.add("Please select at least one dinner item.");

        String cashText = cashField.getText().trim();
        if (cashText.isEmpty()) {
            errors.add("Please enter the cash paid / amount tendered.");
        } else {
            try {
                double cash  = Double.parseDouble(cashText);
                double total = calcSubtotal() * (1 + TAX_RATE);
                if (cash < total)
                    errors.add(String.format("Cash paid (M%.2f) is less than total (M%.2f).", cash, total));
            } catch (NumberFormatException ex) {
                errors.add("Cash paid must be a valid number.");
            }
        }

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation Error");
            alert.setHeaderText("Please correct the following:");
            alert.setContentText(String.join("\n", errors));
            alert.showAndWait();
            return;
        }

        String now    = new SimpleDateFormat("EEEE, MMMM d, yyyy  hh:mm:ss a").format(new Date());
        double sub    = calcSubtotal();
        double tax    = sub * TAX_RATE;
        double total  = sub + tax;
        double cash   = Double.parseDouble(cashField.getText().trim());
        double change = cash - total;

        List<DBHelper.OrderItem> dbItems = new ArrayList<>();

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("              TASTY BITES RESTAURANT\n");
        sb.append("            Fine Dining At Your Fingertips\n");
        sb.append("============================================================\n\n");
        sb.append("Customer    : ").append(customerName).append("\n");
        sb.append("Date & Time : ").append(now).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("ITEMS ORDERED\n");
        sb.append("------------------------------------------------------------\n");

        for (int i = 0; i < DINNER_ITEMS.length; i++) {
            if (dinnerCheckboxes[i].isSelected()) {
                double p = Double.parseDouble(DINNER_ITEMS[i][1]);
                sb.append(String.format("  %-32s M%6.2f\n", DINNER_ITEMS[i][0], p));
                dbItems.add(new DBHelper.OrderItem(DINNER_ITEMS[i][0], "dinner", p));
            }
        }

        if (dessertGroup.getSelectedToggle() != null) {
            double dp = Double.parseDouble((String) dessertGroup.getSelectedToggle().getUserData());
            if (dp > 0) {
                RadioButton rb = (RadioButton) dessertGroup.getSelectedToggle();
                String dname = rb.getText().replaceAll("\\s+M[\\d.]+$", "");
                sb.append(String.format("  %-32s M%6.2f\n", dname, dp));
                dbItems.add(new DBHelper.OrderItem(dname, "dessert", dp));
            }
        }

        if (selectedDrinkPrice > 0) {
            sb.append(String.format("  %-32s M%6.2f\n", selectedDrink, selectedDrinkPrice));
            dbItems.add(new DBHelper.OrderItem(selectedDrink, "drink", selectedDrinkPrice));
        }

        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("  %-32s M%6.2f\n", "Subtotal:",  sub));
        sb.append(String.format("  %-32s M%6.2f\n", "Tax (10%):", tax));
        sb.append("============================================================\n");
        sb.append(String.format("  %-32s M%6.2f\n", "TOTAL:",     total));
        sb.append("============================================================\n\n");
        sb.append(String.format("  %-32s M%6.2f\n", "Cash Paid:", cash));
        sb.append(String.format("  %-32s M%6.2f\n", "Change:",    change));
        sb.append("\n------------------------------------------------------------\n");
        sb.append("     Thank you for dining at Tasty Bites Restaurant!\n");
        sb.append("         Please come again. Have a great day!\n");
        sb.append("============================================================\n");


        int orderId = -1;
        try {
            orderId = DBHelper.saveOrder(customerName, sub, tax, total, cash, change, dbItems);
        } catch (SQLException ex) {
            Alert dbErr = new Alert(Alert.AlertType.WARNING);
            dbErr.setTitle("Database Warning");
            dbErr.setHeaderText("Order could not be saved to database.");
            dbErr.setContentText("Error: " + ex.getMessage() +
                    "\n\nThe receipt will still be saved as a file.");
            dbErr.showAndWait();
        }

        String fileName = "receipt_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";
        File file = new File(System.getProperty("user.dir"), fileName);


        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.print(sb);
            if (orderId > 0) {
                pw.println("DB Order ID : #" + orderId);
            }

            receiptPathLabel.setText(file.getAbsolutePath());
            receiptBox.setVisible(true);
            receiptBox.setManaged(true);

            String dbLine = orderId > 0
                    ? "\nDatabase Order ID: #" + orderId
                    : "\n(Order not saved to database)";

            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Order Placed!");
            ok.setHeaderText("✅  Order placed successfully!");
            ok.setContentText("Change due: M" + String.format("%.2f", change) +
                    dbLine +
                    "\n\nReceipt saved to:\n" + file.getAbsolutePath());
            ok.showAndWait();
        } catch (IOException ex) {
            Alert err = new Alert(Alert.AlertType.ERROR);
            err.setTitle("Save Error");
            err.setHeaderText("Could not save receipt file.");
            err.setContentText(ex.getMessage());
            err.showAndWait();
        }
    }

    @FXML
    private void onResetClicked() {
        for (CheckBox cb : dinnerCheckboxes) cb.setSelected(false);
        for (Toggle t : dessertGroup.getToggles()) {
            RadioButton rb = (RadioButton) t;
            if (rb.getText().equals("None")) { rb.setSelected(true); break; }
        }
        selectedDrink      = "Water";
        selectedDrinkPrice = 5.00;
        drinkMenuBtn.setText("Water  (M5.00)");
        cashField.clear();
        receiptBox.setVisible(false);
        receiptBox.setManaged(false);
        recalculate();
    }

    @FXML
    private void onExitClicked() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText("What would you like to do?");
        ButtonType backBtn  = new ButtonType("Back to Login");
        ButtonType closeBtn = new ButtonType("Exit Application");
        alert.getButtonTypes().setAll(backBtn, closeBtn, ButtonType.CANCEL);

        alert.showAndWait().ifPresent(response -> {
            if (response == backBtn) {
                stopClock();
                try {
                    FXMLLoader loader = new FXMLLoader(
                            HelloApplication.class.getResource("hello-view.fxml"));
                    Scene scene = new Scene(loader.load(), 620, 480);
                    Stage stage = (Stage) cashField.getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("Tasty Bites Restaurant System");
                } catch (IOException ex) { ex.printStackTrace(); }
            } else if (response == closeBtn) {
                stopClock();
                ((Stage) cashField.getScene().getWindow()).close();
            }
        });
    }


    private void startClock() {
        updateClock();
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateClock()));
        clockTimeline.setCycleCount(Timeline.INDEFINITE);
        clockTimeline.play();
    }

    private void updateClock() {
        clockLabel.setText("🕒  " + new SimpleDateFormat("EEE, MMM d  hh:mm:ss a").format(new Date()));
    }

    private void stopClock() {
        if (clockTimeline != null) clockTimeline.stop();
    }
}