package fr.umontpellier.hai704i.comparateur;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class ComparateurApplication
{
    public static void main(String[] args)
    {
        new SpringApplicationBuilder(ComparateurApplication.class)
            .headless(false)
            .run(args);
    }
}
