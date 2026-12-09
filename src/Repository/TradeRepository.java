package Repository;

import Model.Trade;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Rozhranie pre ukladanie a načítanie obchodov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public interface TradeRepository
{
    /**
     * Nájde všetky obchody daného účtu
     *
     * @param accountId identifikátor účtu
     * @return zoznam obchodov
     */
    List<Trade> findAllByAccountId(UUID accountId);

    /**
     * Nájde obchod
     *
     * @param id identifikátor obchodu
     * @return obchod, ak existuje
     */
    Optional<Trade> findById(UUID id);

    /**
     * Uloží obchod
     *
     * @param trade obchod na uloženie
     */
    void save(Trade trade);

    /**
     * Vymaže obchod
     *
     * @param id identifikátor obchodu
     */
    void delete(UUID id);

    /**
     * Uloží viacero obchodov
     *
     * @param trades zoznam obchodov
     */
    void saveAll(List<Trade> trades);
}
