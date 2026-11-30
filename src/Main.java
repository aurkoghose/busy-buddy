import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.LocalDateTime;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.FileWriter;
import java.net.URLDecoder;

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

		// Receive completed busyness reports
        server.createContext("/report", exchange -> {
            InputStream input = exchange.getRequestBody();
			String data = new String(input.readAllBytes(), StandardCharsets.UTF_8);
			input.close();
			System.out.println(data);
			String[] parts = data.split("&");
			String location = parts[0].split("=", 2)[1];
			String rating = parts[1].split("=", 2)[1];
			LocalDateTime timestamp = LocalDateTime.now();
			location = URLDecoder.decode(location, StandardCharsets.UTF_8);
			rating = URLDecoder.decode(rating, StandardCharsets.UTF_8);
			
			FileWriter writer = new FileWriter("data/ratings.csv", true);
			writer.write(location + "," + rating + "," + timestamp + "\n");
			writer.close();
			
			exchange.getResponseHeaders().set("Location", "/");
			exchange.sendResponseHeaders(303, -1);
			exchange.close();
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
                body { font-family: -apple-system, system-ui, sans-serif; max-width: 800px;
                       margin: 30px auto; text-align: center; background: #f5f5f5; }
                h1 { margin-bottom: 4px; 
					 background: #000000;
					 color: #CFB991;
				     padding: 20px;
					 border-radius: 8px;
				   }.location { background: white;
								padding: 16px;
    							margin-bottom: 12px;
							    border: 1px solid #dddddd;
							    border-radius: 8px;
							    text-align: left;
				   }
				select { display: block;
					   	 width: 100%;
   					     padding: 10px;
    					 font-size: 16px;
					     border-radius: 4px;
					     margin-bottom: 12px;
					   }
                input { font-size: 18px; padding: 8px; width: 140px; text-transform: uppercase;
                        border: 2px solid #d3d6da; border-radius: 4px; }
                button { font-size: 18px; padding: 8px 16px; margin-left: 4px; border: none;
                         background: #CFB991; color: black; border-radius: 4px; cursor: pointer; }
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
