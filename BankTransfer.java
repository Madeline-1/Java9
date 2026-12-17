import java.util.Random;

import java.util.concurrent.CountDownLatch;

public class BankTransfer {

    static class Account {

        final int id;

        int balance;

        Account(int id, int balance) {

            this.id = id;

            this.balance = balance;

        }

        boolean withdraw(int amount) {

            if (balance < amount) return false;

            balance -= amount;

            return true;

        }

        void deposit(int amount) {

            balance += amount;

        }

    }

    static class Bank {

        void transfer(Account from, Account to, int amount) {

            if (from == to || amount <= 0) return;

            Account first = from.id < to.id ? from : to;

            Account second = from.id < to.id ? to : from;

            synchronized (first) {

                synchronized (second) {

                    if (from.withdraw(amount))

                        to.deposit(amount);

                }

            }

        }

    }

    static long total(Account[] accounts) {

        long sum = 0;

        for (Account a : accounts) sum += a.balance;

        return sum;

    }

    public static void main(String[] args) throws InterruptedException {

        Random random = new Random(42);

        Bank bank = new Bank();

        Account[] accounts = new Account[100];

        for (int i = 0; i < accounts.length; i++)

            accounts[i] = new Account(i, random.nextInt(1000) + 1);

        long before = total(accounts);

        Thread[] threads = new Thread[3000];

        CountDownLatch start = new CountDownLatch(1);

        for (int i = 0; i < threads.length; i++) {

            Account from = accounts[random.nextInt(accounts.length)];

            Account to = accounts[random.nextInt(accounts.length)];

            int amount = random.nextInt(500) + 1;

            threads[i] = Thread.startVirtualThread(() -> {

                try {

                    start.await();

                    bank.transfer(from, to, amount);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                }

            });

        }

        start.countDown();

        for (Thread t : threads) t.join();

        long after = total(accounts);

        boolean nonNegative = true;

        for (Account a : accounts)

            if (a.balance < 0) nonNegative = false;

        System.out.println("Accounts: " + accounts.length);

        System.out.println("Threads: " + threads.length);

        System.out.println("Before: " + before);

        System.out.println("After: " + after);

        System.out.println("Equal: " + (before == after));

        System.out.println("No negative balances: " + nonNegative);

    }

}