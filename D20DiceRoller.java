/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package d20diceroller;

import java.util.Random;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class D20DiceRoller extends Application {

    private ComboBox<Integer> diceChoice;
    private Label[] diceDisplays = new Label[5];
    private TextField rollResults;
    private TextField totalField;

    @Override
    public void start(Stage diceStage) {

        Label title = new Label("D20 Dice Roller");
        title.setFont(new Font("Arial", 28));

        Label choiceLabel = new Label("Choose the number of dice:");

        diceChoice = new ComboBox<>();
        diceChoice.getItems().addAll(1, 2, 3, 4, 5);
        diceChoice.setValue(1);

        HBox diceBox = new HBox(10);
        diceBox.setAlignment(Pos.CENTER);

        for (int i = 0; i < 5; i++) {

            diceDisplays[i] = new Label("-");

            diceDisplays[i].setFont(new Font("Arial", 28));
            diceDisplays[i].setAlignment(Pos.CENTER);

            diceDisplays[i].setMinSize(70, 70);

            diceDisplays[i].setStyle("-fx-border-color: black;" +"-fx-border-width: 2;" +"-fx-background-color: lightgray;");

            diceBox.getChildren().add(diceDisplays[i]);
        }

        Button rollButton = new Button("ROLL DICE");
        rollButton.setFont(new Font("Arial", 18));

        rollResults = new TextField();
        rollResults.setEditable(false);

        totalField = new TextField();
        totalField.setEditable(false);

        rollButton.setOnAction(event -> rollDice());

        VBox root = new VBox(15,title,choiceLabel,diceChoice,diceBox,rollButton,new Label("Numbers Rolled:"),rollResults,new Label("Total:"),totalField);

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Scene scene = new Scene(root, 550, 450);

        diceStage.setTitle("D20 Dice Roller");
        diceStage.setScene(scene);
        diceStage.show();
    }

    private void rollDice() {

        Random random = new Random();

        int numberOfDice = diceChoice.getValue();
        int total = 0;

        String results = "";

        for (int i = 0; i < 5; i++) {
            diceDisplays[i].setText("-");
        }

        for (int i = 0; i < numberOfDice; i++) {

            int roll = random.nextInt(20) + 1;

            diceDisplays[i].setText(String.valueOf(roll));

            total += roll;

            results += roll;

            if (i < numberOfDice - 1) {
                results += ", ";
            }
        }

        rollResults.setText(results);
        totalField.setText(String.valueOf(total));
    }

    public static void main(String[] args) {
        launch(args);
    }
}