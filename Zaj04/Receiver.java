    import java.net.*;
    
    import java.util.*;
    
    import java.io.*;
    
    
    
    class Position implements Serializable
     {
      private static final long serialVersionUID = 1;
      double x, y, z;
     }
     
      
    public class Receiver 
    {  
    
     
      public static void main(String[] args) throws Exception 
       {  
        DatagramSocket ds = new DatagramSocket(6000);
        
        if(ds == null) System.out.println("ds = null !!!");
       
                  
        byte[] incomingData = new byte[1024];
        
        DatagramPacket incomingPacket = new DatagramPacket(incomingData, incomingData.length);
        
        ds.receive(incomingPacket);
        
        byte[] data = incomingPacket.getData();
        
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        
        ObjectInputStream is = new ObjectInputStream(in);
        
         Position position = (Position) is.readObject();
        
         System.out.println("x = " + position.x + ", y = " + position.y + ", z = " + position.z);
        
        
      }  
    }  