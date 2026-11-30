package fr.umontpellier.hai704i.hotel.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer
{
    private final AgenceAuthInterceptor agenceAuthInterceptor;

    public WebConfig(AgenceAuthInterceptor agenceAuthInterceptor)
    {
        this.agenceAuthInterceptor = agenceAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(agenceAuthInterceptor)
            .addPathPatterns("/api/v1/reservations/**");
    }
}
