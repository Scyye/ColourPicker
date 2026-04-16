package dev.scyye.commands;

import com.github.kaktushose.jda.commands.annotations.interactions.*;
import com.github.kaktushose.jda.commands.annotations.interactions.Button;
import com.github.kaktushose.jda.commands.dispatching.events.interactions.CommandEvent;
import com.github.kaktushose.jda.commands.dispatching.events.interactions.ComponentEvent;
import dev.scyye.Client;
import dev.scyye.ImageTextDrawer;
import dev.scyye.ImageUploader;
import kotlin.text.Regex;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.interactions.components.buttons.ButtonStyle;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Interaction
public class PickerCommand {
	static HashMap<String, NamedColor> userColourChoices = new HashMap<>();
	static Client pizzaClient = new Client("https://api.color.pizza/");
	static Client TCAPIClient = new Client("https://www.thecolorapi.com/");
	@Command(value = "pickcolour", desc = "Pick a role colour")
	public void pickColour(CommandEvent event,
						   @Param(value = "color", name="Colour")String colourText) throws IOException {
		NamedColor colour = getColourFromText(colourText);
		userColourChoices.put(event.getUser().getId(), colour);

		ImageTextDrawer.easyDraw(event.getMember().getEffectiveName(), colour.color);

		event.with().components("onConfirm", "onCancel").ephemeral(true).reply(
				new EmbedBuilder().setColor(colour.color)
						.setTitle("Confirm Color Choice")
						.setImage(ImageUploader.uploadImage(new File("out.png"),
								"6de61fde5f921151a7d438949f762972"))
						.setDescription("You have chosen %s (%s). Click the button below to confirm.".formatted(colour.name.isBlank() ? "Unknown" : colour.name, String.format("#%02x%02x%02x", colour.color.getRed(), colour.color.getGreen(), colour.color.getBlue()).toUpperCase()))
		);
	}

	@Button(value="Confirm", style = ButtonStyle.PRIMARY)
	public void onConfirm(ComponentEvent event) {
		NamedColor colour = userColourChoices.get(event.getUser().getId());
		List<Role> colourRoles = event.getGuild().getRoles().stream().filter(role -> role.getName().contains("bot-colour")).toList();

		if (Objects.equals(colour.name, "null") || colour.color == null) {
			event.with().keepComponents(false).ephemeral(true).reply("Invalid colour choice. Please try again.");
			return;
		}

		String displayText = "%s (%s)".formatted(colour.name.isBlank() ? "Unknown" : colour.name, String.format("#%02x%02x%02x", colour.color.getRed(), colour.color.getGreen(), colour.color.getBlue()).toUpperCase());

		colourRoles.stream().filter(role -> role.getColor().equals(colour.color)).findFirst().ifPresent(role -> {
			role.getGuild().modifyRolePositions().selectPosition(role).moveBelow(event.getGuild().getBotRole())
					.and(event.getGuild().addRoleToMember(event.getMember(), role)).queue();
			event.with().keepComponents(false).ephemeral(true).reply("Set your colour to "+displayText + " with an existing role!");
		});

		if (colourRoles.stream().noneMatch(role -> role.getColor().getRGB() == colour.color.getRGB())) {
			event.getGuild().createRole()
					.setName(colour.name+"-bot-colour")
					.setColor(colour.color)
					.queue(role -> {
						role.getGuild().modifyRolePositions().selectPosition(role).moveBelow(event.getGuild().getBotRole())
										.and(event.getGuild().addRoleToMember(event.getMember(), role)).queueAfter(3, TimeUnit.SECONDS);
					});
			event.with().keepComponents(false).ephemeral(true).reply("Set your colour to "+displayText + " with a new role!");
		}
		event.getMember().getRoles().stream()
				.filter(role -> role.getName().contains("bot-colour")&&!Objects.equals(role.getColor(), colour.color))
				.forEach(role -> event.getGuild().removeRoleFromMember(event.getMember(), role).queue());

		userColourChoices.remove(event.getUser().getId());
	}

	@Button(value="Cancel", style = ButtonStyle.DANGER)
	public void onCancel(ComponentEvent event) {
		userColourChoices.remove(event.getUser().getId());
		event.with().keepComponents(false).ephemeral(true).reply("Cancelled colour selection.");
	}

	/*@AutoComplete("pickcolour")
	public void pickColourAutoComplete(AutoCompleteEvent event) {
		event.replyChoiceStrings("Input Hex (prefix either 0x or #)", "Input Name", "Random");
	}*/

	@Command(value = "clean", desc = "Clean up unused colour roles")
	@CommandConfig(enabledFor = Permission.MANAGE_ROLES)
	public void onClean(CommandEvent event) {
		List<Role> colourRoles = event.getGuild().getRoles().stream().filter(role ->
				role.getName().contains("bot-colour")).toList();
		for (Role role : colourRoles) {
			event.getGuild().loadMembers().onSuccess(members -> {
				if (members.stream().noneMatch(member -> member.getRoles().contains(role))) {
					role.delete().queue();
				}
			});
		}
		event.reply("Removed unused colour roles.");
	}

	private static NamedColor getColourFromText(String colour) {
		colour = colour.toLowerCase().replaceAll(" ", "");
		// Get the hex from either: The hex code, any colour name, "random"
		if (colour.equalsIgnoreCase("random"))
			// Get a random colour
			return new NamedColor("", new Color((int)(Math.random() * 0x1000000)));
		else if ((colour.startsWith("#") && colour.length() == 7 && colour.matches("#[0-9a-fA-F]{6}")) ||
				(colour.startsWith("0x") && colour.length() == 8 && colour.matches("0x[0-9a-fA-F]{6}"))) {
			return new NamedColor("", Color.decode(colour));
		}
		else {
			String data = pizzaClient.getString("v1/names/?name=" + colour, null);
			Regex regex = new Regex("\\[\\{\"name\":\"(.+?)\".+?,\"rgb\":\\{\"r\":([0-9]{1,3}),\"g\":([0-9]{1,3}),\"b\":([0-9]{1,3})");
			var find = regex.find(data, 0);

			if (find == null) {
				String hex=memeColourHasherWhatIsWrongWithHarb(colour);
				return new NamedColor("", Color.decode(hex));
			}
			var values = find.getGroupValues();
			return new NamedColor(values.get(1), new Color(Integer.parseInt(values.get(2)), Integer.parseInt(values.get(3)), Integer.parseInt(values.get(4))));
		}
	}

	private static String memeColourHasherWhatIsWrongWithHarb(String colour) {
		int acc = colour.chars().sum();
		for (int index = 0; index < colour.length(); index++) {
			char cur = colour.charAt(index);
			acc = ((index == 1 ? colour.charAt(0) : acc) * cur + 15) % 16581375;
		}
		return String.format("#%06x", acc);
	}

	private record NamedColor(String name, Color color) {
		public String getHex() {
			return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()).toUpperCase();
		}

		public NamedColor(String name, Color color) {
			this.color = color;
			if (!name.isBlank()) {
				this.name = name;
			} else {
				String data = TCAPIClient.getString("/id?hex=" + getHex(), null);
				Regex regex = new Regex(".+name\":\\{\"value\":\"(.+?)\",");
				var find = regex.find(data, 0);
				if (find == null) {
					new NamedColor("", Color.decode(memeColourHasherWhatIsWrongWithHarb(name)));
				}
				var values = find.getGroupValues();
				this.name = values.get(1);
			}
		}
	}
}
