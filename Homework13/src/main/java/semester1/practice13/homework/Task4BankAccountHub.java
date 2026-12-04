package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

abstract class Account {
    private String iban;
    private String owner;
    protected double balance;

    public Account(String iban, String owner, double initialBalance) {
        this.iban = iban;
        this.owner = owner;
        this.balance = initialBalance;
    }

    public String getIban() {
        return iban;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        return true;
    }

    public abstract boolean withdraw(double amount);

    public abstract String getAccountType();
}

class StandardAccount extends Account {
    public StandardAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        double total = amount * 1.01;
        if (amount > 0 && balance >= total) {
            balance -= total;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "Standard";
    }
}

class SavingsAccount extends Account {
    public SavingsAccount(String iban, String owner, double initialBalance) {
        super(iban, owner, initialBalance);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && balance - amount >= 1000.0) {
            balance -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

class Bank {
    private HashMap<String, Account> accounts = new HashMap<>();
    private HashMap<String, Integer> txCountByIban = new HashMap<>();

    public boolean openAccount(Account account) {
        if (account == null || accounts.containsKey(account.getIban())) {
            return false;
        }
        accounts.put(account.getIban(), account);
        txCountByIban.put(account.getIban(), 0);
        return true;
    }

    public boolean transfer(String fromIban, String toIban, double amount) {
        if (!accounts.containsKey(fromIban) || !accounts.containsKey(toIban) || fromIban.equals(toIban)) {
            return false;
        }
        Account from = accounts.get(fromIban);
        Account to = accounts.get(toIban);
        if (!from.withdraw(amount)) {
            return false;
        }
        to.deposit(amount);
        txCountByIban.put(fromIban, txCountByIban.getOrDefault(fromIban, 0) + 1);
        txCountByIban.put(toIban, txCountByIban.getOrDefault(toIban, 0) + 1);
        return true;
    }

    public int closeZeroBalanceAccounts() {
        int closed = 0;
        Iterator<Map.Entry<String, Account>> iterator = accounts.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Account> entry = iterator.next();
            if (entry.getValue().getBalance() == 0.0) {
                txCountByIban.remove(entry.getKey());
                iterator.remove();
                closed++;
            }
        }
        return closed;
    }

    public HashMap<String, Double> getBalanceByOwner() {
        HashMap<String, Double> balanceByOwner = new HashMap<>();
        for (Account account : accounts.values()) {
            String owner = account.getOwner();
            balanceByOwner.put(owner, balanceByOwner.getOrDefault(owner, 0.0) + account.getBalance());
        }
        return balanceByOwner;
    }

    public HashMap<String, Integer> getTxCountsCopy() {
        return new HashMap<>(txCountByIban);
    }

    public HashMap<String, Account> getAccountsCopy() {
        return new HashMap<>(accounts);
    }
}

public class Task4BankAccountHub {
    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.openAccount(new StandardAccount("UA-01", "Ірина", 5050.0));
        bank.openAccount(new SavingsAccount("UA-02", "Ірина", 3000.0));
        bank.openAccount(new StandardAccount("UA-03", "Богдан", 2000.0));
        bank.openAccount(new StandardAccount("UA-04", "Олег", 0.0));

        System.out.println("================ 💳 БАНКІВСЬКА СИСТЕМА (HASHMAP + ООП) ================");
        System.out.println("--- Виконання переказів ---");
        if (bank.transfer("UA-01", "UA-03", 1000.0)) {
            System.out.println("  ✅ Переказ UA-01 -> UA-03 на 1000.00 грн виконано (з комісією 1%: списано 1010.00)");
        }
        if (!bank.transfer("UA-02", "UA-03", 2500.0)) {
            System.out.println("  ❌ Відхилено переказ UA-02 -> UA-03 на 2500.00 грн (порушення мін. залишку 1000.00)");
        }
        if (bank.transfer("UA-02", "UA-01", 1500.0)) {
            System.out.println("  ✅ Переказ UA-02 -> UA-01 на 1500.00 грн виконано (Savings: комісія 0%)");
        }

        System.out.println();
        System.out.println("--- Закриття порожніх рахунків через Iterator ---");
        int closed = bank.closeZeroBalanceAccounts();
        System.out.println("  🗑️ Закрито рахунків із балансом 0.00: " + closed + " (UA-04)");

        System.out.println();
        System.out.println("--- Активні рахунки та лічильники операцій ---");
        HashMap<String, Account> accountCopy = bank.getAccountsCopy();
        HashMap<String, Integer> txCounts = bank.getTxCountsCopy();
        String[] accountIds = {"UA-01", "UA-02", "UA-03"};
        for (String iban : accountIds) {
            Account account = accountCopy.get(iban);
            System.out.printf(Locale.US, "  • %s [%-8s | %s]: %7.2f грн | Операцій: %d%n",
                    iban, account.getAccountType(), account.getOwner(), account.getBalance(), txCounts.get(iban));
        }

        System.out.println();
        System.out.println("--- Сумарний капітал по власниках (HashMap) ---");
        HashMap<String, Double> balances = bank.getBalanceByOwner();
        String[] owners = {"Ірина", "Богдан"};
        double total = 0.0;
        for (String owner : owners) {
            double ownerBalance = balances.getOrDefault(owner, 0.0);
            total += ownerBalance;
            System.out.printf(Locale.US, "  • %s: %7.2f грн%n", owner, ownerBalance);
        }
        System.out.printf(Locale.US, "  💰 Загальний фонд банку: %.2f грн%n", total);
        System.out.println("========================================================================");
    }
}
