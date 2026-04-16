package dev.scyye;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageUploader {

	public static String uploadImage(File imageFile, String apiKey) throws IOException {
		String boundary = "===" + System.currentTimeMillis() + "===";
		String LINE_FEED = "\r\n";

		URL url = new URL("https://api.imgbb.com/1/upload?key=" + apiKey);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setDoOutput(true);
		conn.setUseCaches(false);
		conn.setRequestMethod("POST");
		conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

		try (OutputStream outputStream = conn.getOutputStream();
			 PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true)) {

			// File part
			writer.append("--").append(boundary).append(LINE_FEED);
			writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"")
					.append(imageFile.getName()).append("\"").append(LINE_FEED);
			writer.append("Content-Type: application/octet-stream").append(LINE_FEED);
			writer.append(LINE_FEED).flush();

			try (FileInputStream inputStream = new FileInputStream(imageFile)) {
				byte[] buffer = new byte[4096];
				int bytesRead;
				while ((bytesRead = inputStream.read(buffer)) != -1) {
					outputStream.write(buffer, 0, bytesRead);
				}
				outputStream.flush();
			}

			writer.append(LINE_FEED).flush();
			writer.append("--").append(boundary).append("--").append(LINE_FEED).flush();
		}

		int status = conn.getResponseCode();
		InputStream is = (status == 200) ? conn.getInputStream() : conn.getErrorStream();
		StringBuilder response = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
			String line;
			while ((line = br.readLine()) != null) response.append(line);
		}

		if (status != 200) throw new IOException("Upload failed: " + response.toString());

		// Extract URL from JSON response
		String responseStr = response.toString();
		String imageUrl = responseStr.split("\"url\":\"")[1].split("\"")[0].replace("\\/", "/");
		return imageUrl;
	}
}
