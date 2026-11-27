package org.mo.tp2.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDAO {
        private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
        private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDAO() {
        save(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        save(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    public List<Produit> findAll() { /* TODO : liste triée par id */
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getPrix));
        return liste;
    }

    public Produit findById(Long id) { /* TODO : null si absent */
        return id == null ? null   :   produits.get(id);
    }

    public void save(Produit p) { /* TODO : attribue un id si p.getId() == null, puis stocke */
        if(p.getId() == null) {
            p.setId(sequence.incrementAndGet());
        }
        produits.put(p.getId(), p);
    }


    public void delete(Long id) { /* TODO */
      if(id != null) {
          produits.remove(id);
      }
    }


}
