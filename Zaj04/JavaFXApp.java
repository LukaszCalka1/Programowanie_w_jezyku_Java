import javafx.application.*;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import java.util.*;

import javafx.concurrent.*;

import javafx.beans.*;
import javafx.beans.value.*;


class G_task extends Task<P_move>{
    Receiver receiver;

    public G_task( Receiver receiver ){
        this.receiver = receiver;
    }

    @Override
    protected P_move call() throws Exception{
        int i = 0;

        while( !isCancelled() ){
            P_move received = receiver.receive();
            updateValue( null );
            updateValue( received );
        }
        return null;
    }
}

class Game_service extends Service<P_move>{
    Receiver receiver;

    public Game_service( Receiver receiver ){
        this.receiver = receiver;
    }

    @Override
    protected Task<P_move> createTask(){
        return new G_task( receiver );
    }
}


public class JavaFXApp extends Application implements ChangeListener<P_move>{
    Stage stage;
    Game_service g_s;
    Sender sender;
    Receiver receiver;

    public static void main( String[] args ){
        launch( args );
    }

    @Override
    public void start( Stage primaryStage ){
        primaryStage.setTitle( "JavaFX App" );

        stage = primaryStage;

        Menu menu1 = new Menu( "File" );

        MenuItem menuItem1 = new MenuItem( "Item 1" );

        MenuItem menuItem2 = new MenuItem( "Exit" );

        menuItem2.setOnAction( e -> {
            System.out.println( "Exit Selected" );

            exit_dialog();

        } );

        menuItem1.setOnAction(e -> item_1());

        menu1.getItems().add( menuItem1 );
        menu1.getItems().add( menuItem2 );


        MenuBar menuBar = new MenuBar();

        menuBar.getMenus().add( menu1 );

        VBox vBox = new VBox( menuBar );

        Scene scene = new Scene( vBox, 960, 600 );

        primaryStage.setScene( scene );

        primaryStage.setOnCloseRequest( e -> {
            e.consume();
            exit_dialog();
        } );

        try
        {
            // Na drugim komputerze zmień IP na adres pierwszego
            sender = new Sender("10.10.30.204", 6000);
            receiver = new Receiver(6000);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        g_s = new Game_service(receiver);
        g_s.valueProperty().addListener(this::changed);
        g_s.start();

        primaryStage.show();

    }

    public void changed( ObservableValue<? extends P_move> observable,
                         P_move oldValue,
                         P_move newValue ){
        if( newValue != null ) System.out.println( "changed method called, x = " + newValue.x + "y = " + newValue.y );


    }


    public void item_1(){
        System.out.println( "item 1" );
    }

    public void exit_dialog(){
        System.out.println( "exit dialog" );


        Alert alert = new Alert( AlertType.CONFIRMATION,
                "Do you really want to exit the program?.",
                ButtonType.YES, ButtonType.NO );

        alert.setResizable( true );
        alert.onShownProperty().addListener( e -> {
            Platform.runLater( () -> alert.setResizable( false ) );
        } );

        Optional<ButtonType> result = alert.showAndWait();
        if( result.get() == ButtonType.YES ){
            Platform.exit();
        } else{
        }

    }
}
