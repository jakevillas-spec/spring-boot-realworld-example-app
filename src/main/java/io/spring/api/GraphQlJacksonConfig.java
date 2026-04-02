package io.spring.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.lang.reflect.Type;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.server.support.SerializableGraphQlRequest;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * The global Jackson config enables UNWRAP_ROOT_VALUE for the REST API (RealWorld spec), which
 * breaks GraphQL request parsing because {@link SerializableGraphQlRequest} has no
 * {@code @JsonRootName}. This configurer prepends a type-restricted converter (without root-value
 * unwrapping) that only handles {@link SerializableGraphQlRequest}, so REST DTOs continue to fall
 * through to the default converter with UNWRAP_ROOT_VALUE enabled.
 */
@Configuration
public class GraphQlJacksonConfig implements WebMvcConfigurer {

  @Override
  public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
    ObjectMapper graphQlMapper = new ObjectMapper();
    graphQlMapper.findAndRegisterModules();
    converters.add(0, new GraphQlRequestMessageConverter(graphQlMapper));
  }

  private static class GraphQlRequestMessageConverter extends MappingJackson2HttpMessageConverter {

    GraphQlRequestMessageConverter(ObjectMapper objectMapper) {
      super(objectMapper);
    }

    @Override
    public boolean canRead(Type type, Class<?> contextClass, MediaType mediaType) {
      if (type instanceof Class<?> clazz
          && SerializableGraphQlRequest.class.isAssignableFrom(clazz)) {
        return super.canRead(type, contextClass, mediaType);
      }
      return false;
    }

    @Override
    public boolean canRead(Class<?> clazz, MediaType mediaType) {
      if (SerializableGraphQlRequest.class.isAssignableFrom(clazz)) {
        return super.canRead(clazz, mediaType);
      }
      return false;
    }

    @Override
    public boolean canWrite(Class<?> clazz, MediaType mediaType) {
      return false;
    }
  }
}
