// Fichier adapte du TP2 pour lancer l'interface graphique Swing sous Spring Boot
package fr.umontpellier.hai704i.comparateur.gui;

import fr.umontpellier.hai704i.comparateur.domain.ComparateurService;
import javax.swing.SwingUtilities;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "comparateur.mode", havingValue = "gui")
public class GuiRunner implements CommandLineRunner
{
    private final ComparateurService service;

    public GuiRunner(ComparateurService service)
    {
        this.service = service;
    }

    @Override
    public void run(String... args)
    {
        SwingUtilities.invokeLater(() ->
        {
            SwingUI ui = new SwingUI(service);
            ui.setVisible(true);
        });
    }
}
