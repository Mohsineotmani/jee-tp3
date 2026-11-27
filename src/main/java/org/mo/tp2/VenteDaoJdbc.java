package org.mo.tp2;

import org.mo.tp2.dao.FabriqueConnexion;
import org.mo.tp2.dao.VenteDao;
import org.mo.tp2.exception.DonneesException;
import org.mo.tp2.exception.StockInsuffisantException;

import java.sql.*;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        String update =
                "UPDATE produit SET stock = stock - ? " +
                        "WHERE id = ? AND stock >= ?";

        String select =
                "SELECT prix FROM produit WHERE id = ?";

        String insert =
                "INSERT INTO vente (produit_id, quantite, prix_unitaire) " +
                        "VALUES (?, ?, ?)";

        try (Connection cn = FabriqueConnexion.getConnexion()) {

            cn.setAutoCommit(false);

            try {
                // 1. Diminuer le stock
                try (PreparedStatement ps = cn.prepareStatement(update)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new StockInsuffisantException(
                                "Stock insuffisant ou produit inexistant"
                        );
                    }
                }

                // 2. Récupérer le prix actuel
                double prix;

                try (PreparedStatement ps = cn.prepareStatement(select)) {
                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        prix = rs.getDouble("prix");
                    }
                }

                // 3. Enregistrer la vente
                try (PreparedStatement ps = cn.prepareStatement(insert)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setDouble(3, prix);

                    ps.executeUpdate();
                }

                // Tout a réussi
                cn.commit();

            } catch (SQLException | RuntimeException e) {

                cn.rollback();

                if (e instanceof StockInsuffisantException) {
                    throw (StockInsuffisantException) e;
                }

                if (e instanceof SQLException) {
                    throw new DonneesException(
                            "Erreur pendant la vente", e);
                }

                throw e;
            }

        } catch (SQLException e) {
            throw new DonneesException(
                    "Erreur de transaction", e);
        }
    }
}
