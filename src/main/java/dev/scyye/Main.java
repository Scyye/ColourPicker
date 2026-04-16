package dev.scyye;

import com.github.kaktushose.jda.commands.JDACommands;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

import java.awt.*;
import java.io.File;

public class Main {
	public static Main instance;
	public JDA jda;

	public Main() {
		instance = this;
		jda = JDABuilder.createDefault("MTQyMDU2MTU5MjkxNDgwNDkwNg.GvE7oI.55D4Aar1oOueW1ODXqldTLOsQAbv3yGAj7fmjA")
				.enableIntents(GatewayIntent.GUILD_MEMBERS).build();
		JDACommands.builder(jda, Main.class, 	"dev.scyye.commands")
				.start();
	}

	public static void main(String[] args) {
		new Main();
	}
}
