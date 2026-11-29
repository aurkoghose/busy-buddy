import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Display Busy Buddy webpage
        server.createContext("/", exchange -> {
            String html = PAGE;
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
        });

        server.setExecutor(null);
		System.out.println("Busy Buddy running at http://localhost:8080");
        server.start();
    }

    // HTML page displayed in browser
    private static final String PAGE = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <title>Busy Buddy</title>
              <style>
                body { font-family: -apple-system, system-ui, sans-serif; max-width: 480px;
                       margin: 30px auto; text-align: center; background: #fafafa; }
                h1 { margin-bottom: 4px; }
                .pod { color: #666; font-size: 13px; margin-bottom: 24px; }
                .pod code { background: #eee; padding: 2px 6px; border-radius: 3px; }
                .row { margin: 4px 0; }
                .cell { display: inline-block; width: 44px; height: 44px; line-height: 44px;
                        border: 2px solid #d3d6da; margin: 2px; font-weight: bold;
                        font-size: 22px; background: white; }
                .correct { background: #6aaa64; color: white; border-color: #6aaa64; }
                .present { background: #c9b458; color: white; border-color: #c9b458; }
                .absent  { background: #787c7e; color: white; border-color: #787c7e; }
                input { font-size: 18px; padding: 8px; width: 140px; text-transform: uppercase;
                        border: 2px solid #d3d6da; border-radius: 4px; }
                button { font-size: 18px; padding: 8px 16px; margin-left: 4px; border: none;
                         background: #6aaa64; color: white; border-radius: 4px; cursor: pointer; }
                #status { margin-top: 18px; font-weight: bold; min-height: 24px; }
              </style>
            </head>
            <body>
              <h1>Busy Buddy</h1>
			  <h2>Campus Status</h2>
				<div class="location">
    				<h3>WALC</h3>
    				<p>No reports submitted</p>
				</div>
				<div class="location">
    				<h3>Hicks Library</h3>
    				<p>No reports submitted</p>
				</div>
				<div class="location">
    				<h3>PMU</h3>
    				<p>No reports submitted</p>
				</div>
				<div class="location">
    				<h3>Co-Rec</h3>
    				<p>No reports submitted</p>
				</div>
				<div class="location">
    				<h3>Northwestern Avenue Garage</h3>
    				<p>No reports submitted</p>
				</div>
			  <h2>Submit a Report</h2>
				<form action="/report" method="post">
    				<label for="location">Campus Location:</label>
    				<select id="location" name="location">
        			<option value="WALC">WALC</option>
					<option value="Hicks Library">Hicks Library</option>
					<option value="PMU">PMU</option>
					<option value="Co-Rec">Co-Rec</option>
					<option value="Northwestern Avenue Garage">Northwestern Avenue Garage</option>
					</select>
					<label for="rating">Busyness Level:</label>
					<select id="rating" name="rating">
    				<option value="Empty">Empty</option>
					<option value="Moderate">Moderate</option>
					<option value="Busy">Busy</option>
					<option value="Full">Full</option>
					</select>
					<button type="submit">Submit Report</button>
				</form>
            </body>
            </html>
            """;
}
