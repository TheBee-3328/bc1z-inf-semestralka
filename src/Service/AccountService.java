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
 * Služba na správu účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AccountService
{
    // Asociácie
    private AccountRepository accountRepository;
    private TradeRepository tradeRepository;

    /**
     * Konštruktor objektov triedy AccountService
     *
     * @param accountRepository repozitár účtov
     * @param tradeRepository   repozitár obchodov (pre výpočet zostatku)
     */
    public AccountService(AccountRepository accountRepository, TradeRepository tradeRepository)
    {
        this.accountRepository = accountRepository;
        this.tradeRepository = tradeRepository;
    }

    /**
     * Vytvorí nový účet
     *
     * @param account účet na vytvorenie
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
     * Vymaže účet
     *
     * @param id identifikátor účtu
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

        // Obchody uctu zmazeme spolu s uctom
        List<Trade> trades = tradeRepository.findAllByAccountId(id);
        for (Trade trade : trades)
        {
            tradeRepository.delete(trade.getId());
        }

        accountRepository.delete(id);
    }

    /**
     * Vráti všetky účty
     *
     * @return zoznam účtov
     */
    public List<Account> getAllAccounts()
    {
        return accountRepository.findAll();
    }

    /**
     * Vráti účet podľa identifikátora
     *
     * @param id identifikátor účtu
     * @return účet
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
     * Vypočíta zostatok účtu
     *
     * @param accountId identifikátor účtu
     * @return zostatok účtu
     */
    public BigDecimal calculateBalance(UUID accountId)
    {
        Account account = getAccount(accountId);
        if (account == null)
        {
            throw new IllegalArgumentException("Ucet neexistuje: " + accountId);
        }

        BigDecimal balance = account.getInitialBalance() != null
                ? account.getInitialBalance()
                : BigDecimal.ZERO;

        List<Trade> trades = tradeRepository.findAllByAccountId(accountId);
        for (Trade trade : trades)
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
     * Overí správnosť údajov účtu
     *
     * @param account účet na validáciu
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

        if (account.getInitialBalance() == null
                || account.getInitialBalance().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new IllegalArgumentException("Pociatocny zostatok nesmie byt zaporny");
        }

        if (account.getCurrency() == null || account.getCurrency().isBlank())
        {
            throw new IllegalArgumentException("Mena uctu je povinna");
        }
    }
}
