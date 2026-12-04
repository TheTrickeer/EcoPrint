package cl.duoc.ecoprint;
import cl.duoc.ecoprint.controller.MainController;
import cl.duoc.ecoprint.dao.OrdenMySqlDAO;
import cl.duoc.ecoprint.repository.OrdenRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override public void start(Stage stage) throws IOException {
        OrdenRepository repository = new OrdenRepository(new OrdenMySqlDAO());
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        controller.setRepository(repository);
        stage.setTitle("EcoPrint | Gestión de órdenes");
        stage.setScene(scene);
        stage.setMinWidth(880);
        stage.setMinHeight(580);
        stage.show();
        controller.cargar();
    }
}
