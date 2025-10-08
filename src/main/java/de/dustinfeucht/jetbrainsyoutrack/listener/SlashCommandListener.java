package de.dustinfeucht.jetbrainsyoutrack.listener;

import de.dustinfeucht.jetbrainsyoutrack.service.YouTrackService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import org.springframework.stereotype.Component;

/**
 * Listener for slash commands.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SlashCommandListener extends ListenerAdapter {

  private final YouTrackService youTrackService;

  @Override
  public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
    if (!event.getName().equals("create-issue")) {
      return;
    }

    String title = event.getOption("title", OptionMapping::getAsString);
    String description = event.getOption("description", OptionMapping::getAsString);

    try {
      log.info("Creating issue: {} - {}", title, description);
      youTrackService.createIssue(title, description);
      log.info("Successfully created Issue.");
      reply(event, "Issue created");
    } catch (Exception e) {
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      reply(event, "Issue creation failed");
      log.error("Could not create issue", e);
    }
  }

  private void reply(SlashCommandInteractionEvent event, String content) {
    event.reply(content)
        .setEphemeral(true)
        .queue();
  }
}
