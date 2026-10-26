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

import gp.*;



class P_move
 {
  Gp_values pad_state;
  
  public P_move(Gp_values pad_state) {
        this.pad_state = pad_state;
    }

 }
 



class G_task extends Task<P_move>
 {
   Gp gamepad;
   final int VENDOR_ID   = 0x0810;

   public G_task()
   {
    gamepad = new Gp();
    int result = gamepad.gp_open(VENDOR_ID, 0x0001);
    if(result == -1) System.out.println("gamepad not opened");
   }
  
  @Override
  protected P_move call() throws Exception
   {

   while(true)
     {

    Gp_values curr_v = gamepad.get_values();

    P_move move = new P_move(curr_v);




     /*
      System.out.println("Task's call method");
   
      p_move.x = 10 + i;
      p_move.y = 10 + i;
            
      updateValue(null); 
      updateValue(p_move);  

      System.out.println("i=" + i);
      
      i++;
      
      System.out.println("x = " +  p_move.x + "y = " +  p_move.y); 
      
      
      if(i == 10) 
       {
        updateValue(null); 
        break;
       }
     */
      updateValue(move);
            
      try {
        Thread.sleep(16);
        }
      catch (InterruptedException ex)
       {
        System.out.println("catch method");
        break;
       }
       }




    
    
      return null;
    }
 }

 class Game_service extends Service<P_move>
  {
  
   Task t; 
   
   public Game_service()
    {
   
    }
   
   protected Task createTask() 
    {
     t = new G_task();  
   
     return t;
  
    }
 
   }
 
 
 


public class JavaFXApp extends Application implements ChangeListener<P_move> 
 {

  Stage stage;

  Game_service g_s;
    
  public static void main(String[] args) {
            launch(args);
	        }

@Override
  public void start(Stage primaryStage) {
  primaryStage.setTitle("JavaFX App");
  
  stage = primaryStage;

  Menu menu1 = new Menu("File");
    
  MenuItem menuItem1 = new MenuItem("Item 1");

  MenuItem menuItem2 = new MenuItem("Exit");
  
  menuItem2.setOnAction(e -> {
                              System.out.println("Exit Selected");
                              
                              exit_dialog();

                             });
  
  menu1.getItems().add(menuItem1);
  menu1.getItems().add(menuItem2);

	
  MenuBar menuBar = new MenuBar();
  
  menuBar.getMenus().add(menu1);
  					
  VBox vBox = new VBox(menuBar);
						
  Scene scene = new Scene(vBox, 960, 600);
							
  primaryStage.setScene(scene);
  
  primaryStage.setOnCloseRequest(e -> {
                                       e.consume();
                                       exit_dialog();
                                      });
                                      
  g_s = new Game_service();
 
  g_s.valueProperty().addListener(this::changed);     
  
  g_s.start();    
  
  primaryStage.show();
  
 }
 
  public void changed(ObservableValue<? extends P_move> observable,
                      P_move oldValue,
                      P_move newValue) 
   {
    if(newValue != null && newValue.pad_state != null)


    for(int i = 0; i < newValue.pad_state.buttons.length; i++)
        {
         switch(i)
          {
           case 0:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("TL");
            }
           break;

           case 1:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("TR");
            }
           break;

           case 2:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("ZL");
            }
           break;

           case 3:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("ZR");
            }
           break;

           case 4:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("SELECT");
            }
           break;

           case 5:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("START");
            }
           break;

           case 6:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("ANALOG");
            }
           break;

           case 7:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("1");
            }
           break;

           case 8:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("2");
            }
           break;

           case 9:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("3");
            }
           break;

           case 10:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("4");
            }
           break;

           case 11:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("N");
            }
           break;

           case 12:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("E");
            }
           break;

           case 13:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("S");
            }
           break;

           case 14:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("W");
            }
           break;

           case 15:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("L_PRESSED");
            }
           break;

           case 16:
            {
             if(newValue.pad_state.buttons[i]) System.out.println("R_PRESSED");
            }
           break;
          }
        }

       if(newValue.pad_state.analog_mode)
        {
         System.out.println("LX:" + newValue.pad_state.LX);
         System.out.println("LY:" + newValue.pad_state.LY);
         System.out.println("RX:" + newValue.pad_state.RX);
         System.out.println("RY:" + newValue.pad_state.RY);
        }
      }
    
    
    
 
 

 public void item_1()
  {
   System.out.println("item 1");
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
