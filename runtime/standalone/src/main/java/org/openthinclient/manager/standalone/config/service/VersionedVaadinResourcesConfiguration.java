package org.openthinclient.manager.standalone.config.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriUtils;

@Configuration
public class VersionedVaadinResourcesConfiguration {

  @Bean
  public FilterRegistrationBean<OncePerRequestFilter>
  versionedVaadinResourcesFilter(
      @Value("${application.version}") String version
  ) {
    String prefix = "/assets/" + version + "/VAADIN/";

    FilterRegistrationBean<OncePerRequestFilter> registration =
        new FilterRegistrationBean<>();
    registration.setName("versionedVaadinResourcesFilter");
    registration.addUrlPatterns("/assets/*");

    registration.setFilter(new OncePerRequestFilter() {
      @Override
      protected void doFilterInternal(
          HttpServletRequest request,
          HttpServletResponse response,
          FilterChain filterChain
      ) throws ServletException, IOException {
        String path = UriUtils.decode(
            request.getRequestURI().substring(
                request.getContextPath().length()),
            StandardCharsets.UTF_8);
        if (!path.startsWith(prefix)) {
          response.sendError(HttpServletResponse.SC_NOT_FOUND);
          return;
        }
        String resource = path.substring(prefix.length());
        if (resource.contains("\\") || resource.contains("%")
            || resource.contains(";") || resource.startsWith("/")
            || resource.isEmpty()) {
          response.sendError(HttpServletResponse.SC_BAD_REQUEST);
          return;
        }
        for (String segment : resource.split("/")) {
          if (segment.equals(".") || segment.equals("..")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
          }
        }
        request.getRequestDispatcher("/VAADIN/" + resource)
               .forward(request, response);
      }
    });
    return registration;
  }
}
