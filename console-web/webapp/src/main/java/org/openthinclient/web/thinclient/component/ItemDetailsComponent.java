package org.openthinclient.web.thinclient.component;

import com.vaadin.shared.ui.ContentMode;
import com.vaadin.ui.Label;
import org.springframework.web.util.HtmlUtils;

public class ItemDetailsComponent extends Label {

  public ItemDetailsComponent(String name, String description, String mac) {
    super(toHtml(name, description, mac), ContentMode.HTML);
    addStyleName("item-details");
  }

  public static String toHtml(String name, String description, String mac) {
    StringBuilder caption = new StringBuilder("<span class=\"name\">")
        .append(HtmlUtils.htmlEscape(name == null ? "" : name))
        .append("</span>");
    if (description != null && !description.isEmpty()) {
      caption.append("<span class=\"description\">")
          .append(HtmlUtils.htmlEscape(description))
          .append("</span>");
    }
    if (mac != null && !mac.isEmpty()) {
      caption.append("<span class=\"mac\">")
          .append(HtmlUtils.htmlEscape(mac))
          .append("</span>");
    }
    return caption.toString();
  }
}
