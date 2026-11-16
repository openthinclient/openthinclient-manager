package org.openthinclient.manager.standalone.config.service;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.vaadin.annotations.Theme;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinServlet;
import com.vaadin.shared.Version;
import com.vaadin.ui.UI;
import java.util.Collections;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.openthinclient.wizard.WizardApplicationConfiguration;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class VersionedVaadinResourcesTest {

  private static WebServer server;
  private static String baseUrl;
  private final TestRestTemplate client = new TestRestTemplate();

  @Theme("openthinclient")
  public static class TestUI extends UI {
    @Override
    protected void init(VaadinRequest request) {
    }
  }

  @BeforeClass
  public static void startServer() {
    UndertowServletWebServerFactory factory = new UndertowServletWebServerFactory();
    factory.setPort(0);
    factory.setContextPath("/manager");
    server = factory.getWebServer(context -> {
      ServletRegistrationBean<VaadinServlet> servlet =
          new ServletRegistrationBean<>(new VaadinServlet(), "/ui/*", "/VAADIN/*");
      servlet.addInitParameter("UI", TestUI.class.getName());
      servlet.addInitParameter("productionMode", "true");
      servlet.addInitParameter("Resources", "/manager/assets/test-version");
      servlet.onStartup(context);
      new WizardApplicationConfiguration().redirectToWizardFilter().onStartup(context);
      new VersionedVaadinResourcesConfiguration()
          .versionedVaadinResourcesFilter("test-version").onStartup(context);
    });
    server.start();
    baseUrl = "http://localhost:" + server.getPort() + "/manager";
  }

  @AfterClass
  public static void stopServer() {
    if (server != null) {
      server.stop();
    }
  }

  @Test
  public void bootstrapAndResourcesUseVersionedBase() {
    String bootstrap = client.getForObject(baseUrl + "/ui/", String.class);
    assertTrue(bootstrap.contains("/manager/assets/test-version/VAADIN/vaadinBootstrap.js"));
    assertTrue(bootstrap.contains("/manager/assets/test-version/VAADIN/"));

    assertSameResource("/themes/openthinclient/styles.css?v=" + Version.getFullVersion());
    assertSameResource("/themes/openthinclient/thinclients.css");
    assertSameResource("/vaadinBootstrap.js?v=" + Version.getFullVersion());
    assertSameResource("/widgetsets/com.vaadin.DefaultWidgetSet/com.vaadin.DefaultWidgetSet.nocache.js");
    assertSameResource("/themes/openthinclient/icon/filter.svg");
  }

  @Test
  public void rejectsUnknownVersionsAndMissingResources() {
    assertEquals(HttpStatus.NOT_FOUND,
        client.getForEntity(baseUrl + "/assets/old/VAADIN/vaadinBootstrap.js", String.class).getStatusCode());
    assertEquals(HttpStatus.NOT_FOUND,
        client.getForEntity(baseUrl + "/assets/test-version/VAADIN/missing.css", String.class).getStatusCode());
  }

  @Test
  public void rejectsPathsThatCouldEscapeTheVaadinDirectory() throws Exception {
    for (String resource : new String[] {"../secret", "%252e%252e/secret", "a;param/secret"}) {
      MockHttpServletRequest request = new MockHttpServletRequest(
          "GET", "/manager/assets/test-version/VAADIN/" + resource);
      request.setContextPath("/manager");
      MockHttpServletResponse response = new MockHttpServletResponse();
      new VersionedVaadinResourcesConfiguration().versionedVaadinResourcesFilter("test-version")
          .getFilter().doFilter(request, response, new MockFilterChain());
      assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus());
    }
  }

  @Test
  public void resourceBaseUsesApplicationVersionAndContextPath() throws Exception {
    StandardEnvironment environment = new StandardEnvironment();
    environment.getPropertySources().addFirst(new ResourcePropertySource("classpath:application.properties"));
    String version = environment.getProperty("application.version");
    assertEquals("/assets/" + version, environment.getProperty("vaadin.servlet.resources"));
    environment.getPropertySources().addFirst(
        new MapPropertySource("context", Collections.singletonMap("server.servlet.context-path", "/manager")));
    assertEquals("/manager/assets/" + version, environment.getProperty("vaadin.servlet.resources"));
  }

  private void assertSameResource(String path) {
    ResponseEntity<byte[]> original = client.getForEntity(baseUrl + "/VAADIN" + path, byte[].class);
    ResponseEntity<byte[]> versioned =
        client.getForEntity(baseUrl + "/assets/test-version/VAADIN" + path, byte[].class);
    assertEquals(HttpStatus.OK, versioned.getStatusCode());
    assertEquals(original.getHeaders().getContentType(), versioned.getHeaders().getContentType());
    assertArrayEquals(original.getBody(), versioned.getBody());
  }
}
