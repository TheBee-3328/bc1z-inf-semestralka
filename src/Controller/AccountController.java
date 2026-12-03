package Controller;

import Model.Account;
import Service.AccountService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Kontroler pre pohľad účtov
 *
 * @author Michael Chobot
 * @website chobotdev.eu
 * @version 0.1.0
 */
public class AccountController
{
    // Asociácie
    private AccountService accountService;

    private Account draftAccount;
    private Account selectedAccount;
    private List<Account> accounts;

    /**
     * Konštruktor objektov triedy AccountController
     *
     * @param accountService služba pre správu účtov
     */
    public AccountController(AccountService accountService)
    {
        this.accountService = accountService;
        this.accounts = new ArrayList<Account>();
    }

    /**
     * Vytvorí nový účet
     */
    public void createAccount()
    {
        if (draftAccount == null)
        {
            throw new IllegalStateException("Nie je pripraveny draft ucet");
        }

        accountService.createAccount(draftAccount);
        draftAccount = null;
        refreshAccounts();
    }

    /**
     * Vymaže vybraný účet
     */
    public void deleteAccount()
    {
        if (selectedAccount == null || selectedAccount.getId() == null)
        {
            throw new IllegalStateException("Nie je vybrany ucet na zmazanie");
        }

        UUID id = selectedAccount.getId();
        accountService.deleteAccount(id);
        if (selectedAccount != null && id.equals(selectedAccount.getId()))
        {
            selectedAccount = null;
        }
        refreshAccounts();
    }

    /**
     * Vyberie účet podľa jeho identifikátora
     *
     * @param id identifikátor účtu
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
     * Obnoví zoznam účtov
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
