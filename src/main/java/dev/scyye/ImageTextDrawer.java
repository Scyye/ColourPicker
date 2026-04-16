package dev.scyye;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class ImageTextDrawer {

	public static void easyDraw(String text, Color color) throws IOException {
		BufferedImage in = ImageIO.read(new File("in.png"));
		Font font = new Font("Consolas", Font.BOLD, 16);
		BufferedImage out = drawTextOnImage(in, text, List.of(new Point(8, 23), new Point(8, 73)), font, color);
		ImageIO.write(out, "png", new File("out.png"));
	}

	/**
	 * Draws the same text onto an image at multiple positions with a specified color.
	 *
	 * @param image     The image to draw on
	 * @param text      The text to add
	 * @param positions A list of Point objects where each Point is (x,y) for the text
	 * @param font      The font to use
	 * @param color     The color of the text
	 * @return          The modified image with the text
	 */
	public static BufferedImage drawTextOnImage(
			BufferedImage image,
			String text,
			List<Point> positions,
			Font font,
			Color color) {

		Graphics2D g2d = image.createGraphics();

		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
				RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		g2d.setFont(font);
		g2d.setColor(color);

		// Draw text at each position
		for (Point pos : positions) {
			g2d.drawString(text, pos.x, pos.y);
		}

		g2d.dispose();
		return image;
	}
}

