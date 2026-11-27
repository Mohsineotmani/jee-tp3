package org.mo.tp2.dao;

import org.mo.tp2.model.Produit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13",
                new BigDecimal("9500.00"), 5));

        creer(new Produit(null, "Souris", "Logitech MX Master",
                new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        List<Produit> liste = new ArrayList<>(produits.values());

        liste.sort(Comparator.comparing(Produit::getId));

        return liste;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        if (produit.getId() == null) {
            produit.setId(sequence.incrementAndGet());
        }

        produits.put(produit.getId(), produit);

        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        List<Produit> liste = new ArrayList<>(produits.values());

        // Recherche par nom
        if (motCle != null && !motCle.isBlank()) {
            liste.removeIf(p ->
                    !p.getNom().toLowerCase()
                            .contains(motCle.toLowerCase())
            );
        }

        // Tri
        switch (tri == null ? "nom" : tri) {

            case "prix":
                liste.sort(Comparator.comparing(Produit::getPrix));
                break;

            case "prix_desc":
                liste.sort(
                        Comparator.comparing(Produit::getPrix).reversed()
                );
                break;

            case "stock":
                liste.sort(Comparator.comparingInt(Produit::getStock));
                break;

            default:
                liste.sort(Comparator.comparing(Produit::getNom));
                break;
        }

        return liste;
    }
}