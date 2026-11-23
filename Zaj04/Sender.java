    import java.net.*;
    
    import java.util.*;
    
    import java.io.*;
    
    
    
    class Position implements Serializable
     {
      private static final long serialVersionUID = 1;
      double x, y, z;
      
      public Position()
       {
        x = 0.0;
        y = 0.0;
        z = 0.0;
       }
     }
     
      
    public class Sender 
    {  
    
     
      public static void main(String[] args) throws Exception 
       {  
        InetAddress my_ip = InetAddress.getByName("10.10.100.161");
        DatagramSocket ds = new DatagramSocket(6000, my_ip);
        
        
        InetAddress IPAddress = InetAddress.getByName("10.10.30.204");
        
        Position position = new Position();
        
        position.x = 100.0;
        position.y = 200.0;
        position.z = 300.0;
        
        System.out.println("x = " + position.x + ", y = " + position.y + ", z = " + position.z);

        try
         {
          ByteArrayOutputStream byteStream = new
          ByteArrayOutputStream(1024);
          ObjectOutputStream os = new ObjectOutputStream(new
                              BufferedOutputStream(byteStream));
          os.flush();
          os.writeObject(position);
          os.flush();

          byte[] data = byteStream.toByteArray();

          DatagramPacket sendPacket = new DatagramPacket(data, data.length, IPAddress, 6000);

          ds.send(sendPacket);

          os.close();
        }
       catch (UnknownHostException e)
        {
         System.err.println("Exception:  " + e);
         e.printStackTrace();    }
         catch (IOException e)    { e.printStackTrace();
        }
      }  
    }  
