package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.domain.HotelConfig;
import fr.umontpellier.hai704i.agence.domain.HotelRegistry;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "agence")
public class HotelsProperties implements HotelRegistry
{
    private List<HotelConfig> hotels = new ArrayList<>();

    public List<HotelConfig> getHotels()
    {
        return hotels;
    }

    public void setHotels(List<HotelConfig> hotels)
    {
        this.hotels = hotels;
    }
}
