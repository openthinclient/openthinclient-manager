package org.openthinclient.web.thinclient;

import org.junit.Test;
import org.openthinclient.common.model.Application;
import org.openthinclient.common.model.Client;
import org.openthinclient.common.model.ClientMetaData;
import org.openthinclient.web.thinclient.model.Item;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ProfilePropertiesBuilderTest {

  @Test
  public void createItemsIncludesMacForClientsAndMetadata() {
    Client client = new Client();
    client.setName("client");
    client.setMacAddress("00:11:22:33:44:55");
    ClientMetaData metadata = new ClientMetaData();
    metadata.setName("metadata");
    metadata.setMacAddress("aa:bb:cc:dd:ee:ff");
    Application application = new Application();
    application.setName("application");

    List<Item> items = ProfilePropertiesBuilder.createItems(Arrays.asList(client, metadata, application));

    assertEquals("00:11:22:33:44:55", items.get(0).getMacAddress());
    assertEquals("aa:bb:cc:dd:ee:ff", items.get(1).getMacAddress());
    assertNull(items.get(2).getMacAddress());
  }

  @Test
  public void filteredItemsIncludeMacAndMatchItemsWithNoMac() {
    Client client = new Client();
    client.setName("client");
    client.setMacAddress("00:11:22:33:44:55");

    Item item = ProfilePropertiesBuilder.createFilteredItemsFromDO(
        Collections.singletonList(client), Client.class).get(0);

    assertEquals("00:11:22:33:44:55", item.getMacAddress());
    assertEquals(new Item(Item.Type.CLIENT, "client", client.getDescription()), item);
  }
}
