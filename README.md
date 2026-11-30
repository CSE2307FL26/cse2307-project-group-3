# project26

# Team Members:

* Melissa Jiang
* Jaimely De Leon
* Zander Smutz-Ulmer
* Brianna Guerrero

## Iteration 1 User stories

1. A bank customer should be able to deposit into an existing account. (Shook)
2. A bank customer should be able to withdraw from an account. 
3. A bank customer should be able to check their account balance for any account that they currently have. 
4. A bank customer should be able to view their transaction history for an account. 
5. A bank customer should be able to create an additional account with the bank. 
6. A bank customer should be able to close an existing account.
7. A bank customer should be able to transfer money from one account to another. 
8. A bank administrator should be able to collect fees from existing accounts when necessary.
9. A bank administrator should be able to add an interest payment to an existing account when necessary.

## Iteration 2 User stories

1. A bank customer should be able to log in with a username and password.
2. A bank customer should be able to switch to another account they own.
3. A bank customer should be able to set a low-balance alert amount for an account. 
4. A bank customer should be able to see a low-balance warning when their balance falls below their chosen alert amount.
5. A bank administrator should be able to add a new customer to the bank.
6. A bank administrator should be able to view all customers and their accounts.
7. A bank administrator should be able to freeze an existing customer account, preventing withdrawals and transfers.
8. A bank administrator should be able to unfreeze a frozen customer account, allowing normal account activity again.

**Default customer login: 
- username: jdoe1001
- password: password123
  
Default admin login:
- No username needed
- password: admin123**
   
## What user stories do you intend to complete next iteration?
1. A bank customer should be able to create a joint account with another existing bank customer.
2. A bank customer should be able to change their login password by verifying their current password.
3. A bank customer should be able to filter their transaction history by transaction type (deposit, withdrawal, transfer, interest, or fee).
4. A bank customer should be able to set a savings goal for an account and track their progress toward the target amount.
5. A bank customer should be able to apply for a personal loan by specifying the requested amount and repayment period.
6. A bank administrator should be able to approve or reject loan applications and assign an interest rate to approved loans.
7. A bank customer should be able to make payments toward an outstanding loan using an existing bank account.
8. A bank administrator should be able to view all outstanding loans, including borrower information, remaining balances, and repayment progress.

## Is there anything that you implemented but doesn't currently work?
All implemented user stories are currently working as expected based on our testing so far. We encountered an issue where customers couldn't transfer money to accounts owned by other customers, but we were able to fix it in this iteration. 

## What commands are needed to compile and run your code from the command line?
javac src/main/*.java
java -cp src main.MainMenu
