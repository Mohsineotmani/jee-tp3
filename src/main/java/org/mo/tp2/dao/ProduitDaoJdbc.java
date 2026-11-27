package org.mo.tp2.dao;

import org.mo.tp2.exception.ContrainteException;
import org.mo.tp2.exception.DonneesException;
import org.mo.tp2.model.Produit;

import java.sql.*;
import java.util.*;

public class ProduitDaoJdbc implements ProduitDao {

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock")
        );
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        // Liste blanche pour éviter l'injection SQL
        String colonne;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                colonne = "prix ASC";
                break;
            case "prix_desc":
                colonne = "prix DESC";
                break;
            case "stock":
                colonne = "stock ASC";
                break;
            default:
                colonne = "nom ASC";
        }

        String sql = "SELECT id, nom, description, prix, stock " +
                "FROM produit WHERE nom LIKE ? ORDER BY " + colonne;

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1,
                    motCle == null ? "%" : "%" + motCle + "%");

            List<Produit> liste = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(versProduit(rs));
                }
            }

            return liste;

        } catch (SQLException e) {
            throw new DonneesException("Erreur recherche produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql = "SELECT id, nom, description, prix, stock " +
                "FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur recherche produit", e);
        }
    }

    @Override
    public Produit creer(Produit p) {

        String sql = "INSERT INTO produit " +
                "(nom, description, prix, stock) VALUES (?, ?, ?, ?)";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getLong(1));
                }
            }

            return p;

        } catch (SQLException e) {
            throw new DonneesException("Erreur création produit", e);
        }
    }

    @Override
    public void modifier(Produit p) {

        String sql = "UPDATE produit SET nom=?, description=?, " +
                "prix=?, stock=? WHERE id=?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.setLong(5, p.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException("Erreur modification produit", e);
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id=?";

        try (Connection cn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            // MySQL 1451 : produit référencé dans la table vente
            if (e.getErrorCode() == 1451) {
                throw new ContrainteException(
                        "Impossible de supprimer : ce produit possède des ventes",
                        e
                );
            }

            throw new DonneesException("Erreur suppression produit", e);
        }
    }
}
