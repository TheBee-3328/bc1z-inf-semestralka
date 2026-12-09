package Service;

import Model.Account;
import Model.Trade;
import Model.TradeStatus;
import Repository.AccountRepository;
import Repository.TradeRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

/**
 * Služba na správu obchodných účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AccountService
{
    private AccountRepository accountRepository;
    private TradeRepository tradeRepository;

    /**
     * @param accountRepository repozitár účtov
     * @param tradeRepository repozitár obchodov (potrebný pre výpočet zostatku a mazanie obchodov)
     */
    public AccountService(AccountRepository accountRepository, TradeRepository tradeRepository)
    {
        this.accountRepository = accountRepository;
        this.tradeRepository = tradeRepository;
    }

    /**
     * Zvaliduje a uloží nový účet
     *
     * @param account nový účet
     */
    public void createAccount(Account account)
    {
        validateAccount(account);
        if (account.getId() == null)
        {
            account.setId(UUID.randomUUID());
        }
        accountRepository.save(account);
    }

    /**
     * Vymaže účet aj so všetkými jeho obchodmi
     *
     * @param id ID účtu na zmazanie
     */
    public void deleteAccount(UUID id)
    {
        if (id == null)
        {
            throw new IllegalArgumentException("Id uctu nesmie byt null");
        }
        if (accountRepository.findById(id).isEmpty())
        {
            throw new IllegalArgumentException("Ucet neexistuje: " + id);
        }

        // spolu s uctom zmažeme aj jeho obchody
        for (Trade trade : tradeRepository.findAllByAccountId(id))
        {
            tradeRepository.delete(trade.getId());
        }
        accountRepository.delete(id);
    }

    /**
     * Vráti všetky uložené účty
     *
     * @return zoznam účtov
     */
    public List<Account> getAllAccounts()
    {
        return accountRepository.findAll();
    }

    /**
     * Nájde účet podľa ID
     *
     * @param id ID účtu
     * @return účet alebo null, ak neexistuje
     */
    public Account getAccount(UUID id)
    {
        if (id == null)
        {
            throw new IllegalArgumentException("Id uctu nesmie byt null");
        }
        return accountRepository.findById(id).orElse(null);
    }

    /**
     * Vypočíta aktuálny zostatok účtu (počiatočný zostatok + PnL obchodov)
     *
     * @param accountId ID účtu
     * @return aktuálny zostatok zaokrúhlený na 2 desatinné miesta
     */
    public BigDecimal calculateBalance(UUID accountId)
    {
        Account account = getAccount(accountId);
        if (account == null)
        {
            throw new IllegalArgumentException("Ucet neexistuje: " + accountId);
        }

        BigDecimal balance = account.getInitialBalance() != null ? account.getInitialBalance() : BigDecimal.ZERO;
        for (Trade trade : tradeRepository.findAllByAccountId(accountId))
        {
            BigDecimal pnl = trade.getPnl();
            if (pnl == null && trade.getStatus() == TradeStatus.CLOSED)
            {
                pnl = trade.calculatePnl();
            }
            if (pnl != null)
            {
                balance = balance.add(pnl);
            }
        }
        return balance.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Skontroluje povinné údaje účtu a vyhodí IllegalArgumentException pri chybe
     *
     * @param account účet na overenie
     */
    public void validateAccount(Account account)
    {
        if (account == null)
        {
            throw new IllegalArgumentException("Ucet nesmie byt null");
        }
        if (account.getName() == null || account.getName().isBlank())
        {
            throw new IllegalArgumentException("Nazov uctu je povinny");
        }
        if (account.getBroker() == null || account.getBroker().isBlank())
        {
            throw new IllegalArgumentException("Broker je povinny");
        }
        if (account.getInitialBalance() == null || account.getInitialBalance().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new IllegalArgumentException("Pociatocny zostatok nesmie byt zaporny");
        }
        if (account.getCurrency() == null || account.getCurrency().isBlank())
        {
            throw new IllegalArgumentException("Mena uctu je povinna");
        }
    }
}
