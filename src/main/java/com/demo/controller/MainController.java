package com.demo.controller;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.demo.model.StoreItem;
import com.demo.model.Task;
import com.demo.service.DateUpdateService;
import com.demo.service.RepoService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import java.net.URL;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

/**
 * Controller for ParentDashboard.fxml
 *
 * Wire this up in your Application main class:
 *
 *   FXMLLoader loader = new FXMLLoader(getClass().getResource("ParentDashboard.fxml"));
 *   Parent root = loader.load();
 *   Scene scene = new Scene(root, 1100, 760);
 *   primaryStage.setScene(scene);
 *   primaryStage.setTitle("Parent Dashboard");
 *   primaryStage.show();
 */
public class MainController implements Initializable {

    // ── FXML Injections ──────────────────────────────────────
    @FXML private Button  generateCodesBtn;
    @FXML private Label   gaugeScore;
    @FXML private VBox    rewardCodesList;
    @FXML private TextField childName;
    @FXML private PasswordField childPassword;
    @FXML private VBox childrenContainer;
    @FXML private VBox creditsContainer;
    
    @FXML private ComboBox<String> taskChildSelector;
    @FXML private TextField taskNameField;
    @FXML private TextField taskRewardField;
    @FXML private DatePicker taskDueDateField;
    @FXML private ComboBox<String> taskFrequencySelector;
    @FXML private Label taskMessageLabel;
    @FXML private VBox tasksDisplayBox;

    @FXML private TextField storeNameField;
    @FXML private TextField storePriceField;
    @FXML private Label storeImageLabel;
    @FXML private VBox storeInventoryBox;
    @FXML private Label storeMessageLabel;

    @FXML private FlowPane starterStoreList;
    @FXML private FlowPane starterTasksList;

    @FXML
    private HBox childrenScoreboard;

    private File selectedImageFile = null;
    DateUpdateService updater = new DateUpdateService();
    // Total arc sweep used for 100 % on the gauge
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final Random rng = new Random();
    private RepoService repo = new RepoService();
    // ── Lifecycle ────────────────────────────────────────────
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Animate gauge to initial value (78 %)
        updater.updateEverything();
        // Wire button
        generateCodesBtn.setOnAction(e -> generateNewCodes());
        
        if (taskFrequencySelector != null) {
            taskFrequencySelector.getItems().addAll("One-time", "Everyday", "Weekly");
            taskFrequencySelector.getSelectionModel().selectFirst();
        }
        
        if (taskChildSelector != null) {
            taskChildSelector.setOnAction(e -> updateTaskDisplay());
        }

        // Load children list
        refreshCodes();
        refreshChildrenView();
        refreshStoreInventory();
        setLoansContainer();
        setChildrenScores();
        loadStarterPacks();
        System.out.println("setUp");
    }

    // ── Children Add ───────────────────────────────────────
    public void addChild(){
        String name = childName.getText();
        String pass = childPassword.getText();
        if (name == null || name.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            return;
        }
        repo.addChild(name, pass);
        childName.clear();
        childPassword.clear();
        refreshChildrenView();
    }

    private void refreshChildrenView() {
        if (childrenContainer != null) {
            childrenContainer.getChildren().clear();
            List<ChildAccount> children = repo.getData().getChildren();
            if (children != null) {
                for (ChildAccount child : children) {
                    HBox box = new HBox(15);
                    box.setStyle("-fx-padding: 15; -fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #dde3eb; -fx-border-width: 1; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 4, 0, 0, 1);");
                    box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    
                    StackPane iconPane = new StackPane();
                    iconPane.getStyleClass().add("purchase-img-container"); // Reuse this grey rounded box
                    Label iconLabel = new Label("🧒");
                    iconLabel.setStyle("-fx-font-size: 24;");
                    iconPane.getChildren().add(iconLabel);
                    
                    VBox details = new VBox(5);
                    Label nameLbl = new Label(child.getName());
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 15; -fx-text-fill: #2c3e55;");
                    Label passLbl = new Label("Password: " + child.getPassword() + "  |  Balance: " + child.getBalance() + " Coins");
                    passLbl.setStyle("-fx-text-fill: #6b7a8d; -fx-font-size: 12;");
                    details.getChildren().addAll(nameLbl, passLbl);
                    
                    box.getChildren().addAll(iconPane, details);
                    childrenContainer.getChildren().add(box);
                }
                
                if (taskChildSelector != null) {
                    taskChildSelector.getItems().clear();
                    for (ChildAccount child : children) {
                        taskChildSelector.getItems().add(child.getName());
                    }
                }
            }
        }
    }


    private void setChildrenScores(){
        ParentAccount parentAccount = repo.getData();
        List<ChildAccount> children = parentAccount.getChildren();
        for (ChildAccount child:children){
            if (child.getScore()!=null){
                child.updateScore();
                addChildToScoreboard(child);
            }
        }
        repo.save(parentAccount);
    }
    public void setLoansContainer() {
        if (creditsContainer != null) {
            creditsContainer.getStyleClass().add("credits-container");
            creditsContainer.getChildren().clear();

            ParentAccount parentAccount = repo.getData();
            List<ChildAccount> children = parentAccount.getChildren();
            for (ChildAccount child : children) {
                if (child.loan > 0.0) {
                    HBox creditRow = new HBox();
                    creditRow.getStyleClass().add("credit-row");

                    VBox infoBox = new VBox();
                    infoBox.getStyleClass().add("credit-info");

                    Label nameLabel = new Label(child.getName());
                    nameLabel.getStyleClass().add("credit-name");

                    Label amountLabel = new Label(String.format("$%.2f", child.getBalance()));
                    amountLabel.getStyleClass().add("credit-amount");

                    infoBox.getChildren().addAll(nameLabel, amountLabel);

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);


                    Button notApprovedBtn = new Button();
                    notApprovedBtn.getStyleClass().add("btn-not-approved");
                    if (child.loanApproved){
                        notApprovedBtn.setText("Approved");
                        notApprovedBtn.setStyle("-fx-background-color: #008000FF;");
                    }else{
                        notApprovedBtn.setText("Not Approved");
                        notApprovedBtn.setStyle("-fx-background-color: #FF0000FF;");
                        notApprovedBtn.setOnAction(event->{
                            notApprovedBtn.setStyle("-fx-background-color: #008000FF;");
                            notApprovedBtn.setText("Approved");
                            child.loanApproved = true;
                            repo.save(parentAccount);

                        });
                    }


                    creditRow.getChildren().addAll(infoBox, spacer, notApprovedBtn);
                    creditsContainer.getChildren().add(creditRow);
                }
            }
        } else {
            System.out.println("creditsContainer is null");
        }
    }



    @FXML
    public void addTask() {
        String selectedChild = taskChildSelector.getValue();
        String taskName = taskNameField.getText();
        String rewardStr = taskRewardField.getText();

        if (selectedChild == null || selectedChild.trim().isEmpty() || taskName == null || taskName.trim().isEmpty()) {
            taskMessageLabel.setText("Select a child and enter a task name.");
            taskMessageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12;");
            taskMessageLabel.setVisible(true);
            return;
        }

        int reward = 0;
        if (rewardStr != null && !rewardStr.trim().isEmpty()) {
            try {
                reward = Integer.parseInt(rewardStr.trim());
            } catch (NumberFormatException e) {
                taskMessageLabel.setText("Reward must be a valid number.");
                taskMessageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12;");
                taskMessageLabel.setVisible(true);
                return;
            }
        }

        ParentAccount parent = repo.getData();
        if (parent != null && parent.getChildren() != null) {
            for (ChildAccount child : parent.getChildren()) {
                if (child.getName().equals(selectedChild)) {
                    String frequency = taskFrequencySelector != null && taskFrequencySelector.getValue() != null ? taskFrequencySelector.getValue() : "One-time";
                    String dueDate = taskDueDateField != null && taskDueDateField.getValue() != null ? taskDueDateField.getValue().toString() : "";
                    
                    child.addTask(new Task(taskName, reward, frequency, dueDate));
                    repo.save(parent);
                    
                    taskMessageLabel.setText("Task assigned successfully to " + selectedChild + "!");
                    taskMessageLabel.setText("Task assigned successfully to " + selectedChild + "!");
                    taskMessageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12;");
                    taskMessageLabel.setVisible(true);
                    
                    taskNameField.clear();
                    taskRewardField.clear();
                    if (taskDueDateField != null) taskDueDateField.setValue(null);
                    
                    updateTaskDisplay();
                    return;
                }
            }
        }
    }

    private void updateTaskDisplay() {
        if (tasksDisplayBox == null) return;
        String selectedChild = taskChildSelector.getValue();
        tasksDisplayBox.getChildren().clear();
        if (selectedChild == null || selectedChild.trim().isEmpty()) {
            Label placeholder = new Label("Select a child to view their tasks.");
            placeholder.setStyle("-fx-text-fill: #6b7a8d; -fx-font-size: 14;");
            tasksDisplayBox.getChildren().add(placeholder);
            return;
        }

        ParentAccount parent = repo.getData();
        if (parent != null && parent.getChildren() != null) {
            for (ChildAccount child : parent.getChildren()) {
                if (child.getName().equals(selectedChild)) {
                    if (child.getTasks() == null || child.getTasks().isEmpty()) {
                        Label placeholder = new Label(selectedChild + " has no pending tasks.");
                        placeholder.setStyle("-fx-text-fill: #6b7a8d; -fx-font-size: 14;");
                        tasksDisplayBox.getChildren().add(placeholder);
                    } else {
                        for (Task t : child.getTasks()) {
                            VBox taskCard = new VBox(5);
                            taskCard.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 6; -fx-border-color: #dde3eb; -fx-border-radius: 6;");
                            Label title = new Label((t.isCompleted() ? "✅ " : "⏳ ") + t.getName());
                            title.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #2c3e55;");
                            Label details = new Label("Reward: " + t.getReward() + " | Frequency: " + t.getFrequency() + (t.getDueDate() != null && !t.getDueDate().isEmpty() ? " | Due: " + t.getDueDate() : ""));
                            details.setStyle("-fx-font-size: 12; -fx-text-fill: #6b7a8d;");
                            taskCard.getChildren().addAll(title, details);
                            tasksDisplayBox.getChildren().add(taskCard);
                        }
                    }
                    return;
                }
            }
        }
    }


    private void refreshCodes(){
        List<String> codes = repo.getData().getCodes();
        for (int i = 0; i < codes.size(); i++) {
            Label lbl = new Label(codes.get(i));
            lbl.getStyleClass().add("code-item");
            lbl.setMaxWidth(Double.MAX_VALUE);
            rewardCodesList.getChildren().add(lbl);
        }
    }

    @FXML
    public void addProduct() {
        String name = storeNameField.getText();
        String priceStr = storePriceField.getText();

        if (name == null || name.trim().isEmpty() || priceStr == null || priceStr.trim().isEmpty()) {
            storeMessageLabel.setText("Name and Price are required.");
            storeMessageLabel.setStyle("-fx-text-fill: red;");
            storeMessageLabel.setVisible(true);
            return;
        }

        double price = 0;
        try {
            price = Double.parseDouble(priceStr.trim());
        } catch (NumberFormatException e) {
            storeMessageLabel.setText("Price must be a valid number.");
            storeMessageLabel.setStyle("-fx-text-fill: red;");
            storeMessageLabel.setVisible(true);
            return;
        }
        
        String imageURL = "";
        if (selectedImageFile != null) {
            String fileName = selectedImageFile.getName();
            File srcDest = new File("src/main/resources/store/" + fileName);
            File targetDest = new File("target/classes/store/" + fileName);
            try {
                if (!srcDest.exists()) Files.copy(selectedImageFile.toPath(), srcDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (targetDest.getParentFile() != null && targetDest.getParentFile().exists()) {
                    if (!targetDest.exists()) Files.copy(selectedImageFile.toPath(), targetDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                imageURL = fileName;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }



        ParentAccount parent = repo.getData();
        if (parent != null) {
            StoreItem item = new StoreItem(name, price, imageURL);
            parent.getStoreCatalogs().add(item);
            repo.save(parent);

            storeMessageLabel.setText("Product added to catalog!");
            storeMessageLabel.setStyle("-fx-text-fill: green;");
            storeMessageLabel.setVisible(true);

            storeNameField.clear();
            storePriceField.clear();
            storeImageLabel.setText("No file selected");
            selectedImageFile = null;
            
            refreshStoreInventory();
        }
    }

    private void refreshStoreInventory() {
        if (storeInventoryBox == null) return;
        storeInventoryBox.getChildren().clear();
        ParentAccount parent = repo.getData();
        if (parent != null && parent.getStoreCatalogs() != null && !parent.getStoreCatalogs().isEmpty()) {
            for (StoreItem item : parent.getStoreCatalogs()) {
                HBox pCard = new HBox(10);
                pCard.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 6; -fx-border-color: #dde3eb; -fx-border-radius: 6;");
                pCard.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                
                if (item.getImageURL() != null && !item.getImageURL().trim().isEmpty()) {
                    try {
                        String imgPath = new File("src/main/resources/store/" + item.getImageURL()).toURI().toString();
                        javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(imgPath, true));
                        imageView.setFitWidth(40);
                        imageView.setFitHeight(40);
                        imageView.setPreserveRatio(true);
                        pCard.getChildren().add(imageView);
                    } catch (Exception e) {
                        System.err.println("Could not load image: " + item.getImageURL());
                    }
                }
                
                VBox infoBox = new VBox(5);
                Label title = new Label("🛍 " + item.getName());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #2c3e55;");
                Label details = new Label("Price: " + item.getPrice() + " Coins");
                details.setStyle("-fx-font-size: 12; -fx-text-fill: #6b7a8d;");
                infoBox.getChildren().addAll(title, details);
                
                pCard.getChildren().add(infoBox);
                storeInventoryBox.getChildren().add(pCard);
            }
        } else {
            Label placeholder = new Label("Your store catalog is empty.");
            placeholder.setStyle("-fx-text-fill: #6b7a8d; -fx-font-size: 14;");
            storeInventoryBox.getChildren().add(placeholder);
        }
    }

    @FXML
    public void handleLogout() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/demo/fxml/Login.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) storeNameField.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root, 1100, 760));
            stage.show();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void browseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        Window stage = storeNameField.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            selectedImageFile = file;
            storeImageLabel.setText(file.getName());
        }
    }


    private void addChildToScoreboard(ChildAccount child) {
        Integer score = child.getScore();

        // outer VBox (the child you are adding to the HBox)
        VBox outer = new VBox();
        outer.setPrefHeight(180);
        outer.setPrefWidth(82);
        outer.setAlignment(javafx.geometry.Pos.BOTTOM_CENTER);
        outer.setSpacing(5);

        // child name label
        Label nameLabel = new Label(child.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e55;");

        // inner colored VBox
        VBox coloredBox = new VBox();
        coloredBox.setPrefHeight(154);
        coloredBox.setPrefWidth(413);
        coloredBox.setStyle("-fx-background-color: #00c6ff;");

        // white inner box
        VBox whiteBox = new VBox();
        whiteBox.setPrefHeight((100-score)*1.54);
        whiteBox.setPrefWidth(45);
        whiteBox.setStyle("-fx-background-color: white;");

        coloredBox.getChildren().add(whiteBox);

        // label
        Label label = new Label(""+score);
        label.setPrefHeight(27);
        label.setPrefWidth(80);
        label.setStyle("-fx-background-color: black; -fx-text-fill: white; -fx-alignment: center; -fx-font-weight: bold;");

        // assemble VBox
        outer.getChildren().addAll(nameLabel, coloredBox, label);

        // add to existing HBox
        childrenScoreboard.getChildren().add(outer);
    }

    private void generateNewCodes() {
        ParentAccount data = repo.getData();
        data.resetCodes();
        rewardCodesList.getChildren().clear();
        for (int i = 0; i < 10; i++) {
            String randCode =randomCode();
            data.addToCodes(randCode);
            Label lbl = new Label(randCode);
            lbl.getStyleClass().add("code-item");
            lbl.setMaxWidth(Double.MAX_VALUE);
            rewardCodesList.getChildren().add(lbl);
        }
        repo.save(data);

    }

    private void loadStarterPacks() {
        if (starterStoreList == null || starterTasksList == null) return;
        starterStoreList.getChildren().clear();
        starterTasksList.getChildren().clear();

        List<StoreItem> starterStoreItems = java.util.Arrays.asList(
            new StoreItem("Ice Cream", 50.0, "starter_icecream.png"),
            new StoreItem("Virtual Game", 300.0, "starter_game.png"),
            new StoreItem("New Bike", 5000.0, "starter_bike.png")
        );

        for (StoreItem item : starterStoreItems) {
            VBox card = new VBox(10);
            card.setStyle("-fx-background-color: white; -fx-padding: 16; -fx-background-radius: 12; -fx-border-color: #e2e8f0; -fx-border-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");
            card.setAlignment(javafx.geometry.Pos.CENTER);
            card.setPrefWidth(200);

            Label title = new Label("🛍 " + item.getName());
            title.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #2c3e55;");
            Label price = new Label(item.getPrice() + " Coins");
            price.setStyle("-fx-font-size: 12; -fx-text-fill: #f59e0b;");
            
            Button addBtn = new Button("+ Add to Child");
            addBtn.setStyle("-fx-background-color: linear-gradient(to right, #00c6ff, #0072ff); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
            addBtn.setOnAction(e -> showAssignStoreDialog(item));

            card.getChildren().addAll(title, price, addBtn);
            starterStoreList.getChildren().add(card);
        }

        List<Task> starterTasks = java.util.Arrays.asList(
            new Task("Clean Room", 50, "Weekly", ""),
            new Task("Do Homework", 20, "Everyday", ""),
            new Task("Read a Book", 30, "One-time", "")
        );

        for (Task task : starterTasks) {
            VBox card = new VBox(10);
            card.setStyle("-fx-background-color: white; -fx-padding: 16; -fx-background-radius: 12; -fx-border-color: #e2e8f0; -fx-border-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");
            card.setAlignment(javafx.geometry.Pos.CENTER);
            card.setPrefWidth(200);

            Label title = new Label("✅ " + task.getName());
            title.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #2c3e55;");
            Label reward = new Label(task.getReward() + " Coins | " + task.getFrequency());
            reward.setStyle("-fx-font-size: 12; -fx-text-fill: #10b981;");
            
            Button addBtn = new Button("+ Assign to Child");
            addBtn.setStyle("-fx-background-color: linear-gradient(to right, #11998e, #38ef7d); -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
            addBtn.setOnAction(e -> showAssignTaskDialog(task));

            card.getChildren().addAll(title, reward, addBtn);
            starterTasksList.getChildren().add(card);
        }
    }

    private void showAssignStoreDialog(StoreItem item) {
        ParentAccount parent = repo.getData();
        if (parent.getChildren() == null || parent.getChildren().isEmpty()) return;

        javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>();
        dialog.setTitle("Assign Store Product");
        dialog.setHeaderText("Add '" + item.getName() + "' to a child's store:");
        dialog.setContentText("Choose a child:");
        for (ChildAccount c : parent.getChildren()) {
            dialog.getItems().add(c.getName());
        }
        if (!dialog.getItems().isEmpty()) dialog.setSelectedItem(dialog.getItems().get(0));

        dialog.showAndWait().ifPresent(childName -> {
            StoreItem newItem = new StoreItem(item.getName(), item.getPrice(), item.getImageURL(), childName);
            parent.getStoreCatalogs().add(newItem);
            repo.save(parent);
            refreshStoreInventory();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText(item.getName() + " was successfully added to " + childName + "'s store catalog!");
            alert.showAndWait();
        });
    }

    private void showAssignTaskDialog(Task task) {
        ParentAccount parent = repo.getData();
        if (parent.getChildren() == null || parent.getChildren().isEmpty()) return;

        javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>();
        dialog.setTitle("Assign Starter Task");
        dialog.setHeaderText("Assign '" + task.getName() + "' to a child:");
        dialog.setContentText("Choose a child:");
        for (ChildAccount c : parent.getChildren()) {
            dialog.getItems().add(c.getName());
        }
        if (!dialog.getItems().isEmpty()) dialog.setSelectedItem(dialog.getItems().get(0));

        dialog.showAndWait().ifPresent(childName -> {
            for (ChildAccount c : parent.getChildren()) {
                if (c.getName().equals(childName)) {
                    c.addTask(new Task(task.getName(), task.getReward(), task.getFrequency(), task.getDueDate()));
                    repo.save(parent);
                    updateTaskDisplay();
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                    alert.setHeaderText(null);
                    alert.setContentText("Task assigned successfully to " + childName + "!");
                    alert.showAndWait();
                    break;
                }
            }
        });
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(CHARS.charAt(rng.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}