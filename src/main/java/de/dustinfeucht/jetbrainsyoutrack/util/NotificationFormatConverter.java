package de.dustinfeucht.jetbrainsyoutrack.util;

import org.springframework.stereotype.Component;

/**
 * Converts notification formats.
 */
@Component
public class NotificationFormatConverter {

  /**
   * Converts HTML to Markdown.
   *
   * <p>Important note: Currently only removes simple HTML tags.
   *
   * @param html HTML to convert
   * @return Markdown text
   */
  public String convertFromHtmlToMarkdown(String html) {
    return html.replaceAll("<[^>]*>", "");
  }

}
