import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
public final class LoopbackCheck {
    private static final Socket[] participants = new Socket[3];
    private static final BufferedReader[] input = new BufferedReader[3];
    static void expect(int who, String expected) throws Exception {
        String line=input[who].readLine();
        if(!expected.equals(line)) throw new AssertionError(who+": "+line+" != "+expected);
    }
    static void send(int i, String value) throws Exception {
        OutputStream out=participants[i].getOutputStream();
        out.write((value+"\n").getBytes(StandardCharsets.UTF_8));
        out.flush();
    }
    static void check() throws Exception {
        InetAddress loopback=InetAddress.getByName("127.0.0.1");
        try (ServerSocket listener=new ServerSocket(0,3,loopback)) {
            listener.setSoTimeout(2000);
            for (int i=0;i<3;i++){
                participants[i]=new Socket(loopback,listener.getLocalPort());
                participants[i].setSoTimeout(2000);
                input[i]=new BufferedReader(new InputStreamReader(participants[i].getInputStream(),StandardCharsets.UTF_8));
                server.add_new_client(listener.accept());
                expect(i,"hello!!");
                expect(i,i+"-user");
                for(int j=0;j<=i;j++) expect(j,i+" is online");
            }
            send(0,"[-1]hello-test");
            for(int i=0;i<3;i++) expect(i,"廣播-message = hello-test");
            send(1,"[2]only-recipient");
            expect(2,"[2]message = only-recipient");
            send(1,"[-1]end-check");
            for(int i=0;i<3;i++) expect(i,"廣播-message = end-check");
            System.out.println("PASS: 3 loopback clients, distinct IDs, join notices, group broadcast, private delivery and isolation.");
        } finally {
            for(Socket p:participants) if(p!=null) p.close();
        }
    }
    public static void main(String[] args) {
        try {check();System.exit(0);}
        catch(Throwable ex){ex.printStackTrace();System.exit(1);}
    }
}
