package org.openthinclient.web.thinclient.model;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Item {

  private String name;
  private String nameLower;
  private String description;
  private String descriptionLower;
  private String macAddress;
  private String macAddressLower;
  private String macAddressNormalized;
  private Type type;

  private List<ItemConfiguration> configuration = new ArrayList<>();

  public Item(Type type, String name, String description) {
    this(type, name, description, null);
  }

  public Item(Type type, String name, String description, String macAddress) {
    this.type = type;
    setName(name);
    setDescription(description);
    setMacAddress(macAddress);
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    if (name == null) name = "";
    this.name = name;
    this.nameLower = name.toLowerCase();
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    if (description == null) description = "";
    this.description = description;
    this.descriptionLower = description.toLowerCase();
  }

  public String getMacAddress() {
    return macAddress;
  }

  public void setMacAddress(String macAddress) {
    if (macAddress == null) macAddress = "";
    this.macAddress = macAddress;
    this.macAddressLower = macAddress.toLowerCase();
    this.macAddressNormalized = macAddressLower.replace(":", "");
  }

  public Type getType() {
    return type;
  }

  public void setType(Type type) {
    this.type = type;
  }

  public List<ItemConfiguration> getConfiguration() {
    return configuration;
  }

  public void setConfiguration(List<ItemConfiguration> configuration) {
    this.configuration = configuration;
  }

  public void addConfig(ItemConfiguration configuration) {
    configuration.setItem(this);
    this.configuration.add(configuration);
  }

  public ItemConfiguration getConfiguration(String key) {
    return this.configuration.stream().filter(ic -> ic.getKey().equals(key)).findAny().orElse(new ItemConfiguration(key, null));
  }

  public boolean matchesFilterLower(String filter) {
    return nameLower.contains(filter)
        || descriptionLower.contains(filter)
        || macAddressLower.contains(filter)
        || macAddressNormalized.contains(filter);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Item item = (Item) o;
    return Objects.equals(name, item.name) &&
           Objects.equals(description, item.description) &&
           type == item.type &&
           Objects.equals(configuration, item.configuration);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, description, type, configuration);
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
            .append("name", name)
            .append("type", type)
            .append("conf", configuration)
            .toString();
  }

  public enum Type {
    DEVICE,
    APPLICATION,
    APPLICATIONGROUP,
    HARDWARETYPE,
    LOCATION,
    CLIENT,
    CLIENTGROUP,
    USER,
    USERGROUP,
    PRINTER
  }
}
