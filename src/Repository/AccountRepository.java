package Repository;

import Model.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Rozhranie pre ukladanie a načítanie účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public interface AccountRepository
{
    /**
     * Vráti všetky účty
     *
     * @return zoznam účtov
     */
    List<Account> findAll();

    /**
     * Nájde účet podľa identifikátora
     *
     * @param id identifikátor účtu
     * @return účet, ak existuje
     */
    Optional<Account> findById(UUID id);

    /**
     * Uloží účet
     *
     * @param account účet na uloženie
     */
    void save(Account account);

    /**
     * Vymaže účet podľa identifikátora
     *
     * @param id identifikátor účtu
     */
    void delete(UUID id);
}
