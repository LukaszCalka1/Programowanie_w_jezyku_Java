import javafx.application.*;
import javafx.stage.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.canvas.*;


import java.util.*;

import javafx.concurrent.*;

import javafx.beans.*;
import javafx.beans.value.*;

import java.io.File;

import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

import java.io.*;


public class JavaFXApp extends Application{

    Stage stage;

    private List<MyShape> shapes = new ArrayList<>();
    private Canvas canvas = new Canvas( 960, 560 );


    public static void main( String[] args ){
        launch( args );
    }

    @Override
    public void start( Stage primaryStage ){
        primaryStage.setTitle( "JavaFX App - polymorphism" );


        stage = primaryStage;

        Menu menu1 = new Menu( "File" );

        MenuItem menuItem1 = new MenuItem( "Open" );
        menuItem1.setOnAction( e -> {
            System.out.println( "Open Selected" );
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle( "Open File" );
            fileChooser.getExtensionFilters().addAll(
                    new ExtensionFilter( "Text Files", "*.txt" ),
                    new ExtensionFilter( "All Files", "*.*" ) );
            File selectedFile = fileChooser.showOpenDialog( stage );

            if( selectedFile != null ){
                System.out.println( "file opened" );
                try( InputStream in = new FileInputStream( selectedFile );
                     BufferedReader reader = new BufferedReader( new InputStreamReader( in ) ) ){
                    shapes.clear(); // czyścimy poprzednie figury
                    String line;
                    while( (line = reader.readLine()) != null ){
                        MyShape shape = parseShape( line );
                        if( shape != null ){
                            shapes.add( shape );
                        }
                    }
                    drawShapes();
                } catch( IOException x ){
                    System.err.println( x );
                }
            }
        } );


        MenuItem menuItem2 = new MenuItem( "Exit" );

        menuItem2.setOnAction( e -> {
            System.out.println( "Exit Selected" );

            exit_dialog();

        } );

        menu1.getItems().add( menuItem1 );
        menu1.getItems().add( menuItem2 );


        Menu menu2 = new Menu( "Sort" );
        MenuItem menuItem21 = new MenuItem( "By Category" );
        MenuItem menuItem22 = new MenuItem( "By Area" );
        menu2.getItems().add( menuItem21 );
        menu2.getItems().add( menuItem22 );

        menuItem21.setOnAction( e -> {
            // Sortowanie po kategorii (alfabetycznie)
            shapes.sort( Comparator.comparing( MyShape::getCategory ) );
            drawShapes();
        } );
        menuItem22.setOnAction( e -> {
            // Sortowanie po polu powierzchni (rosnąco)
            shapes.sort( Comparator.comparingDouble( MyShape::getArea ) );
            drawShapes();
        } );

        MenuBar menuBar = new MenuBar();

        menuBar.getMenus().add( menu1 );
        menuBar.getMenus().add( menu2 );


        //VBox vBox = new VBox( menuBar );
        VBox vBox = new VBox( menuBar, canvas );

        Scene scene = new Scene( vBox, 960, 600 );

        primaryStage.setScene( scene );

        primaryStage.setOnCloseRequest( e -> {
            e.consume();
            exit_dialog();
        } );


        primaryStage.show();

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

    private MyShape parseShape( String line ){
        if( line.trim().isEmpty() ) return null;
        String[] parts = line.split( "," );
        String type = parts[0].trim().toUpperCase();

        try{
            switch( type ){
                case "CIRCLE":
                    return new MyCircle(
                            Double.parseDouble( parts[1].trim() ),
                            parseColor( parts, 2 )
                    );
                case "RECTANGLE":
                    return new MyRectangle(
                            Double.parseDouble( parts[1].trim() ),
                            Double.parseDouble( parts[2].trim() ),
                            parseColor( parts, 3 )
                    );
                case "SQUARE":
                    return new MySquare(
                            Double.parseDouble( parts[1].trim() ),
                            parseColor( parts, 2 )
                    );
                case "EQUILATERAL":
                    return new MyEquilateralTriangle(
                            Double.parseDouble( parts[1].trim() ),
                            parseColor( parts, 2 )
                    );
                case "ISOSCELES":
                    return new MyIsoscelesTriangle(
                            Double.parseDouble( parts[1].trim() ),
                            Double.parseDouble( parts[2].trim() ),
                            parseColor( parts, 3 )
                    );
                case "RIGHT_TRIANGLE":
                    return new MyRightTriangle(
                            Double.parseDouble( parts[1].trim() ),
                            Double.parseDouble( parts[2].trim() ),
                            parseColor( parts, 3 )
                    );
                case "ELLIPSE":
                    return new MyEllipse(
                            Double.parseDouble( parts[1].trim() ),
                            Double.parseDouble( parts[2].trim() ),
                            parseColor( parts, 3 )
                    );
                default:
                    System.out.println( "Nieznana figura: " + type );
                    return null;
            }
        } catch( Exception e ){
            System.err.println( "Błąd w linii: " + line );
            return null;
        }
    }

    private void drawShapes(){
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect( 0, 0, canvas.getWidth(), canvas.getHeight() ); // wyczyść ekran

        double x = 30;
        double y = 30;
        double stepX = 160; // odstęp w poziomie
        double stepY = 160; // odstęp w pionie

        for( MyShape shape : shapes ){
            // Polimorfizm w akcji - wywołujemy draw() nie wiedząc, jaka to konkretnie figura
            shape.draw( gc, x, y );

            // Podpis z nazwą i obliczonym polem
            gc.setFill( Color.BLACK );
            gc.fillText( String.format( "%s (P=%.1f)", shape.getCategory(), shape.getArea() ), x, y - 8 );

            x += stepX;
            if( x + stepX > canvas.getWidth() ){
                x = 30;
                y += stepY;
            }
        }
    }

    private Color parseColor( String[] parts, int colorIndex ){
        if( parts.length > colorIndex && !parts[colorIndex].trim().isEmpty() ){
            return Color.web( parts[colorIndex].trim() );
        }
        return Color.TRANSPARENT; // brak koloru = samo obramowanie
    }
}




