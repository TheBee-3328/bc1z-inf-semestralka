package Controller;

import Model.Account;
import Service.AccountService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Controller pre správu účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AccountController
{
    private AccountService accountService;
    private Account draftAccount;
    private Account selectedAccount;
    private List<Account> accounts;

    /**
     * @param accountService služba pre prácu s účtami
     */
    public AccountController(AccountService accountService)
    {
        this.accountService = accountService;
        this.accounts = new ArrayList<>();
    }

    /**
     * Uloží pripravený draft účet a obnoví zoznam účtov
     */
    public void createAccount()
    {
        if (draftAccount == null)
        {
            throw new IllegalStateException("Nie je pripraveny novy ucet");
        }
        accountService.createAccount(draftAccount);
        draftAccount = null;
        refreshAccounts();
    }

    /**
     * Vymaže aktuálne vybraný účet a obnoví zoznam
     */
    public void deleteAccount()
    {
        if (selectedAccount == null || selectedAccount.getId() == null)
        {
            throw new IllegalStateException("Nie je vybrany ucet na zmazanie");
        }
        accountService.deleteAccount(selectedAccount.getId());
        selectedAccount = null;
        refreshAccounts();
    }

    /**
     * Nastaví aktívny účet podľa ID (pri null zruší výber)
     *
     * @param id ID účtu
     */
    public void selectAccount(UUID id)
    {
        if (id == null)
        {
            selectedAccount = null;
            return;
        }
        selectedAccount = accountService.getAccount(id);
        if (selectedAccount == null)
        {
            throw new IllegalArgumentException("Ucet neexistuje: " + id);
        }
    }

    /**
     * Načíta aktuálny zoznam účtov zo služby
     */
    public void refreshAccounts()
    {
        accounts = accountService.getAllAccounts();
    }

    public Account getDraftAccount()
    {
        return draftAccount;
    }

    public void setDraftAccount(Account draftAccount)
    {
        this.draftAccount = draftAccount;
    }

    public Account getSelectedAccount()
    {
        return selectedAccount;
    }

    public void setSelectedAccount(Account selectedAccount)
    {
        this.selectedAccount = selectedAccount;
    }

    public List<Account> getAccounts()
    {
        return accounts;
    }
}
