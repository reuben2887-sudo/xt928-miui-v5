package snoop;

import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class Snoop {
    private static final String UPSTREAM = "111.48.57.44";

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(80, 50, InetAddress.getByName("127.0.0.1"));
        log("snoop ready on 127.0.0.1:80 -> " + UPSTREAM);
        while (true) {
            final Socket c = ss.accept();
            new Thread() {
                public void run() { handle(c); }
            }.start();
        }
    }

    private static void handle(Socket c) {
        try {
            c.setSoTimeout(20000);
            InputStream in = c.getInputStream();
            OutputStream out = c.getOutputStream();
            byte[] buf = new byte[8192];
            int n = in.read(buf);
            if (n <= 0) { c.close(); return; }
            String req = new String(buf, 0, n, "ISO-8859-1");
            String first = req.split("\r\n")[0];
            log("REQ " + first);

            Socket u = new Socket(UPSTREAM, 80);
            u.setSoTimeout(20000);
            u.getOutputStream().write(buf, 0, n);
            u.getOutputStream().flush();

            InputStream ui = u.getInputStream();
            byte[] b2 = new byte[8192];
            int m = ui.read(b2);
            if (m > 0) {
                String resp = new String(b2, 0, m, "ISO-8859-1");
                String head = resp.split("\r\n")[0];
                int bodyStart = resp.indexOf("\r\n\r\n");
                String body = bodyStart >= 0 && resp.length() > bodyStart + 4
                        ? resp.substring(bodyStart + 4) : "";
                log("RESP " + head + " BODY " + body.replace('\n', ' '));
                out.write(b2, 0, m);
                out.flush();
            }
            while ((m = ui.read(b2)) > 0) {
                out.write(b2, 0, m);
                out.flush();
            }
            u.close();
            c.close();
        } catch (Throwable t) {
            log("ERR " + t);
        }
    }

    private static void log(String s) {
        System.out.println(s);
        FileWriter w = null;
        try {
            w = new FileWriter("/data/local/tmp/snoop.log", true);
            w.write(s + "\n");
        } catch (Throwable t) {
        } finally {
            if (w != null) try { w.close(); } catch (Throwable t) {}
        }
    }
}
