import View.BankingDashboard;
import View.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class BankingApplication extends Application {

    @Override
    public void start(Stage stage) {

        LoginView loginView = new LoginView();

        loginView.show(stage, () -> {
            BankingDashboard dashboard = new BankingDashboard();
            dashboard.show(stage);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}