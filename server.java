import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class server {

    // def port
    private static int server_port = 5050;
    // def server socket
    private static ServerSocket serverSocket;
    private static int count = 0;
    private static ArrayList<Socket> clients = new ArrayList<>();

    // ID_array
    private static ArrayList<Integer> client_ID = new ArrayList<>();

    public static void main(String[] args){
        try{
            serverSocket = new ServerSocket(server_port);
            System.out.println("server is start.");

            System.out.println("waiting for client connect");

            while (!serverSocket.isClosed()){ // when server doing
                wait_new_client();
            }
        }
        catch (IOException e){
            System.out.println("server socket ERROR");
        }
    }

    public static void wait_new_client(){
        try {
            // accept socket line
            Socket socket = serverSocket.accept();
            // 人數++
            count++;
            System.out.println("users number: " + count);

            add_new_client(socket);

        }
        catch (IOException e){

        }
    }

    public static void add_new_client(final Socket socket) throws IOException{
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try{
                    // add new client
                    clients.add(socket);

                    // add client-id
                    int clientID = clients.indexOf(socket);
                    client_ID.add(clientID);

                    // creat_outputStream
                    BufferedWriter bw;
                    bw = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                    // creat_inputStream
                    BufferedReader buf = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    bw.write("hello!!\n" + clientID + "-" + "user" +  "\n");
                    // 發送
                    bw.flush();

                    if (clientID != -1){
                        String online = clientID + " is online";
                        castmsg(online);
                    }

                    String msg;
                    while ((msg = buf.readLine()) != null){
                        int startIndex = msg.indexOf('[');
                        int endIndex = msg.indexOf(']');

                        String atoi_str = msg.substring(startIndex+1,endIndex);
                        int ID = Integer.parseInt(atoi_str);
                        String message = "[" + ID + "]" + "message = ";
                        String ans;
                        if (ID == -1){
                            ans = "廣播-message = " + msg.substring(endIndex + 1);
                            castmsg(ans);
                        }
                        else{
                            ans = message + msg.substring(endIndex + 1);
                            sendPrivate(ans,ID);
                        }

//                        System.out.println("msg: " + msg);
//                        bw.write("回傳: " + msg + "\n");
//                        bw.flush();
                    }

                }
                catch (IOException e){
                    e.getStackTrace();

                }
                finally {

                }
            }
        });
        t.start();
    }


    // 廣播類型
    public static void castmsg(String msg){
        // creat array
        Socket[] clientArray = new Socket[clients.size()];
        // store client_array
        clients.toArray(clientArray);
        for(Socket socket : clientArray){
            try{
                //creat output_stream
                BufferedWriter bw;
                bw = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

                System.out.println(msg);
                // 寫入
                bw.write(msg + "\n");
                // 立即發送
                bw.flush();
            }
            catch (IOException e){

            }
        }

    }

    // 私人系統
    public static void sendPrivate(String msg,int targetID){
        int targetIndex = client_ID.indexOf(targetID);
        if (targetIndex != -1){  // 如果當前client沒有
            Socket targetSocket = clients.get(targetIndex);

            try{
                BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(targetSocket.getOutputStream()));
                System.out.println(msg);
                bw.write(msg + "\n");
                bw.flush();
            }
            catch (IOException e){
                e.getStackTrace();
            }
        }


    }
}
