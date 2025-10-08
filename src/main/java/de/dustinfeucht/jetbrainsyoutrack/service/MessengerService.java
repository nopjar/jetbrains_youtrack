package de.dustinfeucht.jetbrainsyoutrack.service;

import de.dustinfeucht.jetbrainsyoutrack.dto.YouTrackNotificationResponse;
import de.dustinfeucht.jetbrainsyoutrack.util.NotificationFormatConverter;
import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import org.springframework.stereotype.Service;

/**
 * Service to send messages to Discord.
 */
@Service
@RequiredArgsConstructor
public class MessengerService {

  private final JDA jda;
  private final NotificationFormatConverter converter;

  public void sendMessage(YouTrackNotificationResponse response) {
    TextChannel channel = jda.getTextChannelById(System.getenv("DISCORD_CHANNEL_ID"));
    if (channel == null) {
      throw new IllegalStateException("Could not find channel");
    }

    channel.sendMessage(converter.convertFromHtmlToMarkdown(response.content()))
        .queue();
  }

}
