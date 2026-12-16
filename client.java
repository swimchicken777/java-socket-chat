import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;



public class client {

    // client socket
    private static Socket clientSocket;
    // get OutputStream
    private static BufferedWriter bw;
    // get InputStream
    private static BufferedReader br;
    // goal seq
    public static String seq = null;

    // def threads
    public static Thread thread;

    public static void main(String[] args) throws UnknownHostException,IOException{
        int choose,to;
        // socket line
        clientSocket = new Socket("127.0.0.1",5050);
        // get OutputStream
        bw = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
        // get InputStream
        br = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        // build multi_thread
        thread = new Thread(Connection);
        thread.start();

        // choose function
        Scanner scanner = new Scanner(System.in);
        while (true){
            System.out.println("1. Broadcast\n2. Private\n");
            choose = scanner.nextInt();

            if (choose == 2){
                System.out.println("SockID to chat with:\n");
                to = scanner.nextInt();
            }
            else {
                to = -1;
            }
            scanner.nextLine(); // 跳換行字符

            // build keypad stream
            System.out.println("Enter your message:\n");
            String input = scanner.nextLine();

            if (input.equals("exit")){
                break;
            }
            String formattedMessage = "[" +  to + "]" + input;

            // tp server
            bw.write(formattedMessage + "\n");
            bw.flush(); // 緩衝區

        }
        clientSocket.close();


        //set delay close
//        try{
//            Thread.sleep(100);
//        }
//        catch (InterruptedException e){
//            e.printStackTrace();
//        }



    }

    private static final Runnable Connection = new Runnable() {
        @Override
        public void run() {
            try {
                while (clientSocket.isConnected()){
                    seq = br.readLine();
                    System.out.println(seq);
                }

            }
            catch (Exception exception){

            }
        }
    };
}
