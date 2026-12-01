package parking;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Main extends Application {
    private final Parking parking = new Parking();
    private final Journal journal = new Journal();
    private final Random random = new Random();

    private final LocalDateTime startTime = LocalDateTime.of(2027, 1, 1, 8, 0);
    private LocalDateTime учебноеВремя = startTime;

    private final Label clockLabel = new Label();
    private final Label freeLabel = new Label();
    private final Label busyLabel = new Label();
    private final Label todayMoneyLabel = new Label();
    private final Label totalMoneyLabel = new Label();
    private final Label messageLabel = new Label("Перетащите машину на свободное место.");
    private final VBox carsBox = new VBox(8);
    private final GridPane parkingGrid = new GridPane();

    private long totalMoney = 0;
    private long todayMoney = 0;
    private int entries = 0;
    private int exits = 0;
    private LocalDateTime currentDay = startTime.toLocalDate().atStartOfDay();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        HBox top = new HBox(20, new Label("Парковка аэропорта"), freeLabel,
                busyLabel, clockLabel);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(8));
        root.setTop(top);

        parkingGrid.setHgap(8);
        parkingGrid.setVgap(8);
        parkingGrid.setPadding(new Insets(12));
        for (int i = 0; i < 20; i++) {
            Label place = makePlace(i);
            parkingGrid.add(place, i % 5, i / 5);
        }

        carsBox.setPadding(new Insets(12));
        carsBox.setAlignment(Pos.TOP_CENTER);
        carsBox.setPrefWidth(170);
        Label carsTitle = new Label("Доступные машины");
        carsTitle.setFont(Font.font(15));
        carsBox.getChildren().add(carsTitle);
        for (int i = 0; i < 12; i++) {
            carsBox.getChildren().add(makeCar());
        }

        HBox center = new HBox(20, carsBox, parkingGrid);
        center.setAlignment(Pos.CENTER);
        root.setCenter(center);

        VBox bottom = new VBox(7, messageLabel, todayMoneyLabel, totalMoneyLabel);
        bottom.setPadding(new Insets(10));
        root.setBottom(bottom);

        updateLabels();
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            LocalDateTime old = учебноеВремя;
            учебноеВремя = учебноеВремя.plusMinutes(1);
            if (!учебноеВремя.toLocalDate().equals(old.toLocalDate())) {
                journal.write("Начало записей нового дня.", учебноеВремя);
                todayMoney = 0;
                currentDay = учебноеВремя.toLocalDate().atStartOfDay();
            }
            updateLabels();
            refreshPlaces();
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();

        stage.setTitle("Учёт автомобилей на парковке");
        stage.setScene(new Scene(root, 1000, 650));
        stage.show();
    }

    private Label makePlace(int index) {
        Label label = new Label("Место №" + (index + 1) + "\nСвободно");
        label.setMinSize(115, 75);
        label.setAlignment(Pos.CENTER);
        label.setFont(Font.font(13));
        label.setBackground(new Background(new BackgroundFill(
                Color.LIGHTGREEN, new CornerRadii(6), Insets.EMPTY)));
        label.setOnMouseClicked(e -> {
            Car car = parking.getCar(index);
            if (car != null) {
                long minutes = java.time.Duration.between(car.getEntryTime(), учебноеВремя).toMinutes();
                long cost = Payment.calculate(java.time.Duration.between(car.getEntryTime(), учебноеВремя));
                messageLabel.setText("Машина " + car.getNumber() + ", въезд: "
                        + car.getEntryTime().format(DATE_FORMAT) + ", стоянка: "
                        + minutes + " мин., сейчас: " + cost + " ₽");
            }
        });
        final double[] start = new double[2];
        label.setOnMousePressed(e -> {
            start[0] = e.getSceneX();
            start[1] = e.getSceneY();
        });
        label.setOnMouseDragged(e -> {
            label.setTranslateX(e.getSceneX() - start[0]);
            label.setTranslateY(e.getSceneY() - start[1]);
        });
        label.setOnMouseReleased(e -> {
            label.setTranslateX(0);
            label.setTranslateY(0);
            if (!parkingGrid.localToScene(parkingGrid.getBoundsInLocal())
                    .contains(e.getSceneX(), e.getSceneY())) {
                Car car = parking.remove(index);
                if (car != null) {
                    long cost = Payment.calculate(java.time.Duration.between(
                            car.getEntryTime(), учебноеВремя));
                    exits++;
                    totalMoney += cost;
                    todayMoney += cost;
                    journal.write("Автомобиль " + car.getNumber() + " выехал. Въезд: "
                            + car.getEntryTime().format(DATE_FORMAT) + ". Выезд: "
                            + учебноеВремя.format(DATE_FORMAT) + ". Оплачено: " + cost + " ₽.",
                            учебноеВремя);
                    messageLabel.setText("Выезд " + car.getNumber() + ". Оплачено: " + cost + " ₽");
                    carsBox.getChildren().add(makeCar());
                    updateLabels();
                    refreshPlaces();
                }
            }
        });
        return label;
    }

    private Label makeCar() {
        Label carLabel = new Label(randomNumber());
        carLabel.setMinSize(125, 38);
        carLabel.setAlignment(Pos.CENTER);
        carLabel.setBackground(new Background(new BackgroundFill(
                Color.LIGHTBLUE, new CornerRadii(5), Insets.EMPTY)));
        carLabel.setBorder(new Border(new BorderStroke(Color.GRAY,
                BorderStrokeStyle.SOLID, new CornerRadii(5), BorderWidths.DEFAULT)));

        final double[] start = new double[2];
        carLabel.setOnMousePressed(e -> {
            start[0] = e.getSceneX();
            start[1] = e.getSceneY();
        });
        carLabel.setOnMouseDragged(e -> {
            carLabel.setTranslateX(e.getSceneX() - start[0]);
            carLabel.setTranslateY(e.getSceneY() - start[1]);
        });
        carLabel.setOnMouseReleased(e -> {
            double x = e.getSceneX();
            double y = e.getSceneY();
            carLabel.setTranslateX(0);
            carLabel.setTranslateY(0);

            int index = findPlace(x, y);
            if (index >= 0 && parking.isFree(index)) {
                Car car = new Car(carLabel.getText());
                car.setEntryTime(учебноеВремя);
                parking.park(index, car);
                entries++;
                journal.write("Автомобиль " + car.getNumber() + " заехал на место №"
                        + (index + 1) + ".", учебноеВремя);
                carsBox.getChildren().remove(carLabel);
                carsBox.getChildren().add(makeCar());
                messageLabel.setText("Въезд: " + car.getNumber() + " на место №" + (index + 1));
                updateLabels();
                refreshPlaces();
            } else {
                messageLabel.setText("Место занято или машина возвращена на исходное поле.");
            }
        });
        return carLabel;
    }

    private int findPlace(double sceneX, double sceneY) {
        for (int i = 0; i < parkingGrid.getChildren().size(); i++) {
            var node = parkingGrid.getChildren().get(i);
            var bounds = node.localToScene(node.getBoundsInLocal());
            if (bounds.contains(sceneX, sceneY)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isOutsideParking(double x, double y) {
        var bounds = parkingGrid.localToScene(parkingGrid.getBoundsInLocal());
        return !bounds.contains(x, y);
    }

    private int findCarAtStart(double x, double y) {
        for (int i = 0; i < 20; i++) {
            if (parking.getCar(i) != null) {
                var node = parkingGrid.getChildren().get(i);
                var bounds = node.localToScene(node.getBoundsInLocal());
                if (bounds.contains(x, y)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private String randomNumber() {
        String letters = "ABCEHKМОРСТУХ";
        StringBuilder number = new StringBuilder();
        number.append(letters.charAt(random.nextInt(letters.length())));
        for (int i = 0; i < 3; i++) number.append(random.nextInt(10));
        for (int i = 0; i < 2; i++) number.append(letters.charAt(random.nextInt(letters.length())));
        number.append(random.nextInt(10));
        return number.toString();
    }

    private void refreshPlaces() {
        for (int i = 0; i < 20; i++) {
            Label label = (Label) parkingGrid.getChildren().get(i);
            Car car = parking.getCar(i);
            if (car == null) {
                label.setText("Место №" + (i + 1) + "\nСвободно");
                label.setBackground(new Background(new BackgroundFill(
                        Color.LIGHTGREEN, new CornerRadii(6), Insets.EMPTY)));
            } else {
                label.setText("Место №" + (i + 1) + "\n" + car.getNumber());
                label.setBackground(new Background(new BackgroundFill(
                        Color.LIGHTCORAL, new CornerRadii(6), Insets.EMPTY)));
            }
        }
    }

    private void updateLabels() {
        freeLabel.setText("Свободно: " + parking.getFreeCount());
        busyLabel.setText("Занято: " + (20 - parking.getFreeCount()));
        clockLabel.setText("Учебное время: " + учебноеВремя.format(DATE_FORMAT));
        todayMoneyLabel.setText("Выручка за учебные сутки: " + todayMoney + " ₽");
        totalMoneyLabel.setText("Выручка за запуск: " + totalMoney + " ₽");
    }

    @Override
    public void stop() {
        journal.write("Промежуточный итог: въездов " + entries + ", выездов " + exits
                + ". Выручка: " + totalMoney + " ₽.", учебноеВремя);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
