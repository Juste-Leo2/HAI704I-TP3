package fr.umontpellier.hai704i.comparateur.client;

import fr.umontpellier.hai704i.comparateur.domain.AgenceConfig;
import fr.umontpellier.hai704i.comparateur.domain.AgenceRegistry;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "comparateur")
public class AgencesProperties implements AgenceRegistry
{
    private List<AgenceConfig> agences = new ArrayList<>();

    @Override
    public List<AgenceConfig> getAgences()
    {
        return agences;
    }

    public void setAgences(List<AgenceConfig> agences)
    {
        this.agences = agences;
    }
}
