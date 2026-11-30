package fr.umontpellier.hai704i.hotel.web;

import fr.umontpellier.hai704i.hotel.domain.AuthentificationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AgenceAuthInterceptor implements HandlerInterceptor
{
    private final String expectedAgencyId;
    private final String expectedAgencySecret;

    public AgenceAuthInterceptor(@Value("${hotel.auth.agency-id:agence1}") String expectedAgencyId, @Value("${hotel.auth.agency-secret:secret123}") String expectedAgencySecret)
    {
        this.expectedAgencyId = expectedAgencyId;
        this.expectedAgencySecret = expectedAgencySecret;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
    {
        String agencyId = request.getHeader("X-Agency-Id");
        String agencySecret = request.getHeader("X-Agency-Secret");

        if (!expectedAgencyId.equals(agencyId) || !expectedAgencySecret.equals(agencySecret))
        {
            throw new AuthentificationException("Authentification agence requise ou invalide.");
        }
        return true;
    }
}
