package nettest;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URL;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

public class Probe {
    public static void main(String[] args) {
        try {
            System.out.println("DNS i0 = " + InetAddress.getByName("i0.hdslb.com"));
        } catch (Throwable t) {
            System.out.println("DNS i0 FAIL: " + t);
        }
        String[] protos = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        for (int i = 0; i < protos.length; i++) {
            String p = protos[i];
            try {
                SSLSocket s = (SSLSocket) SSLSocketFactory.getDefault().createSocket();
                s.connect(new InetSocketAddress("i0.hdslb.com", 443), 8000);
                s.setEnabledProtocols(new String[]{p});
                s.startHandshake();
                System.out.println("TLS " + p + " OK proto=" + s.getSession().getProtocol() + " cipher=" + s.getSession().getCipherSuite());
                s.close();
            } catch (Throwable t) {
                System.out.println("TLS " + p + " FAIL: " + t);
            }
        }
        get("http://i0.hdslb.com/bfs/archive/99e3f7de64045f14f01082e72b9c5c145c51d58d.jpg");
        get("https://i0.hdslb.com/bfs/archive/99e3f7de64045f14f01082e72b9c5c145c51d58d.jpg");
        get("http://api.bilibili.com/x/web-interface/view?aid=279607392");
        get("http://api.bilibili.com/x/player/playurl?appkey=1d8b6e7d45233436&avid=279607392&cid=0&qn=16&platform=android&type=mp4");
    }

    private static void get(String url) {
        String tag = url.length() > 55 ? url.substring(0, 55) : url;
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setRequestProperty("User-Agent", "Mozilla/5.0");
            int code = c.getResponseCode();
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            byte[] buf = new byte[220];
            int n = in == null ? -1 : in.read(buf);
            System.out.println("GET " + tag + " -> " + code + " type=" + c.getContentType() + " head=" + (n > 0 ? new String(buf, 0, n).replace('\n', ' ') : ""));
            if (in != null) in.close();
        } catch (Throwable t) {
            System.out.println("GET FAIL " + tag + " : " + t);
        }
    }
}
