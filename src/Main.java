import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.FileWriter;
import java.net.URLDecoder;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.util.List;
import java.time.format.DateTimeParseException;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Display Busy Buddy webpage
        server.createContext("/", exchange -> {
            Map<String, String> latestReports = getLatestReports();
			Map<String, String> recentReports = getRecentReports();

			// Reuses HTML template for each request without modifying it
			String html = PAGE;

			// Replaces HTML placeholders with saved reports to display current conditions
			html = html.replace("WALC_STATUS", latestReports.getOrDefault("WALC", "No reports submitted"));
			html = html.replace("HICK_STATUS", latestReports.getOrDefault("Hicks Library", "No reports submitted"));
			html = html.replace("PMU_STATUS", latestReports.getOrDefault("PMU", "No reports submitted"));
			html = html.replace("CR_STATUS", latestReports.getOrDefault("Co-Rec", "No reports submitted"));
			html = html.replace("NAG_STATUS", latestReports.getOrDefault("Northwestern Avenue Garage", "No reports submitted"));

			html = html.replace("WALC_RECENT", recentReports.getOrDefault("WALC", "No reports in the past hour"));
			html = html.replace("HICK_RECENT", recentReports.getOrDefault("Hicks Library", "No reports in the past hour"));
			html = html.replace("PMU_RECENT", recentReports.getOrDefault("PMU", "No reports in the past hour"));
			html = html.replace("CR_RECENT", recentReports.getOrDefault("Co-Rec", "No reports in the past hour"));
			html = html.replace("NAG_RECENT", recentReports.getOrDefault("Northwestern Avenue Garage", "No reports in the past hour"));
			
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
			
        });

		// Receive completed busyness reports
        server.createContext("/report", exchange -> {
			// Needs POST because stored data is modified with each new report
			if (!exchange.getRequestMethod().equals("POST")) {
				exchange.sendResponseHeaders(405, -1);
				exchange.close();
				return;
			}
			
			InputStream input = exchange.getRequestBody();
			String data = new String(input.readAllBytes(), StandardCharsets.UTF_8);
			input.close();
			// Validates form structure before extracting values from key-value pairs
			String[] parts = data.split("&");

			if (parts.length != 2 || !parts[0].contains("=") || !parts[1].contains("=")) {
				exchange.sendResponseHeaders(400, -1);
				exchange.close();
				return;
			}
			
			String location = parts[0].split("=", 2)[1];
			String rating = parts[1].split("=", 2)[1];
			LocalDateTime timestamp = LocalDateTime.now();
			location = URLDecoder.decode(location, StandardCharsets.UTF_8);
			rating = URLDecoder.decode(rating, StandardCharsets.UTF_8);

			// Validate submitted values on the server in case dropdowns are bypassed
			List<String> validLocations = List.of("WALC", "PMU", "Hicks Library", "Co-Rec", "Northwestern Avenue Garage");
			List<String> validRatings = List.of("Empty", "Moderate", "Busy", "Full");

			if (!validLocations.contains(location) || !validRatings.contains(rating)) {
				exchange.sendResponseHeaders(400, -1);
				exchange.close();
				return;
			}

			// Uses CSV for easy storage and appends to protect existing data
			FileWriter writer = new FileWriter("data/ratings.csv", true);
			writer.write(location + "," + rating + "," + timestamp + "\n");
			writer.close();

			// Redirect to dashboard so most recent report is displayed
			exchange.getResponseHeaders().set("Location", "/");
			exchange.sendResponseHeaders(303, -1);
			exchange.close();
        });

        server.setExecutor(null);
		System.out.println("Busy Buddy running at http://localhost:8080");
        server.start();
    }

	private static Map<String, String> getLatestReports() throws IOException {
		// Each location mapped to status and time for easy storage and retrieval
	    Map<String, String> latestReports = new LinkedHashMap<>();
	    File file = new File("data/ratings.csv");

		// CSV file might not exist till first report is submitted
	    if (!file.exists()) {
	        return latestReports;
	    }
	
	    BufferedReader reader = new BufferedReader(new FileReader(file));
	    String line = reader.readLine();
	
	    while (line != null) {
	        String[] parts = line.split(",");
	
	        if (parts.length == 3) {
	            String location = parts[0];
	            String rating = parts[1];
				try {
		            LocalDateTime timestamp = LocalDateTime.parse(parts[2]);
		
		            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a");
					// Reports stored chronologically so overwriting entries retains latest rating
					latestReports.put(location, rating + " | " + timestamp.format(formatter));
				} catch (DateTimeParseException e) {
					// Skips invalid records so valid reports can still be displayed
					System.out.println("Report with invalid timestamp skipped");
				}
	        }

			line = reader.readLine();
	    }
	
	    reader.close();
	    return latestReports;
	}

	private static Map<String, String> getRecentReports() throws IOException {
		// Recent reports grouped by location
	    Map<String, String> recentReports = new LinkedHashMap<>();
		// Filters past-hour reports without deleting all of them
		LocalDateTime cutoff = LocalDateTime.now().minusHours(1);
	    File file = new File("data/ratings.csv");

		// CSV file might not exist till first report is submitted
	    if (!file.exists()) {
	        return recentReports;
	    }
	
	    BufferedReader reader = new BufferedReader(new FileReader(file));
	    String line = reader.readLine();
	
	    while (line != null) {
	        String[] parts = line.split(",");
	
	        if (parts.length == 3) {
	            String location = parts[0];
	            String rating = parts[1];
				try {
	            	LocalDateTime timestamp = LocalDateTime.parse(parts[2]);

					if (timestamp.isAfter(cutoff)) {
	   		 			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a");
						// Displays most recent submission first
						String previous = recentReports.getOrDefault(location, "");
						recentReports.put(location, rating + " | " + timestamp.format(formatter) + "<br>" + previous);
					}
				} catch (DateTimeParseException e) {
					// Skips invalid records so valid reports can still be displayed
					System.out.println("Report with invalid timestamp skipped");
				}
	
	        }

			line = reader.readLine();
	    }
	
	    reader.close();
	    return recentReports;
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
                button { font-size: 18px; padding: 8px 16px; margin-left: 4px; border: none;
                         background: #CFB991; color: black; border-radius: 4px; cursor: pointer; }
              </style>
            </head>
            <body>
              <h1>Busy Buddy</h1>
			  <h2>Campus Status</h2>
				<div class="location">
    				<h3>WALC</h3>
    				<p>WALC_STATUS</p>
					<h4>Reports in the Past Hour</h4>
					<div>WALC_RECENT</div>
				</div>
				<div class="location">
    				<h3>Hicks Library</h3>
    				<p>HICK_STATUS</p>
					<h4>Reports in the Past Hour</h4>
					<div>HICK_RECENT</div>
				</div>
				<div class="location">
    				<h3>PMU</h3>
    				<p>PMU_STATUS</p>
					<h4>Reports in the Past Hour</h4>
					<div>PMU_RECENT</div>
				</div>
				<div class="location">
    				<h3>Co-Rec</h3>
    				<p>CR_STATUS</p>
					<h4>Reports in the Past Hour</h4>
					<div>CR_RECENT</div>
				</div>
				<div class="location">
    				<h3>Northwestern Avenue Garage</h3>
    				<p>NAG_STATUS</p>
					<h4>Reports in the Past Hour</h4>
					<div>NAG_RECENT</div>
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
