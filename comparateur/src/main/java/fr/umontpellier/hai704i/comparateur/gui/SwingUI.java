// Fichier adapte du TP2 (HAI704I-TP2/agence/src/main/java/hai704i/agence/gui/SwingUI.java)
// Interface graphique Swing pour le comparateur (Partie F - Bonus)
// Reutilise directement ComparateurService sans aucun appel HTTP

package fr.umontpellier.hai704i.comparateur.gui;

import fr.umontpellier.hai704i.comparateur.domain.ComparateurService;
import fr.umontpellier.hai704i.comparateur.domain.IncidentAgence;
import fr.umontpellier.hai704i.comparateur.domain.OffreComparee;
import fr.umontpellier.hai704i.comparateur.domain.ReservationComparateur;
import fr.umontpellier.hai704i.comparateur.domain.ResultatComparaison;
import fr.umontpellier.hai704i.comparateur.domain.ResultatReservationComparateur;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class SwingUI extends JFrame
{
    private final ComparateurService service;

    // Champs de recherche avec valeurs par defaut pratiques
    private final JTextField champVille = new JTextField("Montpellier", 10);
    private final JTextField champArrivee = new JTextField("", 9);
    private final JTextField champDepart = new JTextField("", 9);
    private final JTextField champPersonnes = new JTextField("2", 3);

    // Tableau des offres
    private final DefaultTableModel modeleTable;
    private final JTable tableOffres;
    private final List<OffreComparee> offresCourantes = new ArrayList<>();

    // Barre d'etat
    private final JLabel labelStatut = new JLabel("Pret.");

    public SwingUI(ComparateurService service)
    {
        super("Comparateur d'Hotels - Interface Graphique (Partie F)");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Panneau superieur : Filtres de recherche
        JPanel panneauFiltres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panneauFiltres.setBorder(BorderFactory.createTitledBorder("Criteres de recherche"));

        panneauFiltres.add(new JLabel("Ville :"));
        panneauFiltres.add(champVille);
        panneauFiltres.add(new JLabel("Arrivee (AAAA-MM-JJ) :"));
        panneauFiltres.add(champArrivee);
        panneauFiltres.add(new JLabel("Depart (AAAA-MM-JJ) :"));
        panneauFiltres.add(champDepart);
        panneauFiltres.add(new JLabel("Pers. :"));
        panneauFiltres.add(champPersonnes);

        add(panneauFiltres, BorderLayout.NORTH);

        // Zone centrale : Tableau des offres
        String[] colonnes = { "#", "Ref", "Agence", "Hotel", "Ville", "Arrivee", "Depart", "Pers.", "Prix (EUR)" };
        modeleTable = new DefaultTableModel(colonnes, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        tableOffres = new JTable(modeleTable);
        tableOffres.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableOffres.setRowHeight(24);
        tableOffres.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(new JScrollPane(tableOffres), BorderLayout.CENTER);

        // Panneau inferieur : Boutons d'action et Statut
        JPanel panneauBas = new JPanel(new BorderLayout(5, 5));

        JPanel panneauBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton btnRechercher = new JButton("1. Rechercher des offres");
        JButton btnReserver = new JButton("2. Reserver l'offre selectionnee");
        JButton btnConsulter = new JButton("3. Consulter une reservation");
        JButton btnEffacer = new JButton("4. Effacer");

        panneauBoutons.add(btnRechercher);
        panneauBoutons.add(btnReserver);
        panneauBoutons.add(btnConsulter);
        panneauBoutons.add(btnEffacer);

        panneauBas.add(panneauBoutons, BorderLayout.NORTH);
        labelStatut.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        panneauBas.add(labelStatut, BorderLayout.SOUTH);

        add(panneauBas, BorderLayout.SOUTH);

        // Actions des boutons
        btnRechercher.addActionListener(e -> lancerRecherche());
        btnReserver.addActionListener(e -> lancerReservation());
        btnConsulter.addActionListener(e -> lancerConsultation());
        btnEffacer.addActionListener(e ->
        {
            modeleTable.setRowCount(0);
            offresCourantes.clear();
            labelStatut.setText("Tableau reinitialise.");
        });
    }

    private void lancerRecherche()
    {
        String ville = champVille.getText().trim();
        LocalDate dateArr;
        LocalDate dateDep;
        int pers;

        try
        {
            dateArr = parseDateOptionnelle(champArrivee.getText().trim());
            dateDep = parseDateOptionnelle(champDepart.getText().trim());
            pers = Integer.parseInt(champPersonnes.getText().trim());
        }
        catch (DateTimeParseException ex)
        {
            JOptionPane.showMessageDialog(this, "Format de date invalide (attendu AAAA-MM-JJ).", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
            return;
        }
        catch (NumberFormatException ex)
        {
            JOptionPane.showMessageDialog(this, "Nombre de personnes invalide.", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
            return;
        }

        labelStatut.setText("Recherche d'offres en cours...");
        modeleTable.setRowCount(0);
        offresCourantes.clear();

        new SwingWorker<ResultatComparaison, Void>()
        {
            @Override
            protected ResultatComparaison doInBackground()
            {
                return service.comparer(ville, dateArr, dateDep, pers);
            }

            @Override
            protected void done()
            {
                try
                {
                    ResultatComparaison res = get();
                    List<OffreComparee> resultats = res.offres();
                    offresCourantes.addAll(resultats);

                    for (int i = 0; i < resultats.size(); i++)
                    {
                        OffreComparee o = resultats.get(i);
                        modeleTable.addRow(new Object[]
                        {
                            (i + 1),
                            o.id(),
                            o.nomAgence(),
                            o.nomHotel(),
                            o.ville(),
                            o.dateDebut(),
                            o.dateFin(),
                            o.nbPersonnes(),
                            String.format("%.2f", o.prix())
                        });
                    }

                    String infoIncidents = "";
                    if (!res.incidents().isEmpty())
                    {
                        StringBuilder sb = new StringBuilder(" | Incidents : ");
                        for (int i = 0; i < res.incidents().size(); i++)
                        {
                            IncidentAgence inc = res.incidents().get(i);
                            if (i > 0)
                            {
                                sb.append(", ");
                            }
                            sb.append(inc.agence()).append(" (").append(inc.cause()).append(")");
                        }
                        infoIncidents = sb.toString();
                    }

                    if (resultats.isEmpty())
                    {
                        labelStatut.setText("Aucune offre trouvee." + infoIncidents);
                    }
                    else
                    {
                        labelStatut.setText(resultats.size() + " offre(s) trouvee(s), triees par prix croissant." + infoIncidents);
                    }
                }
                catch (Exception ex)
                {
                    labelStatut.setText("Erreur : " + ex.getMessage());
                    JOptionPane.showMessageDialog(SwingUI.this, "Erreur lors de la recherche : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void lancerReservation()
    {
        int ligneChoisie = tableOffres.getSelectedRow();
        if (ligneChoisie < 0 || ligneChoisie >= offresCourantes.size())
        {
            JOptionPane.showMessageDialog(this, "Veuillez d'abord selectionner une offre dans le tableau.", "Selection requise", JOptionPane.WARNING_MESSAGE);
            return;
        }

        OffreComparee offre = offresCourantes.get(ligneChoisie);

        // Formulaire de saisie du client
        JTextField champNom = new JTextField("Dupont", 15);
        JTextField champPrenom = new JTextField("Jean", 15);
        JTextField champEmail = new JTextField("jean.dupont@exemple.fr", 18);

        JPanel panneauForm = new JPanel(new GridLayout(3, 2, 5, 5));
        panneauForm.add(new JLabel("Nom du client :"));
        panneauForm.add(champNom);
        panneauForm.add(new JLabel("Prenom du client :"));
        panneauForm.add(champPrenom);
        panneauForm.add(new JLabel("Email du client :"));
        panneauForm.add(champEmail);

        int option = JOptionPane.showConfirmDialog(
            this,
            panneauForm,
            "Reserver l'offre #" + (ligneChoisie + 1) + " (" + offre.nomAgence() + " - " + offre.nomHotel() + " - " + String.format("%.2f EUR", offre.prix()) + ")",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION)
        {
            return;
        }

        String nom = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        String email = champEmail.getText().trim();

        labelStatut.setText("Traitement de la reservation en cours...");

        new SwingWorker<ResultatReservationComparateur, Void>()
        {
            @Override
            protected ResultatReservationComparateur doInBackground()
            {
                return service.reserver(offre, nom, prenom, email);
            }

            @Override
            protected void done()
            {
                try
                {
                    ResultatReservationComparateur res = get();
                    if (res.accepte())
                    {
                        ReservationComparateur r = res.reservation();
                        labelStatut.setText("Reservation confirmee : " + r.id());
                        JOptionPane.showMessageDialog(
                            SwingUI.this,
                            "Reservation confirmee !\n\n"
                            + "Reference : " + r.id() + "\n"
                            + "Offre : " + r.offreId() + "\n"
                            + "Client : " + r.nomClient() + " " + r.prenomClient() + "\n"
                            + "Prix total : " + String.format("%.2f EUR", r.prixTotal()) + "\n"
                            + "Statut : " + r.statut(),
                            "Reservation Reussie",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        lancerRecherche();
                    }
                    else
                    {
                        labelStatut.setText("Echec de la reservation : " + res.messageErreur());
                        JOptionPane.showMessageDialog(SwingUI.this, "Echec : " + res.messageErreur(), "Reservation Refusee", JOptionPane.ERROR_MESSAGE);
                    }
                }
                catch (Exception ex)
                {
                    labelStatut.setText("Erreur reseau : " + ex.getMessage());
                    JOptionPane.showMessageDialog(SwingUI.this, "Erreur lors de la reservation : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void lancerConsultation()
    {
        String ref = JOptionPane.showInputDialog(this, "Reference de la reservation :", "hotel1:res-101");
        if (ref == null || ref.isBlank())
        {
            return;
        }

        String refNettoyee = ref.trim();
        labelStatut.setText("Consultation de " + refNettoyee + "...");

        new SwingWorker<ResultatReservationComparateur, Void>()
        {
            @Override
            protected ResultatReservationComparateur doInBackground()
            {
                return service.trouverReservation(refNettoyee);
            }

            @Override
            protected void done()
            {
                try
                {
                    ResultatReservationComparateur res = get();
                    if (res.accepte())
                    {
                        ReservationComparateur r = res.reservation();
                        labelStatut.setText("Reservation " + r.id() + " : " + r.statut());
                        JOptionPane.showMessageDialog(
                            SwingUI.this,
                            "Reference : " + r.id() + "\n"
                            + "Offre : " + r.offreId() + "\n"
                            + "Client : " + r.nomClient() + " " + r.prenomClient() + " (" + r.emailClient() + ")\n"
                            + "Prix total : " + String.format("%.2f EUR", r.prixTotal()) + "\n"
                            + "Statut : " + r.statut(),
                            "Detail Reservation",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                    else
                    {
                        labelStatut.setText(res.messageErreur());
                        JOptionPane.showMessageDialog(SwingUI.this, res.messageErreur(), "Introuvable", JOptionPane.WARNING_MESSAGE);
                    }
                }
                catch (Exception ex)
                {
                    labelStatut.setText("Erreur : " + ex.getMessage());
                    JOptionPane.showMessageDialog(SwingUI.this, "Erreur lors de la consultation : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static LocalDate parseDateOptionnelle(String s)
    {
        if (s == null || s.isBlank())
        {
            return null;
        }
        return LocalDate.parse(s);
    }
}
