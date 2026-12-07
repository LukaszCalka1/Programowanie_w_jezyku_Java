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

import java.io.File;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;

  import java.io.*;




public class JavaFXApp extends Application  
 {

  Stage stage;

 
    
  public static void main(String[] args) {
            launch(args);
	        }

@Override
  public void start(Stage primaryStage) {
  primaryStage.setTitle("JavaFX App - polymorphism");
  
  stage = primaryStage;

  Menu menu1 = new Menu("File");
    
  MenuItem menuItem1 = new MenuItem("Open");
  menuItem1.setOnAction(e -> {
                              System.out.println("Open Selected");
                              FileChooser fileChooser = new FileChooser();
                              fileChooser.setTitle("Open File");
                              fileChooser.getExtensionFilters().addAll(
                              new ExtensionFilter("Text Files", "*.txt"),
                              new ExtensionFilter("All Files", "*.*"));
                              File selectedFile = fileChooser.showOpenDialog(stage);
   
                              if (selectedFile != null) 
                               {
                                System.out.println("file opened");
                                try (InputStream in = new FileInputStream(selectedFile);
                                BufferedReader reader = new BufferedReader(new InputStreamReader(in))) 
                                 {
                                  String line = null;
                                  while ((line = reader.readLine()) != null) 
                                   {
                                    System.out.println(line);
                                   }
                                  } catch (IOException x) 
                                    {
                                     System.err.println(x);
                                    }
                               }
                             });
  
  

  MenuItem menuItem2 = new MenuItem("Exit");
  
  menuItem2.setOnAction(e -> {
                              System.out.println("Exit Selected");
                              
                              exit_dialog();

                             });
  
  menu1.getItems().add(menuItem1);
  menu1.getItems().add(menuItem2);

  
  Menu menu2 = new Menu("Sort");
  MenuItem menuItem21 = new MenuItem("By Category");
  MenuItem menuItem22 = new MenuItem("By Area"); 
  menu2.getItems().add(menuItem21);
  menu2.getItems().add(menuItem22); 
	
  MenuBar menuBar = new MenuBar();
  
  menuBar.getMenus().add(menu1);
  menuBar.getMenus().add(menu2); 
  
  
  					
  VBox vBox = new VBox(menuBar);
						
  Scene scene = new Scene(vBox, 960, 600);
							
  primaryStage.setScene(scene);
  
  primaryStage.setOnCloseRequest(e -> {
                                       e.consume();
                                       exit_dialog();
                                      });
                                      
  
  
  primaryStage.show();
  
 }
 

 
 public void exit_dialog()
  {
   System.out.println("exit dialog");
   

   Alert alert = new Alert(AlertType.CONFIRMATION,
                           "Do you really want to exit the program?.", 
 			    ButtonType.YES, ButtonType.NO);

   alert.setResizable(true);
   alert.onShownProperty().addListener(e -> { 
                                             Platform.runLater(() -> alert.setResizable(false)); 
                                            });

  Optional<ButtonType> result = alert.showAndWait();
  if (result.get() == ButtonType.YES)
   {
    Platform.exit();
   } 
  else 
   {
   }

  }
}
