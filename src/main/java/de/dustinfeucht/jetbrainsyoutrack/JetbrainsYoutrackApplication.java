package de.dustinfeucht.jetbrainsyoutrack;

import de.dustinfeucht.jetbrainsyoutrack.listener.SlashCommandListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class JetbrainsYoutrackApplication {

  public static void main(String[] args) {
    SpringApplication.run(JetbrainsYoutrackApplication.class, args);
  }

  @Bean(destroyMethod = "shutdownNow")
  public JDA jda(SlashCommandListener slashCommandListener) {
    String token = System.getenv("DISCORD_TOKEN");
    JDA jda = JDABuilder.createLight(token)
        .addEventListeners(slashCommandListener)
        .build();

    // Register a slash command to create issues.
    jda.updateCommands().addCommands(
        Commands.slash("create-issue", "Creates a new issue in YouTrack")
            .addOption(OptionType.STRING, "title", "The title of the issue", true)
            .addOption(OptionType.STRING, "description", "The description of the issue", true)
    ).queue();
    return jda;
  }

}
