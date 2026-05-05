package com.demo.controller;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.demo.model.Session;
import com.demo.model.StoreItem;
import com.demo.model.Task;
import com.demo.service.DateUpdateService;
import com.demo.service.RepoService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainChildController implements Initializable {

    // ── FXML Injections ──────────────────────────────────────
    @FXML private Label childNameLabel;
    @FXML private Label balanceAmount;
    @FXML private TextField loanAmount;
    @FXML private ScrollPane tasksTab;
    @FXML private ScrollPane creditsTab;
    @FXML private ScrollPane storeTab;
    @FXML private VBox childTasksList;
    @FXML private FlowPane childStoreList;
    @FXML private Label LoanBalance;
    @FXML private VBox tasksHistoryContainer;
    
    @FXML private Label dashboardBalance;
    @FXML private TextField sendRecipientInput;
    @FXML private TextField sendAmountInput;
    @FXML private TextField requestRealMoneyInput;
    @FXML private VBox transactionsHistoryContainer;
    @FXML private VBox sendMoneyCard;
    
    // Internal state
    private final RepoService repoService = new RepoService();
    private ParentAccount parentAccount;
    private ChildAccount currentChild;
    private int TasksHistoryCount;
    private int TransactionsHistoryCount;
    private DateUpdateService dateupper;
    // ── Lifecycle ────────────────────────────────────────────
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dateupper = new DateUpdateService();
        dateupper.updateEverything();
        parentAccount = repoService.getData();
        TasksHistoryCount = 0;
        TransactionsHistoryCount = 0;
        if (parentAccount != null && Session.getCurrentUsername() != null) {
            for (ChildAccount child : parentAccount.getChildren()) {
                if (child.getName().equals(Session.getCurrentUsername())) {
                    currentChild = child;
                    break;
                }
            }
        }
        
        if (currentChild != null) {
            childNameLabel.setText("Hi, " + currentChild.getName() + "! 👋");
            
            if (currentChild.loanOwed != null && currentChild.loanOwed > 0 && currentChild.loanDate != null) {
                if (java.time.LocalDate.now().isAfter(currentChild.loanDate.plusDays(7))) {
                    double owed = currentChild.loanOwed;
                    double balance = currentChild.getBalance();
                    if (balance >= owed) {
                        currentChild.setBalance(balance - owed);
                        currentChild.loanOwed = 0.0;
                        currentChild.loan = 0.0;
                        currentChild.loanApproved = false;
                        repoService.save(parentAccount);
                        showAlert(javafx.scene.control.Alert.AlertType.INFORMATION, "Loan Repaid", "Your loan of " + owed + " coins was overdue and has been fully repaid from your balance.");
                    } else {
                        currentChild.setBalance(0.0);
                        currentChild.loanOwed = owed - balance;
                        repoService.save(parentAccount);
                        showAlert(javafx.scene.control.Alert.AlertType.WARNING, "Loan Overdue", "Your loan is overdue! We deducted your remaining balance of " + balance + " coins. You still owe " + currentChild.loanOwed + " coins.");
                    }
                }
            }

            refreshBalance();
            refreshLoan();
            loadTasks();
            loadStoreItems();
            updateEverything();
            updateTransactions();
            
            if (parentAccount.getChildren().size() <= 1 && sendMoneyCard != null) {
                sendMoneyCard.setVisible(false);
                sendMoneyCard.setManaged(false);
            }
        } else {
            childNameLabel.setText("Hi! 👋");
            balanceAmount.setText("0.0 Coins");
        }

    }

    // ── Navigation ───────────────────────────────────────────
    @FXML
    public void takeLoan(){
        if (currentChild.loanOwed != null && currentChild.loanOwed > 0) {
            showAlert(javafx.scene.control.Alert.AlertType.WARNING, "Loan Already Active", "You cannot request another loan while you still have an active one.");
            return;
        }

        try {
            double amount = Double.parseDouble(loanAmount.getText());
            if (amount > 50){
                currentChild.takeLoan(amount);
                currentChild.loanOwed = amount;
                currentChild.loanDate = java.time.LocalDate.now();
                currentChild.loanApproved = false;
                repoService.save(parentAccount);
                showAlert(javafx.scene.control.Alert.AlertType.INFORMATION, "Loan Requested", "Your loan request has been sent to your parents.");
                loanAmount.clear();
            } else {
                showAlert(javafx.scene.control.Alert.AlertType.WARNING, "Invalid Amount", "Loan amount must be greater than 50.");
            }
        } catch (NumberFormatException e) {
            showAlert(javafx.scene.control.Alert.AlertType.ERROR, "Invalid Input", "Please enter a valid number.");
        }
    }

    @FXML
    public void handleSendMoney() {
        String recipient = sendRecipientInput.getText();
        String amountStr = sendAmountInput.getText();
        
        if (recipient == null || recipient.trim().isEmpty() || amountStr == null || amountStr.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Info", "Please provide a recipient name and an amount.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showAlert(Alert.AlertType.WARNING, "Invalid Amount", "Please enter an amount greater than 0.");
                return;
            }
            if (currentChild.getBalance() < amount) {
                showAlert(Alert.AlertType.WARNING, "Insufficient Funds", "You do not have enough coins to send this amount.");
                return;
            }

            ChildAccount recipientAccount = null;
            for (ChildAccount c : parentAccount.getChildren()) {
                if (c.getName().equalsIgnoreCase(recipient.trim())) {
                    recipientAccount = c;
                    break;
                }
            }

            if (recipientAccount == null) {
                showAlert(Alert.AlertType.ERROR, "Not Found", "We couldn't find a sibling named " + recipient);
                return;
            }

            // Deduct and send
            currentChild.setBalance(currentChild.getBalance() - amount);
            recipientAccount.setBalance(recipientAccount.getBalance() + amount);

            // Log transactions
            com.demo.model.Transaction sendTx = new com.demo.model.Transaction(amount, "SEND", "Sent to " + recipientAccount.getName());
            com.demo.model.Transaction recvTx = new com.demo.model.Transaction(amount, "RECEIVE", "Received from " + currentChild.getName());
            currentChild.addTransaction(sendTx);
            recipientAccount.addTransaction(recvTx);

            repoService.save(parentAccount);
            
            refreshBalance();
            sendRecipientInput.clear();
            sendAmountInput.clear();
            
            TransactionsHistoryCount = 0; // reset to fetch all correctly
            updateTransactions();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Successfully sent " + amount + " coins to " + recipientAccount.getName() + "!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Number", "Please enter a valid number for the amount.");
        }
    }

    @FXML
    public void handleRequestRealMoney() {
        String amountStr = requestRealMoneyInput.getText();
        
        if (amountStr == null || amountStr.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Info", "Please enter an amount to request.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount < 100) {
                showAlert(Alert.AlertType.WARNING, "Minimum Requirement", "You must request at least 100 coins.");
                return;
            }
            if (currentChild.getBalance() < amount) {
                showAlert(Alert.AlertType.WARNING, "Insufficient Funds", "You do not have enough coins for this request.");
                return;
            }

            // Deduct and log
            currentChild.setBalance(currentChild.getBalance() - amount);
            com.demo.model.Transaction cashTx = new com.demo.model.Transaction(amount, "CASH_OUT", "Requested real money conversion");
            currentChild.addTransaction(cashTx);

            repoService.save(parentAccount);
            
            refreshBalance();
            requestRealMoneyInput.clear();
            
            TransactionsHistoryCount = 0;
            updateTransactions();

            showAlert(Alert.AlertType.INFORMATION, "Request Sent", "Your request for " + amount + " coins has been sent to your parents!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Number", "Please enter a valid number for the amount.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    public void handleLogout() {
        Session.clear();
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/demo/fxml/Login.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) balanceAmount.getScene().getWindow();
            stage.setScene(new javafx.scene.Scene(root, 1100, 760));
            stage.show();
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    // ── UI Generators ────────────────────────────────────────
    @FXML
    private void updateEverything(){

        ParentAccount data = repoService.getData();
        tasksHistoryContainer.setSpacing(10);
        refreshLoan();
        for (int i = 0;i<data.getChildren().size();i++){
            if(data.getChildren().get(i).getName().equals(currentChild.getName())){
                ChildAccount child = data.getChildren().get(i);
                List<Task> tasks = child.getTasksHistory();
                int TasksHistoryCountNext = Math.min(TasksHistoryCount + 10, tasks.size());
                System.out.println("DEBUG: tasks.size()=" + tasks.size() + ", TasksHistoryCount=" + TasksHistoryCount + ", Next=" + TasksHistoryCountNext);
                for (int j = TasksHistoryCount;j<TasksHistoryCountNext;j++){
                    Task task = tasks.get(j);
                    HBox taskContainer = new HBox(12);
                    taskContainer.setAlignment(Pos.CENTER_LEFT);
                    
                    StackPane iconBox = new StackPane();
                    iconBox.setStyle("-fx-background-radius: 6; -fx-padding: 8;");
                    Label icon = new Label();
                    icon.setStyle("-fx-font-size: 16;");
                    
                    VBox infoBox = new VBox(2);
                    HBox.setHgrow(infoBox, Priority.ALWAYS);
                    Label taskDesc = new Label(task.getDescription());
                    taskDesc.getStyleClass().add("history-task-title");
                    
                    String dateStr = task.getDate() != null ? task.getDate().toString() : "Unknown Date";
                    Label dateLabel = new Label("Date: " + dateStr);
                    dateLabel.getStyleClass().add("history-task-date");
                    infoBox.getChildren().addAll(taskDesc, dateLabel);

                    if (task.isDone){
                        taskContainer.getStyleClass().add("history-task-done");
                        icon.setText("✅");
                        iconBox.setStyle(iconBox.getStyle() + " -fx-background-color: #dcfce7;");
                    } else {
                        taskContainer.getStyleClass().add("history-task-fail");
                        icon.setText("❌");
                        iconBox.setStyle(iconBox.getStyle() + " -fx-background-color: #fee2e2;");
                    }
                    iconBox.getChildren().add(icon);
                    
                    Label rewardLabel = new Label(task.isDone ? "+" + task.getReward() + " 🪙" : "0 🪙");
                    rewardLabel.getStyleClass().add(task.isDone ? "history-reward-done" : "history-reward-fail");
                    
                    taskContainer.getChildren().addAll(iconBox, infoBox, rewardLabel);
                    tasksHistoryContainer.getChildren().add(taskContainer);
                }
                TasksHistoryCount = TasksHistoryCountNext;

            }
        }
    }


    @FXML
    private void updateTransactions() {
        ParentAccount data = repoService.getData();
        if (transactionsHistoryContainer == null) return;
        
        if (TransactionsHistoryCount == 0) {
            transactionsHistoryContainer.getChildren().clear();
        }
        
        transactionsHistoryContainer.setSpacing(10);
        
        for (int i = 0; i < data.getChildren().size(); i++) {
            if (data.getChildren().get(i).getName().equals(currentChild.getName())) {
                ChildAccount child = data.getChildren().get(i);
                List<com.demo.model.Transaction> txns = child.getTransactions();
                
                if (txns == null || txns.isEmpty()) {
                    if (TransactionsHistoryCount == 0) {
                        Label noTxn = new Label("No transactions yet.");
                        noTxn.setStyle("-fx-text-fill: #94a3b8;");
                        transactionsHistoryContainer.getChildren().add(noTxn);
                    }
                    return;
                }

                int countNext = Math.min(TransactionsHistoryCount + 10, txns.size());
                
                for (int j = TransactionsHistoryCount; j < countNext; j++) {
                    int actualIndex = txns.size() - 1 - j;
                    com.demo.model.Transaction tx = txns.get(actualIndex);
                    
                    HBox box = new HBox(12);
                    box.setAlignment(Pos.CENTER_LEFT);
                    box.getStyleClass().add("txn-item");
                    
                    StackPane iconBox = new StackPane();
                    Label icon = new Label();
                    iconBox.getChildren().add(icon);
                    
                    VBox infoBox = new VBox(2);
                    HBox.setHgrow(infoBox, Priority.ALWAYS);
                    Label title = new Label(tx.getDescription());
                    title.getStyleClass().add("txn-title");
                    
                    String dateStr = tx.getDate() != null ? tx.getDate().toString() : "Unknown";
                    Label dateLabel = new Label(dateStr);
                    dateLabel.getStyleClass().add("txn-date");
                    infoBox.getChildren().addAll(title, dateLabel);
                    
                    Label amtLabel = new Label();
                    
                    if ("SEND".equals(tx.getType()) || "CASH_OUT".equals(tx.getType())) {
                        icon.setText("💸");
                        iconBox.getStyleClass().add("txn-icon-teal");
                        amtLabel.setText("-" + tx.getAmount() + " 🪙");
                        amtLabel.getStyleClass().add("txn-amount-out");
                    } else {
                        icon.setText("💰");
                        iconBox.getStyleClass().add("txn-icon-green");
                        amtLabel.setText("+" + tx.getAmount() + " 🪙");
                        amtLabel.getStyleClass().add("txn-amount-in");
                    }
                    
                    box.getChildren().addAll(iconBox, infoBox, amtLabel);
                    transactionsHistoryContainer.getChildren().add(box);
                }
                
                TransactionsHistoryCount = countNext;
            }
        }
    }

    private void refreshBalance() {
        balanceAmount.setText(currentChild.getBalance() + " Coins");
        if (dashboardBalance != null) {
            dashboardBalance.setText(currentChild.getBalance() + " Coins");
        }
    }
    private void refreshLoan(){

        if (currentChild.loanApproved){
            LoanBalance.setText(currentChild.getLoan().toString());
        }
    }

    private void loadTasks() {
        childTasksList.getChildren().clear();
        if (currentChild.getTasks() == null || currentChild.getTasks().isEmpty()) {
            Label noTasks = new Label("No tasks assigned yet! Relax! 🎉");
            noTasks.setStyle("-fx-font-size: 14; -fx-text-fill: #888;");
            childTasksList.getChildren().add(noTasks);
            return;
        }

        for (Task task : currentChild.getTasks()) {
            HBox taskRow = new HBox(12);
            taskRow.setAlignment(Pos.CENTER_LEFT);
            taskRow.setStyle("-fx-background-color: #f8fafc; -fx-padding: 12 16; -fx-background-radius: 8; -fx-border-color: #e2e8f0; -fx-border-radius: 8;");
            
            StackPane iconBox = new StackPane();
            iconBox.setStyle("-fx-background-color: #e0f2fe; -fx-background-radius: 6; -fx-padding: 8;");
            Label icon = new Label("📋");
            icon.setStyle("-fx-font-size: 16;");
            iconBox.getChildren().add(icon);

            VBox infoBox = new VBox(2);
            HBox.setHgrow(infoBox, Priority.ALWAYS);
            Label nameLabel = new Label(task.getDescription());
            nameLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
            Label dueLabel = new Label("Frequency: " + (task.getFrequency() != null ? task.getFrequency() : "Everyday"));
            dueLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #64748b;");
            infoBox.getChildren().addAll(nameLabel, dueLabel);

            Label rewardLabel = new Label("+" + task.getReward() + " 🪙");
            rewardLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #10b981; -fx-padding: 4 8; -fx-background-color: #d1fae5; -fx-background-radius: 12;");

            TextField taskCode = new TextField();
            Button taskDoneBtn = new Button("DONE");
            taskDoneBtn.setOnAction(event->{
                List<String> codes = parentAccount.getCodes();
                boolean codeFound = false;
                for (int i = 0;i< codes.size();i++){
                    if (taskCode.getText().equals(codes.get(i))){
                        codes.remove(i);
                        task.isDone = true;
                        task.setDate(LocalDate.now());
                        currentChild.addToTaskHistory(task);
                        currentChild.setBalance(currentChild.getBalance()+task.getReward());
                        repoService.save(parentAccount);
                        codeFound = true;

                        refreshBalance();
                        taskRow.getChildren().remove(taskCode);
                        taskRow.getChildren().remove(taskDoneBtn);
                        break;
                    }

                }

                if (!codeFound){
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setContentText("Nigga wrong code");
                    alert.show();

                }


            });
            if(task.isDone){
                taskRow.getChildren().addAll(iconBox, infoBox, rewardLabel);

            }else{
                taskRow.getChildren().addAll(iconBox, infoBox, rewardLabel,taskCode,taskDoneBtn);

            }
            childTasksList.getChildren().add(taskRow);
        }
    }

    private void loadStoreItems() {
        childStoreList.getChildren().clear();
        if (parentAccount.getStoreCatalogs() == null || parentAccount.getStoreCatalogs().isEmpty()) {
            Label noItems = new Label("Store is currently empty. Ask your parents to add items!");
            noItems.setStyle("-fx-font-size: 14; -fx-text-fill: #888;");
            childStoreList.getChildren().add(noItems);
            return;
        }

        for (StoreItem item : parentAccount.getStoreCatalogs()) {
            if (item.getChildName() != null && !item.getChildName().equals(currentChild.getName())) {
                continue;
            }
            VBox card = new VBox(10);
            card.setAlignment(Pos.CENTER);
            card.setPrefWidth(220);
            card.setStyle("-fx-background-color: white; -fx-padding: 16; -fx-background-radius: 12; -fx-border-color: #e2e8f0; -fx-border-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");






            Label nameLabel = new Label(item.getName());
            nameLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
            
            Label priceLabel = new Label(item.getPrice() + " 🪙");
            priceLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #f59e0b;");

            boolean alreadyOwned = currentChild.getPurchasedItems() != null && currentChild.getPurchasedItems().contains(item.getName());

            Button actionBtn = new Button();
            actionBtn.setMaxWidth(Double.MAX_VALUE);

            if (alreadyOwned) {
                actionBtn.setText("Owned ✔");
                actionBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8;");
                actionBtn.setDisable(true);
            } else {
                actionBtn.setText("Buy Now");
                actionBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;");
                actionBtn.setOnAction(e -> handlePurchase(item, actionBtn));
            }


            if (item.getImageURL() != null && !item.getImageURL().isEmpty()) {
                try {
                    String imgPath = new File("src/main/resources/store/" + item.getImageURL()).toURI().toString();
                    javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(imgPath, true));
                    imgView.setFitWidth(100);
                    imgView.setFitHeight(100);
                    imgView.setPreserveRatio(true);
                    card.getChildren().addAll(imgView, nameLabel, priceLabel, actionBtn);
                    childStoreList.getChildren().add(card);

                } catch (Exception e) {
                    System.err.println("Error loading image for store item: " + item.getName());
                }
            }



        }
    }

    private void handlePurchase(StoreItem item, Button actionBtn) {
        double balance = currentChild.getBalance() != null ? currentChild.getBalance() : 0.0;
        double loanAvailable = (currentChild.loanApproved && currentChild.getLoan() != null) ? currentChild.getLoan() : 0.0;
        double totalPurchasingPower = balance + loanAvailable;

        if (totalPurchasingPower >= item.getPrice()) {
            double price = item.getPrice();
            if (balance >= price) {
                currentChild.setBalance(balance - price);
            } else {
                double remainder = price - balance;
                currentChild.setBalance(0.0);
                currentChild.setLoan(loanAvailable - remainder);
            }

            // Add to purchased lists
            if (currentChild.getPurchasedItems() == null) {
                currentChild.setPurchasedItems(new java.util.ArrayList<>());
            }
            currentChild.getPurchasedItems().add(item.getName());
            
            // Save to repo
            repoService.save(parentAccount);
            
            // Update UI
            refreshBalance();
            refreshLoan();
            actionBtn.setText("Owned ✔");
            actionBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8;");
            actionBtn.setDisable(true);
        } else {
            double needed = item.getPrice() - totalPurchasingPower;
            Alert alert = new Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("Not enough coins");
            alert.setHeaderText(null);
            alert.setContentText("You need " + needed + " more coins to buy this item (including your available loan). Keep completing your tasks!");
            alert.showAndWait();
        }
    }
}